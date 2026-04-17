package main

import (
	"database/sql"
	"fmt"
	"log/slog"
	"os"
	"path/filepath"
	"time"

	"github.com/gin-gonic/gin"
	_ "github.com/mattn/go-sqlite3"

	"home-stock/internal/backup"
	"home-stock/internal/handler"
	"home-stock/internal/logging"
	"home-stock/internal/monitor"
	"home-stock/internal/productdb"
	"home-stock/internal/repository"
	"home-stock/internal/service"
)

func main() {
	// Initialize structured JSON logger
	logger := slog.New(slog.NewJSONHandler(os.Stdout, &slog.HandlerOptions{
		Level: slog.LevelInfo,
	}))
	slog.SetDefault(logger)

	dbPath := os.Getenv("DB_PATH")
	if dbPath == "" {
		dbPath = "./data/home-stock.db"
	}

	// Ensure data dir exists
	dir := filepath.Dir(dbPath)
	if err := os.MkdirAll(dir, 0755); err != nil {
		logger.Error("failed to create data dir", "error", err)
		os.Exit(1)
	}

	db, err := sql.Open("sqlite3", dbPath+"?_journal_mode=WAL")
	if err != nil {
		logger.Error("failed to open db", "error", err)
		os.Exit(1)
	}
	defer db.Close()

	if err := initSchema(db); err != nil {
		logger.Error("failed to init schema", "error", err)
		os.Exit(1)
	}

	repo := repository.New(db)
	svc := service.New(repo)
	h := handler.New(repo, svc)

	// Load product knowledge base
	if err := productdb.Load(); err != nil {
		logger.Warn("failed to load product DB", "error", err)
	} else {
		logger.Info("product DB loaded", "count", len(productdb.DB.Products))
	}

	// Start periodic health monitor (every 1 minute)
	monitor.StartPeriodic(db, time.Minute)

	// Start auto backup to NAS (daily at 3am)
	go startAutoBackup(db, logger)

	gin.SetMode(gin.ReleaseMode)
	r := gin.New()
	r.Use(gin.Recovery())
	r.Use(logging.RequestLogger(logger))
	r.Use(corsMiddleware())

	h.RegisterRoutes(r)

	port := os.Getenv("PORT")
	if port == "" {
		port = "8080"
	}

	logger.Info("server starting", "port", port, "db_path", dbPath)
	if err := r.Run(":" + port); err != nil {
		logger.Error("server failed", "error", err)
		os.Exit(1)
	}
}

func corsMiddleware() gin.HandlerFunc {
	return func(c *gin.Context) {
		c.Header("Access-Control-Allow-Origin", "*")
		c.Header("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS")
		c.Header("Access-Control-Allow-Headers", "Content-Type,Authorization")
		if c.Request.Method == "OPTIONS" {
			c.AbortWithStatus(204)
			return
		}
		c.Next()
	}
}

func initSchema(db *sql.DB) error {
	// Migration: add expiry_days to items if not exists
	_, _ = db.Exec("ALTER TABLE items ADD COLUMN expiry_days INTEGER NOT NULL DEFAULT 0")
	// Migration: add expiry_date to consumption_records if not exists
	_, _ = db.Exec("ALTER TABLE consumption_records ADD COLUMN expiry_date DATE")
	// Migration: add shopping_list_items table
	_, _ = db.Exec(`CREATE TABLE IF NOT EXISTS shopping_list_items (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		item_id INTEGER,
		name TEXT NOT NULL,
		unit TEXT NOT NULL DEFAULT '',
		category_name TEXT NOT NULL DEFAULT '',
		current_qty REAL NOT NULL DEFAULT 0,
		recommended_qty REAL NOT NULL DEFAULT 0,
		is_purchased BOOLEAN NOT NULL DEFAULT FALSE,
		notes TEXT DEFAULT '',
		created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE SET NULL
	)`)

	schema := `
	CREATE TABLE IF NOT EXISTS categories (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		name TEXT NOT NULL,
		created_at DATETIME DEFAULT CURRENT_TIMESTAMP
	);

	CREATE TABLE IF NOT EXISTS items (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		barcode TEXT UNIQUE NOT NULL,
		name TEXT NOT NULL,
		brand TEXT,
		category_id INTEGER NOT NULL,
		unit TEXT NOT NULL,
		threshold INTEGER NOT NULL DEFAULT 2,
		expiry_days INTEGER NOT NULL DEFAULT 0,
		created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (category_id) REFERENCES categories(id)
	);

	CREATE TABLE IF NOT EXISTS inventory (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		item_id INTEGER UNIQUE NOT NULL,
		quantity REAL NOT NULL DEFAULT 0,
		updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (item_id) REFERENCES items(id)
	);

	CREATE TABLE IF NOT EXISTS consumption_records (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		item_id INTEGER NOT NULL,
		quantity REAL NOT NULL,
		record_type TEXT NOT NULL,
		record_date DATE NOT NULL,
		expiry_date DATE,
		created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (item_id) REFERENCES items(id)
	);

	CREATE INDEX IF NOT EXISTS idx_items_barcode ON items(barcode);
	CREATE INDEX IF NOT EXISTS idx_inventory_item ON inventory(item_id);
	CREATE INDEX IF NOT EXISTS idx_consumption_item ON consumption_records(item_id);
	CREATE INDEX IF NOT EXISTS idx_consumption_date ON consumption_records(record_date);
	`
	_, err := db.Exec(schema)
	return err
}

const (
	backupDir  = "/vol1/1000/backups/homestock"
	nasMount   = "/mnt/fnos_backups/homestock"
)

func startAutoBackup(db *sql.DB, logger *slog.Logger) {
	// Ensure backup dir exists
	os.MkdirAll(backupDir, 0755)
	// Ensure NAS mount dir exists
	os.MkdirAll(filepath.Dir(nasMount), 0755)

	for {
		now := time.Now()
		// Next 3am
		next := time.Date(now.Year(), now.Month(), now.Day(), 3, 0, 0, 0, now.Location())
		if now.After(next) {
			next = next.Add(24 * time.Hour)
		}
		wait := next.Sub(now)
		logger.Info("next auto backup scheduled", "at", next.Format("2006-01-02T15:04"), "in", wait.Round(time.Second).String())
		time.Sleep(wait)

		filename := fmt.Sprintf("home-stock-backup-%s.json", time.Now().Format("2006-01-02"))
		path := filepath.Join(backupDir, filename)
		result, err := backup.ExportToFile(db, path)
		if err != nil {
			logger.Error("backup export failed", "error", err)
			continue
		}
		logger.Info("backup saved",
			"path", path,
			"categories", result.CategoryCount,
			"items", result.ItemCount,
			"inventory", result.InventoryCount,
			"records", result.RecordCount,
		)

		// Sync to NAS
		if _, err := os.Stat(nasMount); err == nil {
			nasPath := filepath.Join(nasMount, filename)
			if err := copyFile(path, nasPath); err != nil {
				logger.Error("NAS sync failed", "error", err, "path", nasPath)
			} else {
				logger.Info("NAS sync OK", "path", nasPath)
			}
		} else {
			logger.Warn("NAS not mounted, skipping sync", "mount", nasMount)
		}
	}
}

func copyFile(src, dst string) error {
	in, err := os.Open(src)
	if err != nil {
		return err
	}
	defer in.Close()
	out, err := os.Create(dst)
	if err != nil {
		return err
	}
	defer out.Close()
	_, err = out.ReadFrom(in)
	return err
}

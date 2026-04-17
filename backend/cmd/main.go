package main

import (
	"database/sql"
	"fmt"
	"log"
	"os"
	"path/filepath"
	"time"

	"github.com/gin-gonic/gin"
	_ "github.com/mattn/go-sqlite3"

	"home-stock/internal/backup"
	"home-stock/internal/handler"
	"home-stock/internal/monitor"
	"home-stock/internal/productdb"
	"home-stock/internal/repository"
	"home-stock/internal/service"
)

func main() {
	dbPath := os.Getenv("DB_PATH")
	if dbPath == "" {
		dbPath = "./data/home-stock.db"
	}

	// Ensure data dir exists
	dir := filepath.Dir(dbPath)
	if err := os.MkdirAll(dir, 0755); err != nil {
		log.Fatalf("failed to create data dir: %v", err)
	}

	db, err := sql.Open("sqlite3", dbPath+"?_journal_mode=WAL")
	if err != nil {
		log.Fatalf("failed to open db: %v", err)
	}
	defer db.Close()

	if err := initSchema(db); err != nil {
		log.Fatalf("failed to init schema: %v", err)
	}

	repo := repository.New(db)
	svc := service.New(repo)
	h := handler.New(repo, svc)

	// Load product knowledge base
	if err := productdb.Load(); err != nil {
		log.Printf("[productdb] WARNING: failed to load product DB: %v", err)
	} else {
		log.Printf("[productdb] loaded %d products", len(productdb.DB.Products))
	}

	// Start periodic health monitor (every 1 minute)
	monitor.StartPeriodic(db, time.Minute)

	// Start auto backup to NAS (daily at 3am)
	go startAutoBackup(db)

	r := gin.Default()
	r.Use(corsMiddleware())

	h.RegisterRoutes(r)

	port := os.Getenv("PORT")
	if port == "" {
		port = "8080"
	}

	log.Printf("HomeStock server starting on :%s, db=%s", port, dbPath)
	if err := r.Run(":" + port); err != nil {
		log.Fatalf("server failed: %v", err)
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

func startAutoBackup(db *sql.DB) {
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
		log.Printf("[backup] next auto backup at %s (in %s)", next.Format("2006-01-02 15:04"), wait.Round(time.Second))
		time.Sleep(wait)

		filename := fmt.Sprintf("home-stock-backup-%s.json", time.Now().Format("2006-01-02"))
		path := filepath.Join(backupDir, filename)
		result, err := backup.ExportToFile(db, path)
		if err != nil {
			log.Printf("[backup] FAILED to export: %v", err)
			continue
		}
		log.Printf("[backup] saved: %s (categories=%d items=%d inventory=%d records=%d)",
			path, result.CategoryCount, result.ItemCount, result.InventoryCount, result.RecordCount)

		// Sync to NAS
		if _, err := os.Stat(nasMount); err == nil {
			nasPath := filepath.Join(nasMount, filename)
			if err := copyFile(path, nasPath); err != nil {
				log.Printf("[backup] NAS sync FAILED: %v", err)
			} else {
				log.Printf("[backup] NAS sync OK: %s", nasPath)
			}
		} else {
			log.Printf("[backup] NAS not mounted at %s, skipping sync", nasMount)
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

package service

import (
	"database/sql"
	"fmt"
	"testing"
	"time"

	_ "github.com/mattn/go-sqlite3"
	"home-stock/internal/model"
	"home-stock/internal/repository"
)

// benchDB creates an in-memory SQLite database seeded with realistic test data.
func benchDB() *sql.DB {
	db, err := sql.Open("sqlite3", ":memory:")
	if err != nil {
		panic(fmt.Sprintf("open db: %v", err))
	}

	schema := `
	CREATE TABLE categories (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		name TEXT NOT NULL,
		created_at DATETIME DEFAULT CURRENT_TIMESTAMP
	);
	CREATE TABLE items (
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
	CREATE TABLE inventory (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		item_id INTEGER UNIQUE NOT NULL,
		quantity REAL NOT NULL DEFAULT 0,
		updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (item_id) REFERENCES items(id)
	);
	CREATE TABLE consumption_records (
		id INTEGER PRIMARY KEY AUTOINCREMENT,
		item_id INTEGER NOT NULL,
		quantity REAL NOT NULL,
		record_type TEXT NOT NULL,
		record_date DATE NOT NULL,
		expiry_date DATE,
		created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (item_id) REFERENCES items(id)
	);
	CREATE TABLE shopping_list_items (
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
	);
	CREATE INDEX idx_items_barcode ON items(barcode);
	CREATE INDEX idx_inventory_item ON inventory(item_id);
	CREATE INDEX idx_consumption_item ON consumption_records(item_id);
	CREATE INDEX idx_consumption_date ON consumption_records(record_date);
	`
	if _, err := db.Exec(schema); err != nil {
		panic(fmt.Sprintf("exec schema: %v", err))
	}

	// Seed categories
	cats := []string{"食品", "饮料", "日用品", "药品", "水果"}
	for _, name := range cats {
		if _, err := db.Exec("INSERT INTO categories (name) VALUES (?)", name); err != nil {
			panic(fmt.Sprintf("insert category: %v", err))
		}
	}

	// Seed 50 items with inventory and 30 days of consumption records
	now := time.Now()
	for i := 1; i <= 50; i++ {
		barcode := fmt.Sprintf("B%05d", i)
		name := fmt.Sprintf("商品%d", i)
		catID := (i % 5) + 1
		threshold := 5
		unit := "件"
		expiryDays := (i % 30) + 1

		if _, err := db.Exec(
			"INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES (?, ?, ?, ?, ?, ?)",
			barcode, name, catID, unit, threshold, expiryDays,
		); err != nil {
			panic(fmt.Sprintf("insert item: %v", err))
		}

		qty := float64((i * 17) % 100)
		if _, err := db.Exec("INSERT INTO inventory (item_id, quantity) VALUES (?, ?)", i, qty); err != nil {
			panic(fmt.Sprintf("insert inventory: %v", err))
		}

		for d := 0; d < 30; d++ {
			date := now.AddDate(0, 0, -d).Format("2006-01-02")
			consumeQty := float64((i*d)%20) + 1
			if _, err := db.Exec(
				"INSERT INTO consumption_records (item_id, quantity, record_type, record_date) VALUES (?, ?, ?, ?)",
				i, consumeQty, "consume", date,
			); err != nil {
				panic(fmt.Sprintf("insert consume record: %v", err))
			}
		}
	}

	return db
}

// BenchmarkConsumeInventory benchmarks the ConsumeInventory service function.
func BenchmarkConsumeInventory(b *testing.B) {
	db := benchDB()
	defer db.Close()
	repo := repository.New(db)
	svc := New(repo)

	itemID := int64(1)

	b.ResetTimer()
	b.ReportAllocs()

	for i := 0; i < b.N; i++ {
		req := model.ConsumeRequest{
			ItemID:     itemID,
			Quantity:   1,
			RecordDate: time.Now().Format("2006-01-02"),
		}
		_ = svc.ConsumeInventory(req)
	}
}

// BenchmarkForecast benchmarks the Forecast service function.
func BenchmarkForecast(b *testing.B) {
	db := benchDB()
	defer db.Close()
	repo := repository.New(db)
	svc := New(repo)

	b.ResetTimer()
	b.ReportAllocs()

	for i := 0; i < b.N; i++ {
		_, _ = svc.Forecast(30)
	}
}

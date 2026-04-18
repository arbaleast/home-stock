package backup

import (
	"database/sql"
	"encoding/json"
	"fmt"
	"os"
	"time"

	"home-stock/internal/model"
)

type ExportedData struct {
	Version            string                    `json:"version"`
	ExportedAt         string                    `json:"exported_at"`
	Categories         []model.Category          `json:"categories"`
	Items              []model.Item              `json:"items"`
	Inventory          []model.Inventory         `json:"inventory"`
	ConsumptionRecords []model.ConsumptionRecord `json:"consumption_records"`
}

type BackupResult struct {
	CategoryCount  int `json:"category_count"`
	ItemCount      int `json:"item_count"`
	InventoryCount int `json:"inventory_count"`
	RecordCount    int `json:"record_count"`
}

func Export(db *sql.DB) (*ExportedData, error) {
	data := &ExportedData{
		Version:    "1.0",
		ExportedAt: time.Now().Format("2006-01-02T15:04:05Z07:00"),
	}

	// Categories
	rows, err := db.Query("SELECT id, name, created_at FROM categories ORDER BY id")
	if err != nil {
		return nil, fmt.Errorf("categories: %w", err)
	}
	for rows.Next() {
		var c model.Category
		if err := rows.Scan(&c.ID, &c.Name, &c.CreatedAt); err != nil {
			rows.Close()
			return nil, err
		}
		data.Categories = append(data.Categories, c)
	}
	rows.Close()

	// Items
	rows2, err := db.Query("SELECT id, barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at FROM items ORDER BY id")
	if err != nil {
		return nil, fmt.Errorf("items: %w", err)
	}
	for rows2.Next() {
		var i model.Item
		var brand sql.NullString
		var expiryDays sql.NullInt64
		if err := rows2.Scan(&i.ID, &i.Barcode, &i.Name, &brand, &i.CategoryID, &i.Unit, &i.Threshold, &expiryDays, &i.CreatedAt, &i.UpdatedAt); err != nil {
			rows2.Close()
			return nil, err
		}
		i.Brand = brand.String
		i.ExpiryDays = int(expiryDays.Int64)
		data.Items = append(data.Items, i)
	}
	rows2.Close()

	// Inventory
	rows3, err := db.Query("SELECT id, item_id, quantity, updated_at FROM inventory ORDER BY id")
	if err != nil {
		return nil, fmt.Errorf("inventory: %w", err)
	}
	for rows3.Next() {
		var inv model.Inventory
		if err := rows3.Scan(&inv.ID, &inv.ItemID, &inv.Quantity, &inv.UpdatedAt); err != nil {
			rows3.Close()
			return nil, err
		}
		data.Inventory = append(data.Inventory, inv)
	}
	rows3.Close()

	// Consumption records
	rows4, err := db.Query("SELECT id, item_id, quantity, record_type, record_date, expiry_date, created_at FROM consumption_records ORDER BY id")
	if err != nil {
		return nil, fmt.Errorf("consumption_records: %w", err)
	}
	for rows4.Next() {
		var r model.ConsumptionRecord
		var expiryDate sql.NullString
		if err := rows4.Scan(&r.ID, &r.ItemID, &r.Quantity, &r.RecordType, &r.RecordDate, &expiryDate, &r.CreatedAt); err != nil {
			rows4.Close()
			return nil, err
		}
		r.ExpiryDate = expiryDate.String
		data.ConsumptionRecords = append(data.ConsumptionRecords, r)
	}
	rows4.Close()

	return data, nil
}

func ExportToFile(db *sql.DB, path string) (*BackupResult, error) {
	data, err := Export(db)
	if err != nil {
		return nil, err
	}
	f, err := os.Create(path)
	if err != nil {
		return nil, err
	}
	defer f.Close()
	enc := json.NewEncoder(f)
	enc.SetIndent("", "  ")
	if err := enc.Encode(data); err != nil {
		return nil, err
	}
	return &BackupResult{
		CategoryCount:  len(data.Categories),
		ItemCount:      len(data.Items),
		InventoryCount: len(data.Inventory),
		RecordCount:    len(data.ConsumptionRecords),
	}, nil
}

func Import(db *sql.DB, data *ExportedData) (*BackupResult, error) {
	tx, err := db.Begin()
	if err != nil {
		return nil, err
	}
	defer tx.Rollback()

	// Clear existing data
	_, err = tx.Exec("DELETE FROM consumption_records")
	if err != nil {
		return nil, fmt.Errorf("clear consumption_records: %w", err)
	}
	_, err = tx.Exec("DELETE FROM inventory")
	if err != nil {
		return nil, fmt.Errorf("clear inventory: %w", err)
	}
	_, err = tx.Exec("DELETE FROM items")
	if err != nil {
		return nil, fmt.Errorf("clear items: %w", err)
	}
	_, err = tx.Exec("DELETE FROM categories")
	if err != nil {
		return nil, fmt.Errorf("clear categories: %w", err)
	}

	// Import categories
	for _, c := range data.Categories {
		_, err = tx.Exec("INSERT INTO categories (id, name, created_at) VALUES (?, ?, ?)",
			c.ID, c.Name, c.CreatedAt)
		if err != nil {
			return nil, fmt.Errorf("category %d: %w", c.ID, err)
		}
	}

	// Import items
	for _, i := range data.Items {
		_, err = tx.Exec("INSERT INTO items (id, barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
			i.ID, i.Barcode, i.Name, i.Brand, i.CategoryID, i.Unit, i.Threshold, i.ExpiryDays, i.CreatedAt, i.UpdatedAt)
		if err != nil {
			return nil, fmt.Errorf("item %d: %w", i.ID, err)
		}
	}

	// Import inventory
	for _, inv := range data.Inventory {
		_, err = tx.Exec("INSERT INTO inventory (id, item_id, quantity, updated_at) VALUES (?, ?, ?, ?)",
			inv.ID, inv.ItemID, inv.Quantity, inv.UpdatedAt)
		if err != nil {
			return nil, fmt.Errorf("inventory %d: %w", inv.ID, err)
		}
	}

	// Import consumption records
	for _, r := range data.ConsumptionRecords {
		_, err = tx.Exec("INSERT INTO consumption_records (id, item_id, quantity, record_type, record_date, expiry_date, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
			r.ID, r.ItemID, r.Quantity, r.RecordType, r.RecordDate, r.ExpiryDate, r.CreatedAt)
		if err != nil {
			return nil, fmt.Errorf("record %d: %w", r.ID, err)
		}
	}

	if err := tx.Commit(); err != nil {
		return nil, err
	}

	return &BackupResult{
		CategoryCount:  len(data.Categories),
		ItemCount:      len(data.Items),
		InventoryCount: len(data.Inventory),
		RecordCount:    len(data.ConsumptionRecords),
	}, nil
}

func ParseJSON(path string) (*ExportedData, error) {
	f, err := os.Open(path)
	if err != nil {
		return nil, err
	}
	defer f.Close()
	var data ExportedData
	if err := json.NewDecoder(f).Decode(&data); err != nil {
		return nil, err
	}
	return &data, nil
}

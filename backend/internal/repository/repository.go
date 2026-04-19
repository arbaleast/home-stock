package repository

import (
	"database/sql"
	"math"
	"time"

	"home-stock/internal/model"
)

type Repository struct {
	db *sql.DB
}

func New(db *sql.DB) *Repository {
	return &Repository{db: db}
}

func (r *Repository) DB() *sql.DB {
	return r.db
}

func (r *Repository) BeginTx() (*sql.Tx, error) {
	return r.db.Begin()
}

// Category operations

func (r *Repository) GetCategories(since string) ([]model.Category, error) {
	query := "SELECT id, name, created_at FROM categories"
	var args []interface{}
	if since != "" {
		query += " WHERE created_at > ?"
		args = append(args, since)
	}
	query += " ORDER BY id"
	rows, err := r.db.Query(query, args...)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var cats []model.Category
	for rows.Next() {
		var c model.Category
		if err := rows.Scan(&c.ID, &c.Name, &c.CreatedAt); err != nil {
			return nil, err
		}
		cats = append(cats, c)
	}
	return cats, rows.Err()
}

func (r *Repository) CreateCategory(name string) (*model.Category, error) {
	res, err := r.db.Exec("INSERT INTO categories (name, created_at) VALUES (?, ?)", name, time.Now())
	if err != nil {
		return nil, err
	}
	id, _ := res.LastInsertId()
	return &model.Category{ID: id, Name: name, CreatedAt: time.Now()}, nil
}

func (r *Repository) DeleteCategory(id int64) error {
	_, err := r.db.Exec("DELETE FROM categories WHERE id = ?", id)
	return err
}

func (r *Repository) UpdateCategory(id int64, name string) (*model.Category, error) {
	_, err := r.db.Exec("UPDATE categories SET name = ? WHERE id = ?", name, id)
	if err != nil {
		return nil, err
	}
	return r.GetCategoryByID(id)
}

func (r *Repository) GetCategoryByID(id int64) (*model.Category, error) {
	var c model.Category
	err := r.db.QueryRow("SELECT id, name, created_at FROM categories WHERE id = ?", id).
		Scan(&c.ID, &c.Name, &c.CreatedAt)
	if err != nil {
		return nil, err
	}
	return &c, nil
}

// Item operations

func (r *Repository) GetItems(categoryID *int64, since string) ([]model.Item, error) {
	var rows *sql.Rows
	var err error
	if categoryID != nil {
		query := "SELECT id, barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at FROM items WHERE category_id = ?"
		var args []interface{}
		args = append(args, *categoryID)
		if since != "" {
			query += " AND updated_at > ?"
			args = append(args, since)
		}
		query += " ORDER BY name"
		rows, err = r.db.Query(query, args...)
	} else {
		query := "SELECT id, barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at FROM items"
		var args []interface{}
		if since != "" {
			query += " WHERE updated_at > ?"
			args = append(args, since)
		}
		query += " ORDER BY name"
		rows, err = r.db.Query(query, args...)
	}
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var items []model.Item
	for rows.Next() {
		var i model.Item
		var brand sql.NullString
		if err := rows.Scan(&i.ID, &i.Barcode, &i.Name, &brand, &i.CategoryID, &i.Unit, &i.Threshold, &i.ExpiryDays, &i.CreatedAt, &i.UpdatedAt); err != nil {
			return nil, err
		}
		i.Brand = brand.String
		items = append(items, i)
	}
	return items, rows.Err()
}

func (r *Repository) GetItemByBarcode(barcode string) (*model.Item, error) {
	var i model.Item
	var brand sql.NullString
	err := r.db.QueryRow(
		"SELECT id, barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at FROM items WHERE barcode = ?",
		barcode,
	).Scan(&i.ID, &i.Barcode, &i.Name, &brand, &i.CategoryID, &i.Unit, &i.Threshold, &i.ExpiryDays, &i.CreatedAt, &i.UpdatedAt)
	if err != nil {
		return nil, err
	}
	i.Brand = brand.String
	return &i, nil
}

func (r *Repository) GetItemByID(id int64) (*model.Item, error) {
	var i model.Item
	var brand sql.NullString
	err := r.db.QueryRow(
		"SELECT id, barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at FROM items WHERE id = ?",
		id,
	).Scan(&i.ID, &i.Barcode, &i.Name, &brand, &i.CategoryID, &i.Unit, &i.Threshold, &i.ExpiryDays, &i.CreatedAt, &i.UpdatedAt)
	if err != nil {
		return nil, err
	}
	i.Brand = brand.String
	return &i, nil
}

func (r *Repository) CreateItem(req model.CreateItemRequest) (*model.Item, error) {
	now := time.Now()
	tx, err := r.db.Begin()
	if err != nil {
		return nil, err
	}
	defer tx.Rollback()

	res, err := tx.Exec(
		"INSERT INTO items (barcode, name, brand, category_id, unit, threshold, expiry_days, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
		req.Barcode, req.Name, req.Brand, req.CategoryID, req.Unit, req.Threshold, req.ExpiryDays, now, now,
	)
	if err != nil {
		return nil, err
	}
	id, _ := res.LastInsertId()
	// Also create inventory record with 0 quantity
	_, err = tx.Exec("INSERT INTO inventory (item_id, quantity, updated_at) VALUES (?, 0, ?)", id, now)
	if err != nil {
		return nil, err
	}
	if err := tx.Commit(); err != nil {
		return nil, err
	}
	return &model.Item{
		ID: id, Barcode: req.Barcode, Name: req.Name, Brand: req.Brand,
		CategoryID: req.CategoryID, Unit: req.Unit, Threshold: req.Threshold,
		CreatedAt: now, UpdatedAt: now,
	}, nil
}

func (r *Repository) UpdateItem(id int64, req model.UpdateItemRequest) error {
	item, err := r.GetItemByID(id)
	if err != nil {
		return err
	}
	if req.Name == "" {
		req.Name = item.Name
	}
	if req.Brand == "" {
		req.Brand = item.Brand
	}
	if req.CategoryID == 0 {
		req.CategoryID = item.CategoryID
	}
	if req.Unit == "" {
		req.Unit = item.Unit
	}
	if req.Threshold == 0 {
		req.Threshold = item.Threshold
	}
	if req.ExpiryDays == 0 {
		req.ExpiryDays = item.ExpiryDays
	}
	_, err = r.db.Exec(
		"UPDATE items SET name=?, brand=?, category_id=?, unit=?, threshold=?, expiry_days=?, updated_at=? WHERE id=?",
		req.Name, req.Brand, req.CategoryID, req.Unit, req.Threshold, req.ExpiryDays, time.Now(), id,
	)
	return err
}

func (r *Repository) DeleteItem(id int64) error {
	_, err := r.db.Exec("DELETE FROM items WHERE id = ?", id)
	return err
}

// Inventory operations

func (r *Repository) GetInventory(itemID int64) (*model.Inventory, error) {
	var inv model.Inventory
	err := r.db.QueryRow(
		"SELECT id, item_id, quantity, updated_at FROM inventory WHERE item_id = ?",
		itemID,
	).Scan(&inv.ID, &inv.ItemID, &inv.Quantity, &inv.UpdatedAt)
	if err != nil {
		return nil, err
	}
	return &inv, nil
}

func (r *Repository) GetInventoryByItemID(itemID int64) (float64, error) {
	var qty float64
	err := r.db.QueryRow("SELECT quantity FROM inventory WHERE item_id = ?", itemID).Scan(&qty)
	if err != nil {
		return 0, err
	}
	return qty, nil
}

func (r *Repository) SetInventoryQuantity(itemID int64, qty float64) error {
	_, err := r.db.Exec(
		"UPDATE inventory SET quantity = ?, updated_at = ? WHERE item_id = ?",
		qty, time.Now(), itemID,
	)
	return err
}

func (r *Repository) GetItemsWithInventory(categoryID *int64, lowStockOnly bool, since string) ([]model.ItemWithInventory, error) {
	query := `
		SELECT i.id, i.barcode, i.name, i.brand, i.category_id, i.unit, i.threshold, i.expiry_days, i.created_at, i.updated_at,
		       c.name, COALESCE(inv.quantity, 0)
		FROM items i
		LEFT JOIN categories c ON i.category_id = c.id
		LEFT JOIN inventory inv ON i.id = inv.item_id
		WHERE 1=1
	`
	var args []interface{}
	if categoryID != nil {
		query += " AND i.category_id = ?"
		args = append(args, *categoryID)
	}
	if lowStockOnly {
		query += " AND COALESCE(inv.quantity, 0) <= i.threshold"
	}
	if since != "" {
		query += " AND i.updated_at > ?"
		args = append(args, since)
	}
	query += " ORDER BY i.name"

	rows, err := r.db.Query(query, args...)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var items []model.ItemWithInventory
	for rows.Next() {
		var i model.ItemWithInventory
		var brand sql.NullString
		if err := rows.Scan(&i.ID, &i.Barcode, &i.Name, &brand, &i.CategoryID, &i.Unit, &i.Threshold, &i.ExpiryDays,
			&i.CreatedAt, &i.UpdatedAt, &i.CategoryName, &i.Quantity); err != nil {
			return nil, err
		}
		i.Brand = brand.String
		i.LowStock = i.Quantity <= float64(i.Threshold)
		items = append(items, i)
	}
	return items, rows.Err()
}

// Consumption operations

func (r *Repository) AddConsumptionRecord(itemID int64, quantity float64, recordType, recordDate, expiryDate string) (*model.ConsumptionRecord, error) {
	now := time.Now()
	res, err := r.db.Exec(
		"INSERT INTO consumption_records (item_id, quantity, record_type, record_date, expiry_date, created_at) VALUES (?, ?, ?, ?, ?, ?)",
		itemID, quantity, recordType, recordDate, expiryDate, now,
	)
	if err != nil {
		return nil, err
	}
	id, _ := res.LastInsertId()
	return &model.ConsumptionRecord{ID: id, ItemID: itemID, Quantity: quantity, RecordType: recordType, RecordDate: recordDate, CreatedAt: now}, nil
}

func (r *Repository) GetConsumptionHistory(itemID int64, from, to string) ([]model.ConsumptionRecord, error) {
	query := `
		SELECT id, item_id, quantity, record_type, record_date, COALESCE(expiry_date,''), created_at
		FROM consumption_records
		WHERE item_id = ? AND record_date >= ? AND record_date <= ?
		ORDER BY record_date DESC
	`
	rows, err := r.db.Query(query, itemID, from, to)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var recs []model.ConsumptionRecord
	for rows.Next() {
		var r model.ConsumptionRecord
		if err := rows.Scan(&r.ID, &r.ItemID, &r.Quantity, &r.RecordType, &r.RecordDate, &r.ExpiryDate, &r.CreatedAt); err != nil {
			return nil, err
		}
		recs = append(recs, r)
	}
	return recs, rows.Err()
}

func (r *Repository) GetAllConsumptionHistory(from, to string) ([]model.ConsumptionRecord, error) {
	query := `
		SELECT cr.id, cr.item_id, i.name, cr.quantity, cr.record_type, cr.record_date, COALESCE(cr.expiry_date,''), cr.created_at
		FROM consumption_records cr
		LEFT JOIN items i ON cr.item_id = i.id
		WHERE cr.record_date >= ? AND cr.record_date <= ?
		ORDER BY cr.record_date DESC
		LIMIT 200
	`
	rows, err := r.db.Query(query, from, to)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var recs []model.ConsumptionRecord
	for rows.Next() {
		var r model.ConsumptionRecord
		if err := rows.Scan(&r.ID, &r.ItemID, &r.ItemName, &r.Quantity, &r.RecordType, &r.RecordDate, &r.ExpiryDate, &r.CreatedAt); err != nil {
			return nil, err
		}
		recs = append(recs, r)
	}
	return recs, rows.Err()
}

func (r *Repository) GetPurchaseRecords(itemID int64, limit int) ([]model.ConsumptionRecord, error) {
	query := `
		SELECT id, item_id, quantity, record_type, record_date, COALESCE(expiry_date,''), created_at
		FROM consumption_records
		WHERE item_id = ? AND record_type = 'purchase'
		ORDER BY expiry_date ASC, record_date DESC
		LIMIT ?
	`
	rows, err := r.db.Query(query, itemID, limit)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var recs []model.ConsumptionRecord
	for rows.Next() {
		var r model.ConsumptionRecord
		if err := rows.Scan(&r.ID, &r.ItemID, &r.Quantity, &r.RecordType, &r.RecordDate, &r.ExpiryDate, &r.CreatedAt); err != nil {
			return nil, err
		}
		recs = append(recs, r)
	}
	return recs, rows.Err()
}

func (r *Repository) GetConsumeRecords(itemID int64, limit int) ([]model.ConsumptionRecord, error) {
	query := `
		SELECT id, item_id, quantity, record_type, record_date, COALESCE(expiry_date,''), created_at
		FROM consumption_records
		WHERE item_id = ? AND record_type = 'consume'
		ORDER BY record_date DESC
		LIMIT ?
	`
	rows, err := r.db.Query(query, itemID, limit)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var recs []model.ConsumptionRecord
	for rows.Next() {
		var rec model.ConsumptionRecord
		if err := rows.Scan(&rec.ID, &rec.ItemID, &rec.Quantity, &rec.RecordType, &rec.RecordDate, &rec.ExpiryDate, &rec.CreatedAt); err != nil {
			return nil, err
		}
		recs = append(recs, rec)
	}
	return recs, rows.Err()
}

// GetExpiryAlerts returns purchase records with expiry_date within the next 'days' days.
func (r *Repository) GetExpiryAlerts(days int) ([]model.ConsumptionRecord, error) {
	query := `
		SELECT cr.id, cr.item_id, i.name, cr.quantity, cr.record_type, cr.record_date, COALESCE(cr.expiry_date,''), cr.created_at
		FROM consumption_records cr
		LEFT JOIN items i ON cr.item_id = i.id
		WHERE cr.record_type = 'purchase'
		  AND cr.expiry_date != ''
		  AND date(cr.expiry_date) <= date('now', '+' || ? || ' days')
		ORDER BY cr.expiry_date ASC
		LIMIT 100
	`
	rows, err := r.db.Query(query, days)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var recs []model.ConsumptionRecord
	for rows.Next() {
		var r model.ConsumptionRecord
		if err := rows.Scan(&r.ID, &r.ItemID, &r.ItemName, &r.Quantity, &r.RecordType, &r.RecordDate, &r.ExpiryDate, &r.CreatedAt); err != nil {
			return nil, err
		}
		recs = append(recs, r)
	}
	return recs, rows.Err()
}

// DeductFromPurchaseRecord reduces the quantity on a specific purchase record.
func (r *Repository) DeductFromPurchaseRecord(recordID int64, qty float64) error {
	_, err := r.db.Exec(
		"UPDATE consumption_records SET quantity = quantity - ? WHERE id = ? AND record_type = 'purchase'",
		qty, recordID,
	)
	return err
}

// ConsumeInventoryTx wraps the FIFO consumption logic in a single transaction.
// It deducts from purchase records, updates inventory, and adds consume record atomically.
func (r *Repository) ConsumeInventoryTx(itemID int64, consumeQty float64, recordDate string) error {
	tx, err := r.db.Begin()
	if err != nil {
		return err
	}
	defer tx.Rollback()

	// Deduct from purchase records (FIFO)
	purchaseRecs, err := func() ([]model.ConsumptionRecord, error) {
		rows, err := tx.Query(`
			SELECT id, item_id, quantity, record_type, record_date, COALESCE(expiry_date,''), created_at
			FROM consumption_records
			WHERE item_id = ? AND record_type = 'purchase'
			ORDER BY expiry_date ASC, record_date DESC
			LIMIT 100
		`, itemID)
		if err != nil {
			return nil, err
		}
		defer rows.Close()
		var recs []model.ConsumptionRecord
		for rows.Next() {
			var rec model.ConsumptionRecord
			if err := rows.Scan(&rec.ID, &rec.ItemID, &rec.Quantity, &rec.RecordType, &rec.RecordDate, &rec.ExpiryDate, &rec.CreatedAt); err != nil {
				return nil, err
			}
			recs = append(recs, rec)
		}
		return recs, rows.Err()
	}()
	if err != nil {
		return err
	}

	remaining := consumeQty
	for _, rec := range purchaseRecs {
		if remaining <= 0 {
			break
		}
		if rec.Quantity <= 0 {
			continue
		}
		deduct := math.Min(remaining, rec.Quantity)
		if _, err := tx.Exec("UPDATE consumption_records SET quantity = quantity - ? WHERE id = ? AND record_type = 'purchase'", deduct, rec.ID); err != nil {
			return err
		}
		remaining -= deduct
	}

	// Update inventory
	if _, err := tx.Exec("UPDATE inventory SET quantity = MAX(0, quantity - ?), updated_at = ? WHERE item_id = ?", consumeQty, time.Now(), itemID); err != nil {
		return err
	}

	// Add consume record
	if _, err := tx.Exec(
		"INSERT INTO consumption_records (item_id, quantity, record_type, record_date, expiry_date, created_at) VALUES (?, ?, 'consume', ?, '', ?)",
		itemID, consumeQty, recordDate, time.Now(),
	); err != nil {
		return err
	}

	return tx.Commit()
}

// CreateItemIfNotExists inserts an item only if barcode doesn't exist. Returns (created, error).
func (r *Repository) CreateItemIfNotExists(req model.CreateItemRequest) (*model.Item, bool, error) {
	// Check duplicate
	_, err := r.GetItemByBarcode(req.Barcode)
	if err == nil {
		return nil, false, nil // already exists
	}
	if err != sql.ErrNoRows {
		return nil, false, err
	}
	item, err := r.CreateItem(req)
	if err != nil {
		return nil, false, err
	}
	return item, true, nil
}

// GetMonthlyStats returns consumption and addition per month for the last N months.
func (r *Repository) GetMonthlyStats(months int) ([]model.MonthlyStat, error) {
	rows, err := r.db.Query(`
		SELECT
			strftime('%Y-%m', record_date) as month,
			COALESCE(SUM(CASE WHEN record_type = 'consume' THEN quantity ELSE 0 END), 0) as consumed,
			COALESCE(SUM(CASE WHEN record_type = 'purchase' THEN quantity ELSE 0 END), 0) as added
		FROM consumption_records
		WHERE record_date >= date('now', '-' || ? || ' months')
		GROUP BY strftime('%Y-%m', record_date)
		ORDER BY month ASC
	`, months)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var stats []model.MonthlyStat
	for rows.Next() {
		var s model.MonthlyStat
		if err := rows.Scan(&s.Month, &s.Consumed, &s.Added); err != nil {
			return nil, err
		}
		stats = append(stats, s)
	}
	return stats, rows.Err()
}

// GetCategoryStats returns consumption by category for the last N months.
func (r *Repository) GetCategoryStats(months int) ([]model.CategoryStat, error) {
	rows, err := r.db.Query(`
		SELECT
			c.id as category_id,
			c.name as category_name,
			COALESCE(SUM(cr.quantity), 0) as consumed
		FROM categories c
		LEFT JOIN items i ON i.category_id = c.id
		LEFT JOIN consumption_records cr ON cr.item_id = i.id
			AND cr.record_type = 'consume'
			AND cr.record_date >= date('now', '-' || ? || ' months')
		GROUP BY c.id, c.name
		ORDER BY consumed DESC
	`, months)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var stats []model.CategoryStat
	for rows.Next() {
		var s model.CategoryStat
		if err := rows.Scan(&s.CategoryID, &s.CategoryName, &s.Consumed); err != nil {
			return nil, err
		}
		stats = append(stats, s)
	}
	return stats, rows.Err()
}

// GetTopItems returns top consumed items for the last N months.
func (r *Repository) GetTopItems(months, limit int) ([]model.TopItemStat, error) {
	rows, err := r.db.Query(`
		SELECT
			i.id as item_id,
			i.name,
			i.brand,
			c.name as category_name,
			i.unit,
			COALESCE(SUM(cr.quantity), 0) as total_consumed
		FROM items i
		JOIN categories c ON c.id = i.category_id
		LEFT JOIN consumption_records cr ON cr.item_id = i.id
			AND cr.record_type = 'consume'
			AND cr.record_date >= date('now', '-' || ? || ' months')
		GROUP BY i.id, i.name, i.brand, c.name, i.unit
		ORDER BY total_consumed DESC
		LIMIT ?
	`, months, limit)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var stats []model.TopItemStat
	for rows.Next() {
		var s model.TopItemStat
		var brand sql.NullString
		if err := rows.Scan(&s.ItemID, &s.Name, &brand, &s.CategoryName, &s.Unit, &s.TotalConsumed); err != nil {
			return nil, err
		}
		s.Brand = brand.String
		stats = append(stats, s)
	}
	return stats, rows.Err()
}

// GetShoppingListItems returns items with inventory and consumption data for shopping list.
func (r *Repository) GetShoppingListItems(days int) ([]ShoppingItemRepo, error) {
	rows, err := r.db.Query(`
		SELECT
			i.id,
			i.name,
			COALESCE(i.brand, ''),
			COALESCE(c.name, ''),
			COALESCE(i.unit, ''),
			i.threshold,
			COALESCE(inv.quantity, 0),
			COALESCE(avg_cr.avg_daily, 0)
		FROM items i
		JOIN categories c ON c.id = i.category_id
		LEFT JOIN inventory inv ON inv.item_id = i.id
		LEFT JOIN (
			SELECT
				item_id,
				COALESCE(SUM(quantity) / MAX(1, CAST(julianday('now') - julianday(MIN(record_date)) AS REAL)), 0) as avg_daily
			FROM consumption_records
			WHERE record_type = 'consume'
				AND record_date >= date('now', '-' || ? || ' days')
			GROUP BY item_id
		) avg_cr ON avg_cr.item_id = i.id
		ORDER BY avg_cr.avg_daily DESC
	`, days)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var items []ShoppingItemRepo
	for rows.Next() {
		var item ShoppingItemRepo
		if err := rows.Scan(&item.ItemID, &item.Name, &item.Brand, &item.CategoryName,
			&item.Unit, &item.Threshold, &item.CurrentQty, &item.AvgDailyConsume); err != nil {
			return nil, err
		}
		items = append(items, item)
	}
	return items, rows.Err()
}

type ShoppingItemRepo struct {
	ItemID          int64
	Name            string
	Brand           string
	CategoryName    string
	Unit            string
	Threshold       int
	CurrentQty      float64
	AvgDailyConsume float64
}

// GetManualShoppingListItems returns manually-added shopping list items.
func (r *Repository) GetManualShoppingListItems() ([]ManualShoppingItem, error) {
	rows, err := r.db.Query(`
		SELECT id, item_id, name, unit, category_name, current_qty, recommended_qty, is_purchased, notes, created_at
		FROM shopping_list_items
		WHERE is_purchased = FALSE
		ORDER BY created_at DESC
	`)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var items []ManualShoppingItem
	for rows.Next() {
		var item ManualShoppingItem
		if err := rows.Scan(&item.ID, &item.ItemID, &item.Name, &item.Unit, &item.CategoryName,
			&item.CurrentQty, &item.RecommendedQty, &item.IsPurchased, &item.Notes, &item.CreatedAt); err != nil {
			return nil, err
		}
		items = append(items, item)
	}
	return items, rows.Err()
}

// AddShoppingListItem inserts a manual shopping list item.
func (r *Repository) AddShoppingListItem(item *ManualShoppingItem) error {
	result, err := r.db.Exec(`
		INSERT INTO shopping_list_items (item_id, name, unit, category_name, current_qty, recommended_qty, notes)
		VALUES (?, ?, ?, ?, ?, ?, ?)
	`, item.ItemID, item.Name, item.Unit, item.CategoryName, item.CurrentQty, item.RecommendedQty, item.Notes)
	if err != nil {
		return err
	}
	id, _ := result.LastInsertId()
	item.ID = id
	return nil
}

// DeleteShoppingListItem removes a manual shopping list item.
func (r *Repository) DeleteShoppingListItem(id int64) error {
	_, err := r.db.Exec("DELETE FROM shopping_list_items WHERE id = ?", id)
	return err
}

// GetItemForShoppingList returns item details needed for adding to shopping list.
func (r *Repository) GetItemForShoppingList(itemID int64) (*ItemForShoppingList, error) {
	row := r.db.QueryRow(`
		SELECT i.id, i.name, COALESCE(i.brand, ''), COALESCE(c.name, ''), COALESCE(i.unit, ''),
			   i.threshold, COALESCE(inv.quantity, 0),
			   COALESCE((SELECT SUM(quantity) / MAX(1, CAST(julianday('now') - julianday(MIN(record_date)) AS REAL))
						 FROM consumption_records WHERE item_id = i.id AND record_type = 'consume' AND record_date >= date('now', '-30 days')), 0)
		FROM items i
		JOIN categories c ON c.id = i.category_id
		LEFT JOIN inventory inv ON inv.item_id = i.id
		WHERE i.id = ?
	`, itemID)
	var it ItemForShoppingList
	if err := row.Scan(&it.ItemID, &it.Name, &it.Brand, &it.CategoryName, &it.Unit,
		&it.Threshold, &it.CurrentQty, &it.AvgDailyConsume); err != nil {
		return nil, err
	}
	return &it, nil
}

type ManualShoppingItem struct {
	ID             int64
	ItemID         int64
	Name           string
	Unit           string
	CategoryName   string
	CurrentQty     float64
	RecommendedQty float64
	IsPurchased    bool
	Notes          string
	CreatedAt      string
}

type ItemForShoppingList struct {
	ItemID          int64
	Name            string
	Brand           string
	CategoryName    string
	Unit            string
	Threshold       int
	CurrentQty      float64
	AvgDailyConsume float64
}

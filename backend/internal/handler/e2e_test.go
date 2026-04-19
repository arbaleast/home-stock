package handler

import (
	"bytes"
	"database/sql"
	"encoding/json"
	"fmt"
	"net/http"
	"net/http/httptest"
	"testing"

	_ "github.com/mattn/go-sqlite3"
	"github.com/gin-gonic/gin"

	"home-stock/internal/model"
	"home-stock/internal/repository"
	"home-stock/internal/service"
)

// testServer holds a test HTTP server with a clean in-memory database.
type testServer struct {
	DB     *sql.DB
	Server *httptest.Server
}

func (ts *testServer) Close() {
	ts.DB.Close()
	ts.Server.Close()
}

// newTestServer creates a test server with a fresh in-memory SQLite DB
// and a Handler wired to it. Each test gets its own isolated DB.
func newTestServer() *testServer {
	gin.SetMode(gin.TestMode)

	db, err := sql.Open("sqlite3", ":memory:")
	if err != nil {
		panic(fmt.Sprintf("open db: %v", err))
	}

	if _, err := db.Exec("PRAGMA foreign_keys = ON"); err != nil {
		panic(fmt.Sprintf("enable fk: %v", err))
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
	`
	if _, err := db.Exec(schema); err != nil {
		panic(fmt.Sprintf("exec schema: %v", err))
	}

	repo := repository.New(db)
	svc := service.New(repo)
	h := New(repo, svc)

	r := gin.New()
	h.RegisterRoutes(r)

	return &testServer{
		DB:     db,
		Server: httptest.NewServer(r),
	}
}

// --- Categories API tests ---

func TestCategories_GetCategories_Empty(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	resp, err := http.Get(ts.Server.URL + "/api/v1/categories")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var cats []model.Category
	if err := json.NewDecoder(resp.Body).Decode(&cats); err != nil {
		t.Fatalf("decode response: %v", err)
	}

	if len(cats) != 0 {
		t.Errorf("expected empty array, got %d items", len(cats))
	}
}

func TestCategories_GetCategories_WithData(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	// Seed two categories
	seedSQL := `
	INSERT INTO categories (name) VALUES ('食品');
	INSERT INTO categories (name) VALUES ('饮料');
	`
	if _, err := ts.DB.Exec(seedSQL); err != nil {
		t.Fatalf("seed categories: %v", err)
	}

	resp, err := http.Get(ts.Server.URL + "/api/v1/categories")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var cats []model.Category
	if err := json.NewDecoder(resp.Body).Decode(&cats); err != nil {
		t.Fatalf("decode response: %v", err)
	}

	if len(cats) != 2 {
		t.Errorf("expected 2 categories, got %d", len(cats))
	}
	if cats[0].Name == "" || cats[0].ID == 0 {
		t.Errorf("category fields missing: %+v", cats[0])
	}
}

func TestCategories_CreateCategory_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	body := `{"name": "日用品"}`
	resp, err := http.Post(ts.Server.URL+"/api/v1/categories", "application/json",
		bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("POST request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusCreated {
		t.Errorf("expected 201, got %d", resp.StatusCode)
	}

	var cat model.Category
	if err := json.NewDecoder(resp.Body).Decode(&cat); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if cat.Name != "日用品" || cat.ID == 0 {
		t.Errorf("unexpected category: %+v", cat)
	}
}

func TestCategories_CreateCategory_EmptyName(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	body := `{"name": ""}`
	resp, err := http.Post(ts.Server.URL+"/api/v1/categories", "application/json",
		bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("POST request failed: %v", err)
	}
	defer resp.Body.Close()

	// binding:"required" on Name field causes gin to return 400
	if resp.StatusCode != http.StatusBadRequest {
		t.Errorf("expected 400, got %d", resp.StatusCode)
	}
}

func TestCategories_CreateCategory_DuplicateName(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	// Categories table has no UNIQUE constraint, so duplicate succeeds with 200.
	// This test documents actual behavior; the DB schema allows duplicate names.
	body := `{"name": "食品"}`
	resp1, err := http.Post(ts.Server.URL+"/api/v1/categories", "application/json",
		bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("first POST failed: %v", err)
	}
	resp1.Body.Close()

	resp2, err := http.Post(ts.Server.URL+"/api/v1/categories", "application/json",
		bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("second POST failed: %v", err)
	}
	defer resp2.Body.Close()

	// No UNIQUE constraint → 201 Created, not an error
	if resp2.StatusCode != http.StatusCreated {
		t.Errorf("expected 201 (no unique constraint), got %d", resp2.StatusCode)
	}
}

func TestCategories_UpdateCategory_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	// Seed a category
	if _, err := ts.DB.Exec("INSERT INTO categories (name) VALUES ('旧名称')"); err != nil {
		t.Fatalf("seed: %v", err)
	}

	body := `{"name": "新名称"}`
	url := fmt.Sprintf("%s/api/v1/categories/1", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodPut, url, bytes.NewBufferString(body))
	req.Header.Set("Content-Type", "application/json")
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("PUT request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var cat model.Category
	if err := json.NewDecoder(resp.Body).Decode(&cat); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if cat.Name != "新名称" {
		t.Errorf("expected name '新名称', got '%s'", cat.Name)
	}
}

func TestCategories_UpdateCategory_NotFound(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	body := `{"name": "新名称"}`
	url := fmt.Sprintf("%s/api/v1/categories/999", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodPut, url, bytes.NewBufferString(body))
	req.Header.Set("Content-Type", "application/json")
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("PUT request failed: %v", err)
	}
	defer resp.Body.Close()

	// UPDATE returns 200 even if no rows matched (SQLite UPDATE behavior).
	// Repo UpdateCategory calls GetCategoryByID after UPDATE; that returns sql.ErrNoRows → 500.
	if resp.StatusCode != http.StatusInternalServerError {
		t.Errorf("expected 500 for non-existent id, got %d", resp.StatusCode)
	}
}

func TestCategories_UpdateCategory_InvalidID(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	body := `{"name": "新名称"}`
	url := fmt.Sprintf("%s/api/v1/categories/abc", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodPut, url, bytes.NewBufferString(body))
	req.Header.Set("Content-Type", "application/json")
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("PUT request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusBadRequest {
		t.Errorf("expected 400 for invalid id, got %d", resp.StatusCode)
	}
}

func TestCategories_DeleteCategory_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	if _, err := ts.DB.Exec("INSERT INTO categories (name) VALUES ('待删除')"); err != nil {
		t.Fatalf("seed: %v", err)
	}

	url := fmt.Sprintf("%s/api/v1/categories/1", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodDelete, url, nil)
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("DELETE request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	// Verify it's gone
	var count int
	if err := ts.DB.QueryRow("SELECT COUNT(*) FROM categories WHERE id = 1").Scan(&count); err != nil {
		t.Fatalf("count query: %v", err)
	}
	if count != 0 {
		t.Errorf("expected category to be deleted, still found %d rows", count)
	}
}

func TestCategories_DeleteCategory_WithReferencedItems(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	// Create category → item (FK reference)
	if _, err := ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')"); err != nil {
		t.Fatalf("insert category: %v", err)
	}
	if _, err := ts.DB.Exec(
		"INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('TEST001', '测试商品', 1, '件', 2, 30)"); err != nil {
		t.Fatalf("insert item: %v", err)
	}

	url := fmt.Sprintf("%s/api/v1/categories/1", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodDelete, url, nil)
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("DELETE request failed: %v", err)
	}
	defer resp.Body.Close()

	// SQLite FK constraint: DELETE fails → handler returns 500
	if resp.StatusCode != http.StatusInternalServerError {
		t.Errorf("expected 500 when deleting category with items, got %d", resp.StatusCode)
	}
}

func TestCategories_DeleteCategory_NotFound(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	url := fmt.Sprintf("%s/api/v1/categories/999", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodDelete, url, nil)
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("DELETE request failed: %v", err)
	}
	defer resp.Body.Close()

	// SQLite DELETE succeeds even for non-existent row → returns 200
	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200 for non-existent id, got %d", resp.StatusCode)
	}
}

// --- Items API tests ---

func TestItems_GetItems_Empty(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	resp, err := http.Get(ts.Server.URL + "/api/v1/items")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var items []model.Item
	if err := json.NewDecoder(resp.Body).Decode(&items); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if len(items) != 0 {
		t.Errorf("expected empty array, got %d items", len(items))
	}
}

func TestItems_GetItems_WithData(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	// Seed category + item
	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '牛奶', 1, '盒', 5, 7)")

	resp, err := http.Get(ts.Server.URL + "/api/v1/items")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var items []model.Item
	if err := json.NewDecoder(resp.Body).Decode(&items); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if len(items) != 1 {
		t.Errorf("expected 1 item, got %d", len(items))
	}
	if items[0].Barcode != "B001" {
		t.Errorf("expected barcode 'B001', got '%s'", items[0].Barcode)
	}
}

func TestItems_GetItems_FilterByCategory(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO categories (name) VALUES ('饮料')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '牛奶', 1, '盒', 5, 7)")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B002', '可乐', 2, '瓶', 5, 30)")

	resp, err := http.Get(ts.Server.URL + "/api/v1/items?category_id=1")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	var items []model.Item
	if err := json.NewDecoder(resp.Body).Decode(&items); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if len(items) != 1 {
		t.Errorf("expected 1 item filtered by category_id=1, got %d", len(items))
	}
	if items[0].CategoryID != 1 {
		t.Errorf("expected category_id=1, got %d", items[0].CategoryID)
	}
}

func TestItems_GetItemByBarcode_Found(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '牛奶', 1, '盒', 5, 7)")
	ts.DB.Exec("INSERT INTO inventory (item_id, quantity) VALUES (1, 3.0)")

	resp, err := http.Get(ts.Server.URL + "/api/v1/items/barcode/B001")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var result map[string]interface{}
	if err := json.NewDecoder(resp.Body).Decode(&result); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	item := result["item"].(map[string]interface{})
	if item["barcode"] != "B001" {
		t.Errorf("expected barcode 'B001', got '%v'", item["barcode"])
	}
	qty := result["quantity"].(float64)
	if qty != 3.0 {
		t.Errorf("expected quantity 3.0, got %v", qty)
	}
}

func TestItems_GetItemByBarcode_NotFound(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	resp, err := http.Get(ts.Server.URL + "/api/v1/items/barcode/NONEXISTENT")
	if err != nil {
		t.Fatalf("GET request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusNoContent {
		t.Errorf("expected 204, got %d", resp.StatusCode)
	}
}

func TestItems_CreateItem_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")

	body := `{"barcode":"B001","name":"牛奶","category_id":1,"unit":"盒","threshold":5,"expiry_days":7}`
	resp, err := http.Post(ts.Server.URL+"/api/v1/items", "application/json", bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("POST request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusCreated {
		t.Errorf("expected 201, got %d", resp.StatusCode)
	}

	var item model.Item
	if err := json.NewDecoder(resp.Body).Decode(&item); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if item.Barcode != "B001" || item.ID == 0 {
		t.Errorf("unexpected item: %+v", item)
	}
}

func TestItems_CreateItem_MissingRequiredFields(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	// Missing barcode
	body := `{"name":"牛奶","category_id":1,"unit":"盒","threshold":5}`
	resp, _ := http.Post(ts.Server.URL+"/api/v1/items", "application/json", bytes.NewBufferString(body))
	if resp.StatusCode != http.StatusBadRequest {
		t.Errorf("expected 400 for missing barcode, got %d", resp.StatusCode)
	}
	resp.Body.Close()

	// Missing name
	body = `{"barcode":"B001","category_id":1,"unit":"盒","threshold":5}`
	resp2, _ := http.Post(ts.Server.URL+"/api/v1/items", "application/json", bytes.NewBufferString(body))
	if resp2.StatusCode != http.StatusBadRequest {
		t.Errorf("expected 400 for missing name, got %d", resp2.StatusCode)
	}
	resp2.Body.Close()

	// threshold=0 fails gt=0 validation
	body = `{"barcode":"B001","name":"牛奶","category_id":1,"unit":"盒","threshold":0}`
	resp3, _ := http.Post(ts.Server.URL+"/api/v1/items", "application/json", bytes.NewBufferString(body))
	if resp3.StatusCode != http.StatusBadRequest {
		t.Errorf("expected 400 for threshold=0, got %d", resp3.StatusCode)
	}
	resp3.Body.Close()
}

func TestItems_CreateItem_DuplicateBarcode(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '牛奶', 1, '盒', 5, 7)")

	body := `{"barcode":"B001","name":"牛奶2","category_id":1,"unit":"盒","threshold":5,"expiry_days":7}`
	resp, err := http.Post(ts.Server.URL+"/api/v1/items", "application/json", bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("POST request failed: %v", err)
	}
	defer resp.Body.Close()

	// UNIQUE constraint violation → 500
	if resp.StatusCode != http.StatusInternalServerError {
		t.Errorf("expected 500 for duplicate barcode, got %d", resp.StatusCode)
	}
}

func TestItems_UpdateItem_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '牛奶', 1, '盒', 5, 7)")

	body := `{"name": "酸奶"}`
	url := fmt.Sprintf("%s/api/v1/items/1", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodPut, url, bytes.NewBufferString(body))
	req.Header.Set("Content-Type", "application/json")
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("PUT request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}
}

func TestItems_UpdateItem_NotFound(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	body := `{"name": "酸奶"}`
	url := fmt.Sprintf("%s/api/v1/items/999", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodPut, url, bytes.NewBufferString(body))
	req.Header.Set("Content-Type", "application/json")
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("PUT request failed: %v", err)
	}
	defer resp.Body.Close()

	// GetItemByID returns sql.ErrNoRows → repo error → handler 500
	if resp.StatusCode != http.StatusInternalServerError {
		t.Errorf("expected 500 for non-existent id, got %d", resp.StatusCode)
	}
}

func TestItems_DeleteItem_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '牛奶', 1, '盒', 5, 7)")

	url := fmt.Sprintf("%s/api/v1/items/1", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodDelete, url, nil)
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("DELETE request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var count int
	ts.DB.QueryRow("SELECT COUNT(*) FROM items WHERE id = 1").Scan(&count)
	if count != 0 {
		t.Errorf("expected item deleted, found %d", count)
	}
}

func TestItems_DeleteItem_NotFound(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	url := fmt.Sprintf("%s/api/v1/items/999", ts.Server.URL)
	req, _ := http.NewRequest(http.MethodDelete, url, nil)
	resp, err := http.DefaultClient.Do(req)
	if err != nil {
		t.Fatalf("DELETE request failed: %v", err)
	}
	defer resp.Body.Close()

	// SQLite DELETE succeeds with 0 rows affected → returns 200
	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200 for non-existent id, got %d", resp.StatusCode)
	}
}

func TestItems_BatchImport_Success(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO categories (name) VALUES ('饮料')")

	body := `{
		"items": [
			{"barcode":"B001","name":"牛奶","category_id":1,"unit":"盒","threshold":5,"expiry_days":7},
			{"barcode":"B002","name":"可乐","category_id":2,"unit":"瓶","threshold":3,"expiry_days":30}
		]
	}`
	resp, err := http.Post(ts.Server.URL+"/api/v1/items/batch-import", "application/json", bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("POST request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var result model.BatchImportResult
	if err := json.NewDecoder(resp.Body).Decode(&result); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if result.Imported != 2 {
		t.Errorf("expected imported=2, got %d", result.Imported)
	}
	if result.Skipped != 0 {
		t.Errorf("expected skipped=0, got %d", result.Skipped)
	}
}

func TestItems_BatchImport_PartialFailure(t *testing.T) {
	ts := newTestServer()
	defer ts.Close()

	ts.DB.Exec("INSERT INTO categories (name) VALUES ('食品')")
	ts.DB.Exec("INSERT INTO items (barcode, name, category_id, unit, threshold, expiry_days) VALUES ('B001', '已有商品', 1, '盒', 5, 7)")

	// B001 is a duplicate; B002 is new
	body := `{
		"items": [
			{"barcode":"B001","name":"重复商品","category_id":1,"unit":"盒","threshold":5,"expiry_days":7},
			{"barcode":"B002","name":"新商品","category_id":1,"unit":"袋","threshold":2,"expiry_days":14}
		]
	}`
	resp, err := http.Post(ts.Server.URL+"/api/v1/items/batch-import", "application/json", bytes.NewBufferString(body))
	if err != nil {
		t.Fatalf("POST request failed: %v", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		t.Errorf("expected 200, got %d", resp.StatusCode)
	}

	var result model.BatchImportResult
	if err := json.NewDecoder(resp.Body).Decode(&result); err != nil {
		t.Fatalf("decode response: %v", err)
	}
	if result.Skipped == 0 {
		t.Errorf("expected skipped > 0 for duplicate barcode, got skipped=%d", result.Skipped)
	}
	if result.SkippedList == nil || len(result.SkippedList) == 0 {
		t.Errorf("expected skipped_list to contain duplicate barcode")
	}
}

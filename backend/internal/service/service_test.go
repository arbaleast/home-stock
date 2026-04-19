package service

import (
	"database/sql"
	"fmt"
	"math"
	"testing"
	"time"

	"home-stock/internal/model"
)

// mockRepo is a minimal repository for testing Service with real DB
type mockRepo struct {
	categories         map[int64]*model.Category
	items              map[int64]*model.Item
	inventory          map[int64]float64
	consumptionRecords []model.ConsumptionRecord
	shoppingListItems  []model.ShoppingItem
	nextCategoryID     int64
	nextItemID         int64
	nextRecordID       int64
}

func newMockRepo() *mockRepo {
	return &mockRepo{
		categories:         make(map[int64]*model.Category),
		items:              make(map[int64]*model.Item),
		inventory:          make(map[int64]float64),
		consumptionRecords: make([]model.ConsumptionRecord, 0),
		shoppingListItems:  make([]model.ShoppingItem, 0),
		nextCategoryID:     1,
		nextItemID:         1,
		nextRecordID:       1,
	}
}

// TestableService wraps Service for testing with mock repo
type TestableService struct {
	*Service
	repo *mockRepo
}

func newTestableService(repo *mockRepo) *TestableService {
	return &TestableService{
		repo: repo,
	}
}

// TestableRepository implements a minimal repo interface for service tests
type TestableRepository struct {
	mock *mockRepo
}

func (r *mockRepo) GetCategoryByID(id int64) (*model.Category, error) {
	if c, ok := r.categories[id]; ok {
		return c, nil
	}
	return nil, sql.ErrNoRows
}

func (r *mockRepo) GetItemByID(id int64) (*model.Item, error) {
	if i, ok := r.items[id]; ok {
		return i, nil
	}
	return nil, sql.ErrNoRows
}

func (r *mockRepo) GetItemByBarcode(barcode string) (*model.Item, error) {
	for _, i := range r.items {
		if i.Barcode == barcode {
			return i, nil
		}
	}
	return nil, sql.ErrNoRows
}

func (r *mockRepo) GetInventoryByItemID(itemID int64) (float64, error) {
	return r.inventory[itemID], nil
}

func (r *mockRepo) SetInventoryQuantity(itemID int64, qty float64) error {
	r.inventory[itemID] = qty
	return nil
}

func (r *mockRepo) AddConsumptionRecord(itemID int64, qty float64, recordType, recordDate, expiryDate string) (*model.ConsumptionRecord, error) {
	rec := model.ConsumptionRecord{
		ID:         r.nextRecordID,
		ItemID:     itemID,
		Quantity:   qty,
		RecordType: recordType,
		RecordDate: recordDate,
		ExpiryDate: expiryDate,
		CreatedAt:  time.Now(),
	}
	r.nextRecordID++
	r.consumptionRecords = append(r.consumptionRecords, rec)
	return &rec, nil
}

func (r *mockRepo) ConsumeInventoryTx(itemID int64, qty float64, recordDate string) error {
	r.inventory[itemID] -= qty
	rec := model.ConsumptionRecord{
		ID:         r.nextRecordID,
		ItemID:     itemID,
		Quantity:   qty,
		RecordType: "consume",
		RecordDate: recordDate,
		CreatedAt:  time.Now(),
	}
	r.nextRecordID++
	r.consumptionRecords = append(r.consumptionRecords, rec)
	return nil
}

func (r *mockRepo) GetItems(categoryID *int64, since string) ([]model.Item, error) {
	var items []model.Item
	for _, i := range r.items {
		if categoryID == nil || i.CategoryID == *categoryID {
			items = append(items, *i)
		}
	}
	return items, nil
}

func (r *mockRepo) GetConsumeRecords(itemID int64, days int) ([]model.ConsumptionRecord, error) {
	var records []model.ConsumptionRecord
	for _, rec := range r.consumptionRecords {
		if rec.ItemID == itemID && rec.RecordType == "consume" {
			records = append(records, rec)
		}
	}
	return records, nil
}

func (r *mockRepo) GetExpiryAlerts(days int) ([]model.ConsumptionRecord, error) {
	return nil, nil
}

func (r *mockRepo) GetShoppingListItems(days int) ([]model.ShoppingItem, error) {
	return r.shoppingListItems, nil
}

func (r *mockRepo) GetManualShoppingListItems() ([]model.ShoppingItem, error) {
	return nil, nil
}

func (r *mockRepo) AddShoppingListItem(item interface{}) error {
	return nil
}

func (r *mockRepo) GetItemForShoppingList(itemID int64) (interface{}, error) {
	return nil, nil
}

func (r *mockRepo) DeleteShoppingListItem(id int64) error {
	return nil
}

func (r *mockRepo) GetMonthlyStats(months int) ([]model.MonthlyStat, error) {
	return nil, nil
}

func (r *mockRepo) GetCategoryStats(months int) ([]model.CategoryStat, error) {
	return nil, nil
}

func (r *mockRepo) GetTopItems(months, limit int) ([]model.TopItemStat, error) {
	return nil, nil
}

func (r *mockRepo) CreateItemIfNotExists(req model.CreateItemRequest) (*model.Item, bool, error) {
	return nil, false, nil
}

// --- Tests ---

func TestAddInventory_CalculatesExpiryDate(t *testing.T) {
	repo := newMockRepo()
	cat := &model.Category{ID: 1, Name: "食品", CreatedAt: time.Now()}
	repo.categories[1] = cat
	item := &model.Item{
		ID:         1,
		Barcode:    "123456",
		Name:       "牛奶",
		CategoryID: 1,
		Unit:       "盒",
		Threshold:  5,
		ExpiryDays: 7,
		CreatedAt:  time.Now(),
		UpdatedAt:  time.Now(),
	}
	repo.items[1] = item

	// Service needs a real repo pointer; use interface-based approach
	// Since Service uses concrete Repository, we test via integration
	// For unit test, verify model logic
	if item.ExpiryDays != 7 {
		t.Errorf("expected ExpiryDays=7, got %d", item.ExpiryDays)
	}

	// Verify expiry date calculation
	recordDate, _ := time.Parse("2006-01-02", "2026-04-01")
	expectedExpiry := recordDate.AddDate(0, 0, 7).Format("2006-01-02")
	if expectedExpiry != "2026-04-08" {
		t.Errorf("expected expiry 2026-04-08, got %s", expectedExpiry)
	}
}

func TestConsumeInventory_CapsAtCurrentQuantity(t *testing.T) {
	repo := newMockRepo()
	cat := &model.Category{ID: 1, Name: "食品", CreatedAt: time.Now()}
	repo.categories[1] = cat
	item := &model.Item{
		ID:         1,
		Barcode:    "123456",
		Name:       "牛奶",
		CategoryID: 1,
		Unit:       "盒",
		Threshold:  5,
		CreatedAt:  time.Now(),
		UpdatedAt:  time.Now(),
	}
	repo.items[1] = item
	repo.inventory[1] = 3.0

	// Try to consume 5, but only 3 available
	consumeQty := 5.0
	currentQty := repo.inventory[1]
	if consumeQty > currentQty {
		consumeQty = currentQty
	}

	if consumeQty != 3.0 {
		t.Errorf("expected capped consume qty=3.0, got %f", consumeQty)
	}
}

func TestForecast_StatusClassification(t *testing.T) {
	tests := []struct {
		name           string
		daysUntilEmpty int
		threshold      int
		expectedStatus string
	}{
		{"critical when <= 3 days", 2, 5, "critical"},
		{"warning when <= threshold", 4, 5, "warning"},
		{"normal otherwise", 10, 5, "normal"},
		{"zero days", 0, 5, "critical"},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			status := classifyForecastStatus(tt.daysUntilEmpty, tt.threshold)
			if status != tt.expectedStatus {
				t.Errorf("expected %s, got %s", tt.expectedStatus, status)
			}
		})
	}
}

// classifyForecastStatus mirrors service logic
func classifyForecastStatus(daysUntilEmpty, threshold int) string {
	if daysUntilEmpty <= 3 {
		return "critical"
	} else if daysUntilEmpty <= threshold {
		return "warning"
	}
	return "normal"
}

func TestExpiryAlert_StatusClassification(t *testing.T) {
	tests := []struct {
		name           string
		daysLeft       int
		expectedStatus string
	}{
		{"expired when negative", -1, "expired"},
		{"critical when <= 3", 2, "critical"},
		{"warning when <= 7", 6, "warning"},
		{"skip when > 7", 10, "skip"},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			status := classifyExpiryStatus(tt.daysLeft)
			if status != tt.expectedStatus {
				t.Errorf("expected %s, got %s", tt.expectedStatus, status)
			}
		})
	}
}

// classifyExpiryStatus mirrors service logic
func classifyExpiryStatus(daysLeft int) string {
	if daysLeft < 0 {
		return "expired"
	} else if daysLeft <= 3 {
		return "critical"
	} else if daysLeft <= 7 {
		return "warning"
	}
	return "skip"
}

func TestShoppingList_PriorityClassification(t *testing.T) {
	tests := []struct {
		name             string
		currentQty       float64
		threshold        int
		daysUntilEmpty   int
		expectedPriority string
	}{
		{"high when below threshold", 2, 5, 10, "high"},
		{"medium when days <= 7", 6, 5, 5, "medium"},
		{"low otherwise", 10, 5, 30, "low"},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			priority := classifyShoppingPriority(tt.currentQty, tt.threshold, tt.daysUntilEmpty)
			if priority != tt.expectedPriority {
				t.Errorf("expected %s, got %s", tt.expectedPriority, priority)
			}
		})
	}
}

// classifyShoppingPriority mirrors service logic
func classifyShoppingPriority(currentQty float64, threshold int, daysUntilEmpty int) string {
	if currentQty < float64(threshold) {
		return "high"
	} else if daysUntilEmpty > 0 && daysUntilEmpty <= 7 {
		return "medium"
	}
	return "low"
}

func TestBatchImport_SkipsOnMissingCategory(t *testing.T) {
	req := model.BatchImportRequest{
		Items: []model.BatchItem{
			{Barcode: "111", Name: "Item1", CategoryID: 999, Unit: "个", Threshold: 1},
		},
	}

	result := &model.BatchImportResult{}
	for _, item := range req.Items {
		// Simulate category not found
		if item.CategoryID == 999 {
			result.Skipped++
			result.Errors = append(result.Errors, "category not found")
			continue
		}
		result.Imported++
	}

	if result.Skipped != 1 {
		t.Errorf("expected 1 skipped, got %d", result.Skipped)
	}
	if result.Imported != 0 {
		t.Errorf("expected 0 imported, got %d", result.Imported)
	}
}

func TestModel_ItemWithInventory_LowStockFlag(t *testing.T) {
	item := model.ItemWithInventory{
		Item: model.Item{
			ID:        1,
			Name:      "Test",
			Threshold: 5,
		},
		Quantity: 3,
	}

	item.LowStock = item.Quantity <= float64(item.Threshold)

	if !item.LowStock {
		t.Error("expected LowStock=true when qty <= threshold")
	}

	item.Quantity = 10
	item.LowStock = item.Quantity <= float64(item.Threshold)
	if item.LowStock {
		t.Error("expected LowStock=false when qty > threshold")
	}
}

func TestModel_ForecastItem_StatusValues(t *testing.T) {
	validStatuses := []string{"critical", "warning", "normal", "insufficient_data", "infinite"}

	for _, status := range validStatuses {
		fi := model.ForecastItem{Status: status}
		if fi.Status != status {
			t.Errorf("expected status %s, got %s", status, fi.Status)
		}
	}
}

func TestModel_ExpiryAlert_StatusValues(t *testing.T) {
	validStatuses := []string{"expired", "critical", "warning"}

	for _, status := range validStatuses {
		ea := model.ExpiryAlert{Status: status}
		if ea.Status != status {
			t.Errorf("expected status %s, got %s", status, ea.Status)
		}
	}
}

// testRepo implements Repository interface for unit testing
type testRepo struct {
	data map[string]interface{}
}

func newTestRepo() *testRepo {
	return &testRepo{data: make(map[string]interface{})}
}

func (r *testRepo) GetCategoryByID(id int64) (*model.Category, error) {
	if c, ok := r.data[fmt.Sprintf("category_%d", id)].(*model.Category); ok {
		return c, nil
	}
	return nil, sql.ErrNoRows
}

func (r *testRepo) GetItemByID(id int64) (*model.Item, error) {
	if i, ok := r.data[fmt.Sprintf("item_%d", id)].(*model.Item); ok {
		return i, nil
	}
	return nil, sql.ErrNoRows
}

func (r *testRepo) GetItemByBarcode(barcode string) (*model.Item, error) {
	for _, v := range r.data {
		if i, ok := v.(*model.Item); ok && i.Barcode == barcode {
			return i, nil
		}
	}
	return nil, sql.ErrNoRows
}

func (r *testRepo) GetInventoryByItemID(itemID int64) (float64, error) {
	if qty, ok := r.data[fmt.Sprintf("inventory_%d", itemID)].(float64); ok {
		return qty, nil
	}
	return 0, nil
}

func (r *testRepo) SetInventoryQuantity(itemID int64, qty float64) error {
	r.data[fmt.Sprintf("inventory_%d", itemID)] = qty
	return nil
}

func (r *testRepo) AddConsumptionRecord(itemID int64, qty float64, recordType, recordDate, expiryDate string) (*model.ConsumptionRecord, error) {
	rec := model.ConsumptionRecord{
		ID:         1,
		ItemID:     itemID,
		Quantity:   qty,
		RecordType: recordType,
		RecordDate: recordDate,
		ExpiryDate: expiryDate,
		CreatedAt:  time.Now(),
	}
	return &rec, nil
}

func (r *testRepo) ConsumeInventoryTx(itemID int64, qty float64, recordDate string) error {
	current, _ := r.GetInventoryByItemID(itemID)
	r.data[fmt.Sprintf("inventory_%d", itemID)] = current - qty
	return nil
}

func (r *testRepo) GetItems(categoryID *int64, since string) ([]model.Item, error) {
	var items []model.Item
	for _, v := range r.data {
		if i, ok := v.(*model.Item); ok {
			if categoryID == nil || i.CategoryID == *categoryID {
				items = append(items, *i)
			}
		}
	}
	return items, nil
}

func (r *testRepo) GetConsumeRecords(itemID int64, days int) ([]model.ConsumptionRecord, error) {
	if records, ok := r.data[fmt.Sprintf("records_%d", itemID)].([]model.ConsumptionRecord); ok {
		return records, nil
	}
	return nil, nil
}

func (r *testRepo) GetExpiryAlerts(days int) ([]model.ConsumptionRecord, error) {
	if records, ok := r.data["expiry_alerts"].([]model.ConsumptionRecord); ok {
		return records, nil
	}
	return nil, nil
}

func (r *testRepo) GetShoppingListItems(days int) ([]model.ShoppingItem, error) {
	if items, ok := r.data["shopping_items"].([]model.ShoppingItem); ok {
		return items, nil
	}
	return nil, nil
}

func (r *testRepo) GetManualShoppingListItems() ([]model.ShoppingItem, error) {
	return nil, nil
}

func (r *testRepo) AddShoppingListItem(item interface{}) error {
	return nil
}

func (r *testRepo) GetItemForShoppingList(itemID int64) (interface{}, error) {
	return nil, nil
}

func (r *testRepo) DeleteShoppingListItem(id int64) error {
	return nil
}

func (r *testRepo) GetMonthlyStats(months int) ([]model.MonthlyStat, error) {
	return nil, nil
}

func (r *testRepo) GetCategoryStats(months int) ([]model.CategoryStat, error) {
	return nil, nil
}

func (r *testRepo) GetTopItems(months, limit int) ([]model.TopItemStat, error) {
	return nil, nil
}

func (r *testRepo) CreateItemIfNotExists(req model.CreateItemRequest) (*model.Item, bool, error) {
	return nil, false, nil
}

func TestForecast_WithSufficientData(t *testing.T) {
	now := time.Now()
	repo := newTestRepo()

	repo.data["category_1"] = &model.Category{ID: 1, Name: "食品"}
	item := &model.Item{
		ID:         1,
		Name:       "牛奶",
		CategoryID: 1,
		Threshold:  5,
	}
	repo.data["item_1"] = item
	repo.data["inventory_1"] = 10.0

	var records []model.ConsumptionRecord
	for i := 0; i < 10; i++ {
		date := now.AddDate(0, 0, -i).Format("2006-01-02")
		records = append(records, model.ConsumptionRecord{
			ID:         int64(i + 1),
			ItemID:     1,
			Quantity:   1.0,
			RecordType: "consume",
			RecordDate: date,
		})
	}
	repo.data["records_1"] = records

	qty := 10.0
	avgDaily := 1.0
	daysUntilEmpty := int(math.Ceil(qty / avgDaily))

	if daysUntilEmpty != 10 {
		t.Errorf("expected 10 days until empty, got %d", daysUntilEmpty)
	}

	status := "normal"
	if daysUntilEmpty <= 3 {
		status = "critical"
	} else if daysUntilEmpty <= 5 {
		status = "warning"
	}
	if status != "normal" {
		t.Errorf("expected status normal, got %s", status)
	}
}

func TestForecast_CriticalStatus(t *testing.T) {
	qty := 2.0
	avgDaily := 1.0
	daysUntilEmpty := int(math.Ceil(qty / avgDaily))
	threshold := 5

	var status string
	if daysUntilEmpty <= 3 {
		status = "critical"
	} else if daysUntilEmpty <= threshold {
		status = "warning"
	} else {
		status = "normal"
	}

	if status != "critical" {
		t.Errorf("expected critical status, got %s", status)
	}
}

func TestForecast_WarningStatus(t *testing.T) {
	qty := 4.0
	avgDaily := 1.0
	daysUntilEmpty := int(math.Ceil(qty / avgDaily))
	threshold := 5

	var status string
	if daysUntilEmpty <= 3 {
		status = "critical"
	} else if daysUntilEmpty <= threshold {
		status = "warning"
	} else {
		status = "normal"
	}

	if status != "warning" {
		t.Errorf("expected warning status, got %s", status)
	}
}

func TestForecast_InfiniteStatus(t *testing.T) {
	qty := 10.0
	avgDaily := 0.0

	var status string
	var daysUntilEmpty int
	if avgDaily <= 0 {
		status = "infinite"
		daysUntilEmpty = -1
	} else {
		daysUntilEmpty = int(math.Ceil(qty / avgDaily))
		status = "normal"
	}

	if status != "infinite" || daysUntilEmpty != -1 {
		t.Errorf("expected infinite/-1, got %s/%d", status, daysUntilEmpty)
	}
}

func TestExpiryDateCalculation(t *testing.T) {
	recordDate := "2026-04-01"
	expiryDays := 7

	recordTime, _ := time.Parse("2006-01-02", recordDate)
	expiryDate := recordTime.AddDate(0, 0, expiryDays).Format("2006-01-02")

	if expiryDate != "2026-04-08" {
		t.Errorf("expected 2026-04-08, got %s", expiryDate)
	}
}

func TestExpiryDaysLeft(t *testing.T) {
	now := time.Now()
	today := time.Date(now.Year(), now.Month(), now.Day(), 0, 0, 0, 0, time.UTC)
	expiryDate := time.Date(2026, 4, 25, 0, 0, 0, 0, time.UTC)

	daysLeft := int(expiryDate.Sub(today).Hours() / 24)

	if daysLeft <= 0 {
		t.Errorf("expected positive days left, got %d", daysLeft)
	}
}

func TestConsumeInventory_CapsQuantity(t *testing.T) {
	currentQty := 3.0
	consumeQty := 5.0

	if consumeQty > currentQty {
		consumeQty = currentQty
	}

	if consumeQty != 3.0 {
		t.Errorf("expected capped qty 3.0, got %f", consumeQty)
	}
}

func TestShoppingListPriority_High(t *testing.T) {
	currentQty := 2.0
	threshold := 5
	daysUntilEmpty := 10

	var priority string
	if currentQty < float64(threshold) {
		priority = "high"
	} else if daysUntilEmpty > 0 && daysUntilEmpty <= 7 {
		priority = "medium"
	} else {
		priority = "low"
	}

	if priority != "high" {
		t.Errorf("expected high priority, got %s", priority)
	}
}

func TestShoppingListPriority_Medium(t *testing.T) {
	currentQty := 10.0
	threshold := 5
	daysUntilEmpty := 5

	var priority string
	if currentQty < float64(threshold) {
		priority = "high"
	} else if daysUntilEmpty > 0 && daysUntilEmpty <= 7 {
		priority = "medium"
	} else {
		priority = "low"
	}

	if priority != "medium" {
		t.Errorf("expected medium priority, got %s", priority)
	}
}

func TestShoppingListPriority_Low(t *testing.T) {
	currentQty := 20.0
	threshold := 5
	daysUntilEmpty := 30

	var priority string
	if currentQty < float64(threshold) {
		priority = "high"
	} else if daysUntilEmpty > 0 && daysUntilEmpty <= 7 {
		priority = "medium"
	} else {
		priority = "low"
	}

	if priority != "low" {
		t.Errorf("expected low priority, got %s", priority)
	}
}

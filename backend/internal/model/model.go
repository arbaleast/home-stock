package model

import "time"

type User struct {
	ID        int64     `json:"id"`
	Username  string    `json:"username"`
	Password  string    `json:"-"` // never expose
	CreatedAt time.Time `json:"created_at"`
}

type Category struct {
	ID        int64     `json:"id"`
	Name      string    `json:"name"`
	CreatedAt time.Time `json:"created_at"`
	Version   int64     `json:"version"` // unix-ms timestamp of last modification
}

type Item struct {
	ID         int64     `json:"id"`
	Barcode    string    `json:"barcode"`
	Name       string    `json:"name"`
	Brand      string    `json:"brand,omitempty"`
	CategoryID int64     `json:"category_id"`
	Unit       string    `json:"unit"`
	Threshold  int       `json:"threshold"`
	ExpiryDays int       `json:"expiry_days"`
	CreatedAt  time.Time `json:"created_at"`
	UpdatedAt  time.Time `json:"updated_at"`
	Version    int64     `json:"version"` // unix-ms timestamp of last modification
}

type ItemWithInventory struct {
	Item
	CategoryName     string  `json:"category_name"`
	Quantity         float64 `json:"quantity"`
	LowStock         bool    `json:"low_stock"`
	Version          int64   `json:"version"`
	InventoryVersion int64   `json:"inventory_version"`
}

type Inventory struct {
	ID        int64     `json:"id"`
	ItemID    int64     `json:"item_id"`
	Quantity  float64   `json:"quantity"`
	UpdatedAt time.Time `json:"updated_at"`
	Version   int64     `json:"version"` // unix-ms timestamp of last modification
}

type ConsumptionRecord struct {
	ID         int64     `json:"id"`
	ItemID     int64     `json:"item_id"`
	ItemName   string    `json:"item_name"`
	Quantity   float64   `json:"quantity"`
	RecordType string    `json:"record_type"` // "purchase" or "consume"
	RecordDate string    `json:"record_date"`
	ExpiryDate string    `json:"expiry_date,omitempty"`
	CreatedAt  time.Time `json:"created_at"`
}

// Request/Response types

type AddInventoryRequest struct {
	Barcode    string `json:"barcode" binding:"required"`
	Quantity   int    `json:"quantity" binding:"required,gt=0"`
	RecordDate string `json:"record_date" binding:"required"`
	ExpiryDate string `json:"expiry_date"` // optional override; if omitted, calculated from item.expiry_days
}

// AddInventoryByItemRequest is like AddInventoryRequest but uses itemId instead of barcode.
// Used by mobile clients for local-first sync when itemId is known but barcode is not.
type AddInventoryByItemRequest struct {
	ItemID     int64  `json:"item_id" binding:"required"`
	Quantity   int    `json:"quantity" binding:"required,gt=0"`
	RecordDate string `json:"record_date" binding:"required"`
	ExpiryDate string `json:"expiry_date"`
}

type ConsumeRequest struct {
	ItemID     int64  `json:"item_id" binding:"required"`
	Quantity   int    `json:"quantity" binding:"required,gt=0"`
	RecordDate string `json:"record_date" binding:"required"`
}

type CreateCategoryRequest struct {
	Name string `json:"name" binding:"required"`
}

type UpdateCategoryRequest struct {
	Name string `json:"name" binding:"required"`
}

type CreateItemRequest struct {
	Barcode    string `json:"barcode" binding:"required"`
	Name       string `json:"name" binding:"required"`
	Brand      string `json:"brand"`
	CategoryID int64  `json:"category_id" binding:"required"`
	Unit       string `json:"unit" binding:"required"`
	Threshold  int    `json:"threshold" binding:"required,gt=0"`
	ExpiryDays int    `json:"expiry_days"`
}

type UpdateItemRequest struct {
	Name       string `json:"name"`
	Brand      string `json:"brand"`
	CategoryID int64  `json:"category_id"`
	Unit       string `json:"unit"`
	Threshold  int    `json:"threshold"`
	ExpiryDays int    `json:"expiry_days"`
}

type ForecastItem struct {
	ItemID             int64   `json:"item_id"`
	Name               string  `json:"name"`
	Category           string  `json:"category"`
	CurrentQty         float64 `json:"current_qty"`
	AvgDailyConsume    float64 `json:"avg_daily_consume"`
	DaysUntilEmpty     int     `json:"days_until_empty"`
	EstimatedEmptyDate string  `json:"estimated_empty_date"`
	Status             string  `json:"status"` // "critical", "warning", "normal", "insufficient_data", "infinite"
}

type ForecastResponse struct {
	Forecasts []ForecastItem `json:"forecasts"`
}

type ExpiryAlert struct {
	ItemID     int64   `json:"item_id"`
	Name       string  `json:"name"`
	Barcode    string  `json:"barcode"`
	Category   string  `json:"category"`
	ExpiryDate string  `json:"expiry_date"`
	DaysLeft   int     `json:"days_left"`
	Quantity   float64 `json:"quantity"`
	RecordID   int64   `json:"record_id,omitempty"`
	Status     string  `json:"status"` // "expired", "critical" (<=3 days), "warning" (<=7 days)
}

type ExpiryAlertsResponse struct {
	Alerts []ExpiryAlert `json:"alerts"`
}

// BatchImport

type BatchImportRequest struct {
	Items []BatchItem `json:"items" binding:"required,dive"`
}

type BatchItem struct {
	Barcode    string `json:"barcode" binding:"required"`
	Name       string `json:"name" binding:"required"`
	Brand      string `json:"brand"`
	CategoryID int64  `json:"category_id" binding:"required"`
	Unit       string `json:"unit" binding:"required"`
	Threshold  int    `json:"threshold" binding:"required,gt=0"`
	ExpiryDays int    `json:"expiry_days"`
}

type BatchImportResult struct {
	Imported    int      `json:"imported"`
	Skipped     int      `json:"skipped"`
	Errors      []string `json:"errors,omitempty"`
	SkippedList []string `json:"skipped_list,omitempty"`
}

// Stats types

type MonthlyStatsResponse struct {
	Series []MonthlyStat `json:"series"`
}

type MonthlyStat struct {
	Month    string  `json:"month"` // YYYY-MM
	Consumed float64 `json:"consumed"`
	Added    float64 `json:"added"`
}

type CategoryStatsResponse struct {
	Breakdown []CategoryStat `json:"breakdown"`
}

type CategoryStat struct {
	CategoryID   int64   `json:"category_id"`
	CategoryName string  `json:"category_name"`
	Consumed     float64 `json:"consumed"`
}

type TopItemsStatsResponse struct {
	Top []TopItemStat `json:"top"`
}

type TopItemStat struct {
	ItemID        int64   `json:"item_id"`
	Name          string  `json:"name"`
	Brand         string  `json:"brand"`
	CategoryName  string  `json:"category_name"`
	Unit          string  `json:"unit"`
	TotalConsumed float64 `json:"total_consumed"`
}

// ShoppingList

type ShoppingListResponse struct {
	ShoppingList []ShoppingItem `json:"shopping_list"`
}

type ShoppingItem struct {
	ItemID          int64   `json:"item_id"`
	Name            string  `json:"name"`
	Brand           string  `json:"brand"`
	CategoryName    string  `json:"category_name"`
	Unit            string  `json:"unit"`
	CurrentQty      float64 `json:"current_qty"`
	Threshold       int     `json:"threshold"`
	AvgDailyConsume float64 `json:"avg_daily_consume"`
	RecommendedQty  float64 `json:"recommended_qty"` // threshold + avg*days - current
	DaysUntilEmpty  int     `json:"days_until_empty"`
	Priority        string  `json:"priority"`  // high/medium/low
	IsManual        bool    `json:"is_manual"` // true if added manually
	Notes           string  `json:"notes"`
}

type AddShoppingListItemRequest struct {
	ItemID         int64   `json:"item_id"` // 0 if manual entry
	Name           string  `json:"name"`
	Unit           string  `json:"unit"`
	CategoryName   string  `json:"category_name"`
	CurrentQty     float64 `json:"current_qty"`
	RecommendedQty float64 `json:"recommended_qty"`
	Notes          string  `json:"notes"`
}

// --- Delta sync models ---

// DeltaSyncResponse returns only records modified since `since` (unix ms).
type DeltaSyncResponse struct {
	ServerTime int64            `json:"server_time"` // new cursor to persist
	Categories []CategoryDelta  `json:"categories"`
	Items      []ItemDelta      `json:"items"`
	Inventory  []InventoryDelta `json:"inventory"`
	Conflicts  []ConflictRecord `json:"conflicts,omitempty"`
}

type CategoryDelta struct {
	ID        int64  `json:"id"`
	Name      string `json:"name"`
	CreatedAt string `json:"created_at"`
	Version   int64  `json:"version"` // unix-ms
}

type ItemDelta struct {
	ID         int64  `json:"id"`
	Barcode    string `json:"barcode"`
	Name       string `json:"name"`
	Brand      string `json:"brand,omitempty"`
	CategoryID int64  `json:"category_id"`
	Unit       string `json:"unit"`
	Threshold  int    `json:"threshold"`
	ExpiryDays int    `json:"expiry_days"`
	CreatedAt  string `json:"created_at"`
	UpdatedAt  string `json:"updated_at"`
	Version    int64  `json:"version"` // unix-ms
}

type InventoryDelta struct {
	ID        int64   `json:"id"`
	ItemID    int64   `json:"item_id"`
	Quantity  float64 `json:"quantity"`
	UpdatedAt string  `json:"updated_at"`
	Version   int64   `json:"version"` // unix-ms
}

type ConflictRecord struct {
	EntityType    string `json:"entity_type"` // "category" | "item" | "inventory"
	EntityID      int64  `json:"entity_id"`
	LocalVersion  int64  `json:"local_version"`
	RemoteVersion int64  `json:"remote_version"`
	Resolution    string `json:"resolution"` // "remote_wins" | "local_wins" | "conflict"
}

type ConflictResolveRequest struct {
	EntityType string `json:"entity_type" binding:"required"`
	EntityID   int64  `json:"entity_id" binding:"required"`
	Resolution string `json:"resolution" binding:"required"` // "accept_local" | "accept_remote"
}

type RegisterRequest struct {
	Username string `json:"username" binding:"required,min=3,max=50"`
	Password string `json:"password" binding:"required,min=6"`
}

type LoginRequest struct {
	Username string `json:"username" binding:"required"`
	Password string `json:"password" binding:"required"`
}

type AuthResponse struct {
	Token     string `json:"token"`
	ExpiresAt int64  `json:"expires_at"`
}

type RefreshResponse struct {
	Token     string `json:"token"`
	ExpiresAt int64  `json:"expires_at"`
}

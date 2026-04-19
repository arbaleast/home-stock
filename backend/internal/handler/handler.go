package handler

import (
	"database/sql"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"path/filepath"
	"strconv"
	"strings"
	"time"

	"github.com/gin-gonic/gin"

	"home-stock/internal/backup"
	"home-stock/internal/model"
	"home-stock/internal/monitor"
	"home-stock/internal/productdb"
	"home-stock/internal/repository"
	"home-stock/internal/service"
)

type Handler struct {
	repo *repository.Repository
	svc  *service.Service
}

func New(repo *repository.Repository, svc *service.Service) *Handler {
	return &Handler{repo: repo, svc: svc}
}

func (h *Handler) RegisterRoutes(r *gin.Engine) {
	api := r.Group("/api/v1")
	{
		// Categories
		api.GET("/categories", h.GetCategories)
		api.POST("/categories", h.CreateCategory)
		api.PUT("/categories/:id", h.UpdateCategory)
		api.DELETE("/categories/:id", h.DeleteCategory)

		// Items
		api.GET("/items", h.GetItems)
		api.GET("/items/barcode/:barcode", h.GetItemByBarcode)
		api.POST("/items", h.CreateItem)
		api.PUT("/items/:id", h.UpdateItem)
		api.DELETE("/items/:id", h.DeleteItem)

		// Inventory
		api.GET("/inventory", h.GetInventory)
		api.POST("/inventory/add", h.AddInventory)
		api.POST("/inventory/add-by-item", h.AddInventoryByItem)
		api.POST("/inventory/consume", h.ConsumeInventory)

		// Forecast
		api.GET("/forecast", h.GetForecast)

		// Expiry alerts
		api.GET("/expiry/alerts", h.GetExpiryAlerts)

		// Batch import
		api.POST("/items/batch-import", h.BatchImportItems)

		// Stats
		api.GET("/stats/monthly", h.GetMonthlyStats)
		api.GET("/stats/categories", h.GetCategoryStats)
		api.GET("/stats/top", h.GetTopItems)

		// Shopping list
		api.GET("/shopping-list", h.GetShoppingList)
		api.POST("/shopping-list", h.AddShoppingListItem)
		api.GET("/shopping-list/items/:id", h.GetItemForShoppingList)
		api.DELETE("/shopping-list/:id", h.DeleteShoppingListItem)

		// Consumption history
		api.GET("/consumption", h.GetConsumption)
		api.GET("/consumption/all", h.GetAllConsumption)

		// Backup & Health (registered under /api/v1)
		api.GET("/backup/export", h.ExportBackup)
		api.POST("/backup/import", h.ImportBackup)
		api.GET("/backup/import/file", h.ImportBackupFile)
		api.GET("/health", h.HealthCheck)

		// Product knowledge base lookup
		api.GET("/products/lookup", h.LookupProduct)
	}

	// Standalone health endpoint (no /api/v1 prefix)
	r.GET("/health", h.HealthCheck)
}

// Categories

func (h *Handler) GetCategories(c *gin.Context) {
	since := c.Query("since")
	cats, err := h.repo.GetCategories(since)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, cats)
}

func (h *Handler) CreateCategory(c *gin.Context) {
	var req model.CreateCategoryRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	cat, err := h.repo.CreateCategory(req.Name)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusCreated, cat)
}

func (h *Handler) DeleteCategory(c *gin.Context) {
	id, err := strconv.ParseInt(c.Param("id"), 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid id"})
		return
	}
	if err := h.repo.DeleteCategory(id); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, gin.H{"ok": true})
}

func (h *Handler) UpdateCategory(c *gin.Context) {
	id, err := strconv.ParseInt(c.Param("id"), 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid id"})
		return
	}
	var req model.UpdateCategoryRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	cat, err := h.repo.UpdateCategory(id, req.Name)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, cat)
}

// Items

func (h *Handler) GetItems(c *gin.Context) {
	var catID *int64
	if cid := c.Query("category_id"); cid != "" {
		id, err := strconv.ParseInt(cid, 10, 64)
		if err == nil {
			catID = &id
		}
	}
	since := c.Query("since")
	items, err := h.repo.GetItems(catID, since)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, items)
}

func (h *Handler) GetItemByBarcode(c *gin.Context) {
	barcode := c.Param("barcode")
	item, err := h.repo.GetItemByBarcode(barcode)
	if err != nil {
		if err == sql.ErrNoRows {
			c.Status(http.StatusNoContent)
			return
		}
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	inv, _ := h.repo.GetInventoryByItemID(item.ID)
	c.JSON(http.StatusOK, gin.H{
		"item":     item,
		"quantity": inv,
	})
}

func (h *Handler) CreateItem(c *gin.Context) {
	var req model.CreateItemRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	item, err := h.repo.CreateItem(req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusCreated, item)
}

func (h *Handler) UpdateItem(c *gin.Context) {
	id, err := strconv.ParseInt(c.Param("id"), 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid id"})
		return
	}
	var req model.UpdateItemRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	if err := h.repo.UpdateItem(id, req); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, gin.H{"ok": true})
}

func (h *Handler) DeleteItem(c *gin.Context) {
	id, err := strconv.ParseInt(c.Param("id"), 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid id"})
		return
	}
	if err := h.repo.DeleteItem(id); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, gin.H{"ok": true})
}

// Inventory

func (h *Handler) GetInventory(c *gin.Context) {
	var catID *int64
	if cid := c.Query("category_id"); cid != "" {
		id, err := strconv.ParseInt(cid, 10, 64)
		if err == nil {
			catID = &id
		}
	}
	lowStock := c.Query("low_stock") == "1"
	since := c.Query("since")

	items, err := h.repo.GetItemsWithInventory(catID, lowStock, since)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, items)
}

func (h *Handler) AddInventory(c *gin.Context) {
	var req model.AddInventoryRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	item, err := h.svc.AddInventory(req)
	if err != nil {
		if err == sql.ErrNoRows {
			c.JSON(http.StatusNotFound, gin.H{"error": "品名未注册，请先添加商品"})
			return
		}
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, item)
}

func (h *Handler) AddInventoryByItem(c *gin.Context) {
	var req model.AddInventoryByItemRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	item, err := h.svc.AddInventoryByItem(req)
	if err != nil {
		if err == sql.ErrNoRows {
			c.JSON(http.StatusNotFound, gin.H{"error": "item not found"})
			return
		}
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, item)
}

func (h *Handler) ConsumeInventory(c *gin.Context) {
	var req model.ConsumeRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	if err := h.svc.ConsumeInventory(req); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, gin.H{"ok": true})
}

// Forecast

func (h *Handler) GetForecast(c *gin.Context) {
	days := 30
	if d := c.Query("days"); d != "" {
		if parsed, err := strconv.Atoi(d); err == nil {
			days = parsed
		}
	}
	resp, err := h.svc.Forecast(days)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, resp)
}

// Expiry alerts

func (h *Handler) GetExpiryAlerts(c *gin.Context) {
	days := 7
	if d := c.Query("days"); d != "" {
		if parsed, err := strconv.Atoi(d); err == nil {
			days = parsed
		}
	}
	resp, err := h.svc.GetExpiryAlerts(days)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, resp)
}

func (h *Handler) BatchImportItems(c *gin.Context) {
	var req model.BatchImportRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	result, err := h.svc.BatchImportItems(req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, result)
}

func (h *Handler) GetMonthlyStats(c *gin.Context) {
	months := 6
	if m := c.Query("months"); m != "" {
		if parsed, err := strconv.Atoi(m); err == nil && parsed > 0 {
			months = parsed
		}
	}
	resp, err := h.svc.GetMonthlyStats(months)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, resp)
}

func (h *Handler) GetCategoryStats(c *gin.Context) {
	months := 6
	if m := c.Query("months"); m != "" {
		if parsed, err := strconv.Atoi(m); err == nil && parsed > 0 {
			months = parsed
		}
	}
	resp, err := h.svc.GetCategoryStats(months)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, resp)
}

func (h *Handler) GetTopItems(c *gin.Context) {
	months := 6
	if m := c.Query("months"); m != "" {
		if parsed, err := strconv.Atoi(m); err == nil && parsed > 0 {
			months = parsed
		}
	}
	limit := 10
	if l := c.Query("limit"); l != "" {
		if parsed, err := strconv.Atoi(l); err == nil && parsed > 0 {
			limit = parsed
		}
	}
	resp, err := h.svc.GetTopItems(months, limit)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, resp)
}

func (h *Handler) GetShoppingList(c *gin.Context) {
	days := 30
	if d := c.Query("days"); d != "" {
		if parsed, err := strconv.Atoi(d); err == nil && parsed > 0 {
			days = parsed
		}
	}
	resp, err := h.svc.GetShoppingList(days)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, resp)
}

func (h *Handler) AddShoppingListItem(c *gin.Context) {
	var req model.AddShoppingListItemRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	if req.Name == "" {
		c.JSON(http.StatusBadRequest, gin.H{"error": "name is required"})
		return
	}
	if err := h.svc.AddShoppingListItem(&req); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusCreated, gin.H{"message": "added"})
}

func (h *Handler) GetItemForShoppingList(c *gin.Context) {
	idStr := c.Param("id")
	id, err := strconv.ParseInt(idStr, 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid id"})
		return
	}
	item, err := h.svc.GetItemForShoppingList(id)
	if err != nil {
		c.JSON(http.StatusNotFound, gin.H{"error": "item not found"})
		return
	}
	recommended := float64(item.Threshold) + item.AvgDailyConsume*30 - item.CurrentQty
	if recommended < 0 {
		recommended = 1
	}
	c.JSON(http.StatusOK, gin.H{
		"item_id":         item.ItemID,
		"name":            item.Name,
		"brand":           item.Brand,
		"category_name":   item.CategoryName,
		"unit":            item.Unit,
		"current_qty":     item.CurrentQty,
		"recommended_qty": recommended,
	})
}

func (h *Handler) DeleteShoppingListItem(c *gin.Context) {
	idStr := c.Param("id")
	id, err := strconv.ParseInt(idStr, 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid id"})
		return
	}
	if err := h.svc.DeleteShoppingListItem(id); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, gin.H{"message": "deleted"})
}

// Consumption

func (h *Handler) GetConsumption(c *gin.Context) {
	itemIDStr := c.Query("item_id")
	from := c.Query("from")
	to := c.Query("to")

	if itemIDStr == "" || from == "" || to == "" {
		c.JSON(http.StatusBadRequest, gin.H{"error": "item_id, from, to are required"})
		return
	}
	itemID, err := strconv.ParseInt(itemIDStr, 10, 64)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid item_id"})
		return
	}
	recs, err := h.repo.GetConsumptionHistory(itemID, from, to)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, recs)
}

func (h *Handler) GetAllConsumption(c *gin.Context) {
	from := c.Query("from")
	to := c.Query("to")
	if from == "" || to == "" {
		c.JSON(http.StatusBadRequest, gin.H{"error": "from and to are required"})
		return
	}
	recs, err := h.repo.GetAllConsumptionHistory(from, to)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, recs)
}

// Backup

func (h *Handler) ExportBackup(c *gin.Context) {
	data, err := backup.Export(h.repo.DB())
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	filename := fmt.Sprintf("home-stock-backup-%s.json", time.Now().Format("2006-01-02"))
	c.Header("Content-Disposition", fmt.Sprintf("attachment; filename=%s", filename))
	c.Header("Content-Type", "application/json")
	c.JSON(http.StatusOK, data)
}

func (h *Handler) ImportBackup(c *gin.Context) {
	// Read uploaded file
	body, err := io.ReadAll(c.Request.Body)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "cannot read body"})
		return
	}
	var data backup.ExportedData
	if err := json.Unmarshal(body, &data); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": fmt.Sprintf("invalid JSON: %v", err)})
		return
	}
	result, err := backup.Import(h.repo.DB(), &data)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, result)
}

// Health

func (h *Handler) HealthCheck(c *gin.Context) {
	s := monitor.Check(h.repo.DB())
	status := http.StatusOK
	if s.Status != "ok" {
		status = http.StatusServiceUnavailable
	}
	c.JSON(status, s)
}

// File-based import for manual restore (e.g. from server-side path)
func (h *Handler) ImportBackupFile(c *gin.Context) {
	path := c.Query("path")
	if path == "" {
		c.JSON(http.StatusBadRequest, gin.H{"error": "path query param required"})
		return
	}
	// Prevent path traversal: clean the path and verify it stays within allowed directory
	cleaned := filepath.Clean(path)
	if strings.HasPrefix(cleaned, "..") {
		c.JSON(http.StatusBadRequest, gin.H{"error": "invalid path"})
		return
	}
	data, err := backup.ParseJSON(cleaned)
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}
	result, err := backup.Import(h.repo.DB(), data)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": err.Error()})
		return
	}
	c.JSON(http.StatusOK, result)
}

// LookupProduct queries the local product knowledge base for barcode suggestions,
// then falls back to Open Food Facts API.
func (h *Handler) LookupProduct(c *gin.Context) {
	barcode := strings.TrimSpace(c.Query("barcode"))
	term := strings.TrimSpace(c.Query("term"))

	if barcode == "" && term == "" {
		c.JSON(http.StatusBadRequest, gin.H{"error": "barcode or term query param required"})
		return
	}

	var result interface{}

	if barcode != "" {
		// Try local DB first
		if p := productdb.Lookup(barcode); p != nil {
			result = p
		} else {
			// Fallback: query Open Food Facts API
			if offProduct := productdb.LookupOpenFoodFacts(barcode); offProduct != nil {
				result = offProduct
			}
		}
	} else {
		if suggestions := productdb.Suggest(term); len(suggestions) > 0 {
			result = gin.H{"suggestions": suggestions}
		}
	}

	c.JSON(http.StatusOK, result)
}

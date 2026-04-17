package service

import (
	"fmt"
	"math"
	"sort"
	"time"

	"home-stock/internal/model"
	"home-stock/internal/repository"
)

type Service struct {
	repo *repository.Repository
}

func New(repo *repository.Repository) *Service {
	return &Service{repo: repo}
}

// AddInventory handles barcode lookup + add flow
func (s *Service) AddInventory(req model.AddInventoryRequest) (*model.Item, error) {
	item, err := s.repo.GetItemByBarcode(req.Barcode)
	if err != nil {
		return nil, err // item not found
	}
	return s.addInventoryItem(item, req.Quantity, req.RecordDate, req.ExpiryDate)
}

// AddInventoryByItem handles add flow using itemId directly (no barcode lookup needed).
func (s *Service) AddInventoryByItem(req model.AddInventoryByItemRequest) (*model.Item, error) {
	item, err := s.repo.GetItemByID(req.ItemID)
	if err != nil {
		return nil, err
	}
	return s.addInventoryItem(item, req.Quantity, req.RecordDate, req.ExpiryDate)
}

// addInventoryItem shared logic for both barcode-based and itemId-based add.
func (s *Service) addInventoryItem(item *model.Item, quantity int, recordDate, expiryDate string) (*model.Item, error) {
	// Calculate expiry_date
	if expiryDate == "" && item.ExpiryDays > 0 {
		recordTime, _ := time.Parse("2006-01-02", recordDate)
		expiryDate = recordTime.AddDate(0, 0, item.ExpiryDays).Format("2006-01-02")
	}

	// Get current inventory
	qty, err := s.repo.GetInventoryByItemID(item.ID)
	if err != nil {
		qty = 0
	}

	// Update inventory: add quantity
	newQty := qty + float64(quantity)
	if err := s.repo.SetInventoryQuantity(item.ID, newQty); err != nil {
		return nil, err
	}

	// Record purchase with expiry_date
	_, err = s.repo.AddConsumptionRecord(item.ID, float64(quantity), "purchase", recordDate, expiryDate)
	if err != nil {
		return nil, err
	}

	return item, nil
}

// ConsumeInventory handles consumption/usage deduction using FIFO (expiry-first) logic.
func (s *Service) ConsumeInventory(req model.ConsumeRequest) error {
	item, err := s.repo.GetItemByID(req.ItemID)
	if err != nil {
		return err
	}

	qty, err := s.repo.GetInventoryByItemID(item.ID)
	if err != nil {
		return err
	}

	consumeQty := float64(req.Quantity)
	if consumeQty > qty {
		consumeQty = qty // cap at current inventory
	}

	if consumeQty <= 0 {
		return nil
	}

	return s.repo.ConsumeInventoryTx(item.ID, consumeQty, req.RecordDate)
}

// Forecast calculates estimated empty date per item using simple exponential smoothing
func (s *Service) Forecast(days int) (*model.ForecastResponse, error) {
	items, err := s.repo.GetItems(nil)
	if err != nil {
		return nil, err
	}

	var forecasts []model.ForecastItem
	alpha := 0.3

	for _, item := range items {
		records, err := s.repo.GetConsumeRecords(item.ID, 30)
		if err != nil {
			continue
		}

		qty, err := s.repo.GetInventoryByItemID(item.ID)
		if err != nil {
			qty = 0
		}

		catName := ""
		cat, _ := s.repo.GetCategoryByID(item.CategoryID)
		if cat != nil {
			catName = cat.Name
		}

		fi := model.ForecastItem{
			ItemID:     item.ID,
			Name:       item.Name,
			Category:   catName,
			CurrentQty: qty,
		}

		if len(records) < 3 {
			fi.Status = "insufficient_data"
			fi.DaysUntilEmpty = -1
			fi.AvgDailyConsume = 0
			forecasts = append(forecasts, fi)
			continue
		}

		// Calculate daily average consume from consume records
		var totalConsume float64
		for _, r := range records {
			totalConsume += r.Quantity
		}

		// Date span: from oldest to newest record
		oldest, _ := time.Parse("2006-01-02", records[len(records)-1].RecordDate)
		newest, _ := time.Parse("2006-01-02", records[0].RecordDate)
		daySpan := newest.Sub(oldest).Hours() / 24
		if daySpan <= 0 {
			daySpan = 1
		}

		avgDaily := totalConsume / daySpan
		if avgDaily <= 0 {
			fi.Status = "infinite"
			fi.DaysUntilEmpty = -1
			fi.AvgDailyConsume = 0
			forecasts = append(forecasts, fi)
			continue
		}

		// Exponential smoothing: process from newest to oldest
		// so recent consumption rates get higher weights
		E := avgDaily
		for i := 0; i < len(records); i++ {
			r := records[i]
			recordDate, _ := time.Parse("2006-01-02", r.RecordDate)
			var daysBetween float64
			if i < len(records)-1 {
				nextDate, _ := time.Parse("2006-01-02", records[i+1].RecordDate)
				daysBetween = recordDate.Sub(nextDate).Hours() / 24
			} else {
				daysBetween = recordDate.Sub(time.Now()).Hours() / 24
				if daysBetween >= 0 {
					daysBetween = 1
				} else {
					daysBetween = -daysBetween
				}
			}
			if daysBetween <= 0 {
				daysBetween = 1
			}
			rateForPeriod := r.Quantity / daysBetween
			E = alpha*rateForPeriod + (1-alpha)*E
		}

		daysUntilEmpty := int(math.Ceil(qty / E))
		emptyDate := time.Now().AddDate(0, 0, daysUntilEmpty).Format("2006-01-02")

		fi.AvgDailyConsume = math.Round(E*100) / 100
		fi.DaysUntilEmpty = daysUntilEmpty
		fi.EstimatedEmptyDate = emptyDate

		if daysUntilEmpty <= 3 {
			fi.Status = "critical"
		} else if daysUntilEmpty <= item.Threshold {
			fi.Status = "warning"
		} else {
			fi.Status = "normal"
		}

		forecasts = append(forecasts, fi)
	}

	// Sort by days_until_empty ascending
	sort.Slice(forecasts, func(i, j int) bool {
		// Put special statuses at end
		if forecasts[i].Status == "insufficient_data" || forecasts[i].Status == "infinite" {
			return false
		}
		if forecasts[j].Status == "insufficient_data" || forecasts[j].Status == "infinite" {
			return true
		}
		return forecasts[i].DaysUntilEmpty < forecasts[j].DaysUntilEmpty
	})

	// Limit to requested days
	if days > 0 && len(forecasts) > days {
		forecasts = forecasts[:days]
	}

	return &model.ForecastResponse{Forecasts: forecasts}, nil
}

// GetExpiryAlerts returns items expiring within the next 'days' days.
func (s *Service) GetExpiryAlerts(days int) (*model.ExpiryAlertsResponse, error) {
	records, err := s.repo.GetExpiryAlerts(days)
	if err != nil {
		return nil, err
	}

	var alerts []model.ExpiryAlert
	now := time.Now()
	today := time.Date(now.Year(), now.Month(), now.Day(), 0, 0, 0, 0, time.UTC)

	for _, rec := range records {
		if rec.Quantity <= 0 {
			continue
		}
		expiry, err := time.Parse("2006-01-02", rec.ExpiryDate)
		if err != nil {
			continue
		}
		daysLeft := int(expiry.Sub(today).Hours() / 24)

		var status string
		if daysLeft < 0 {
			status = "expired"
		} else if daysLeft <= 3 {
			status = "critical"
		} else if daysLeft <= 7 {
			status = "warning"
		} else {
			continue // only include if within 7 days
		}

		catName := ""
		item, _ := s.repo.GetItemByID(rec.ItemID)
		if item != nil {
			cat, _ := s.repo.GetCategoryByID(item.CategoryID)
			if cat != nil {
				catName = cat.Name
			}
		}
		barcode := ""
		if item != nil {
			barcode = item.Barcode
		}

		alerts = append(alerts, model.ExpiryAlert{
			ItemID:     rec.ItemID,
			Name:       rec.ItemName,
			Barcode:    barcode,
			Category:   catName,
			ExpiryDate: rec.ExpiryDate,
			DaysLeft:   daysLeft,
			Quantity:   rec.Quantity,
			RecordID:   rec.ID,
			Status:     status,
		})
	}

	return &model.ExpiryAlertsResponse{Alerts: alerts}, nil
}

// BatchImportItems imports multiple items, skipping duplicates.
func (s *Service) BatchImportItems(req model.BatchImportRequest) (*model.BatchImportResult, error) {
	result := &model.BatchImportResult{}
	for _, item := range req.Items {
		if item.ExpiryDays == 0 {
			item.ExpiryDays = 0
		}
		// Verify category exists
		cat, err := s.repo.GetCategoryByID(item.CategoryID)
		if err != nil || cat == nil {
			result.Skipped++
			result.Errors = append(result.Errors, fmt.Sprintf("barcode=%s: category_id %d not found", item.Barcode, item.CategoryID))
			continue
		}
		createReq := model.CreateItemRequest{
			Barcode:    item.Barcode,
			Name:       item.Name,
			Brand:      item.Brand,
			CategoryID: item.CategoryID,
			Unit:       item.Unit,
			Threshold:  item.Threshold,
			ExpiryDays: item.ExpiryDays,
		}
		_, created, err := s.repo.CreateItemIfNotExists(createReq)
		if err != nil {
			result.Skipped++
			result.Errors = append(result.Errors, fmt.Sprintf("barcode=%s: %v", item.Barcode, err))
			continue
		}
		if !created {
			result.Skipped++
			result.SkippedList = append(result.SkippedList, item.Barcode)
			continue
		}
		result.Imported++
	}
	return result, nil
}

// GetMonthlyStats returns monthly consumption series.
func (s *Service) GetMonthlyStats(months int) (*model.MonthlyStatsResponse, error) {
	stats, err := s.repo.GetMonthlyStats(months)
	if err != nil {
		return nil, err
	}
	return &model.MonthlyStatsResponse{Series: stats}, nil
}

// GetCategoryStats returns consumption breakdown by category.
func (s *Service) GetCategoryStats(months int) (*model.CategoryStatsResponse, error) {
	stats, err := s.repo.GetCategoryStats(months)
	if err != nil {
		return nil, err
	}
	return &model.CategoryStatsResponse{Breakdown: stats}, nil
}

// GetTopItems returns top consumed items.
func (s *Service) GetTopItems(months, limit int) (*model.TopItemsStatsResponse, error) {
	stats, err := s.repo.GetTopItems(months, limit)
	if err != nil {
		return nil, err
	}
	return &model.TopItemsStatsResponse{Top: stats}, nil
}

// GetShoppingList returns items that need to be purchased based on forecast.
func (s *Service) GetShoppingList(days int) (*model.ShoppingListResponse, error) {
	items, err := s.repo.GetShoppingListItems(days)
	if err != nil {
		return nil, err
	}
	var list []model.ShoppingItem
	for _, item := range items {
		// Skip items with no consumption data and zero current qty (never used)
		if item.AvgDailyConsume == 0 && item.CurrentQty == 0 {
			continue
		}
		// Calculate recommended qty: threshold + avg*days - current
		recommended := float64(item.Threshold) + item.AvgDailyConsume*float64(days) - item.CurrentQty
		if recommended <= 0 {
			continue // no purchase needed
		}
		daysUntilEmpty := -1
		if item.AvgDailyConsume > 0 {
			daysUntilEmpty = int(item.CurrentQty / item.AvgDailyConsume)
		}
		// Priority: high if days_until_empty < 3 or current < threshold
		priority := "low"
		if item.CurrentQty < float64(item.Threshold) {
			priority = "high"
		} else if daysUntilEmpty > 0 && daysUntilEmpty <= 7 {
			priority = "medium"
		}
		list = append(list, model.ShoppingItem{
			ItemID:          item.ItemID,
			Name:            item.Name,
			Brand:           item.Brand,
			CategoryName:    item.CategoryName,
			Unit:            item.Unit,
			CurrentQty:      item.CurrentQty,
			Threshold:       item.Threshold,
			AvgDailyConsume: item.AvgDailyConsume,
			RecommendedQty:  recommended,
			DaysUntilEmpty:  daysUntilEmpty,
			Priority:        priority,
			IsManual:        false,
		})
	}
	// Append manual shopping list items
	manualItems, err := s.repo.GetManualShoppingListItems()
	if err == nil && manualItems != nil {
		for _, m := range manualItems {
			list = append(list, model.ShoppingItem{
				ItemID:          m.ItemID,
				Name:            m.Name,
				Brand:           "",
				CategoryName:    m.CategoryName,
				Unit:            m.Unit,
				CurrentQty:      m.CurrentQty,
				Threshold:       0,
				AvgDailyConsume: 0,
				RecommendedQty:  m.RecommendedQty,
				DaysUntilEmpty:  -1,
				Priority:        "medium",
				IsManual:        true,
				Notes:           m.Notes,
			})
		}
	}
	return &model.ShoppingListResponse{ShoppingList: list}, nil
}

// AddShoppingListItem adds a manual item to the shopping list.
func (s *Service) AddShoppingListItem(req *model.AddShoppingListItemRequest) error {
	item := &repository.ManualShoppingItem{
		ItemID:          req.ItemID,
		Name:            req.Name,
		Unit:            req.Unit,
		CategoryName:    req.CategoryName,
		CurrentQty:      req.CurrentQty,
		RecommendedQty: req.RecommendedQty,
		Notes:           req.Notes,
	}
	return s.repo.AddShoppingListItem(item)
}

// GetItemForShoppingList returns item details for the add-to-list dialog.
func (s *Service) GetItemForShoppingList(itemID int64) (*repository.ItemForShoppingList, error) {
	return s.repo.GetItemForShoppingList(itemID)
}

// DeleteShoppingListItem removes a manual shopping list entry.
func (s *Service) DeleteShoppingListItem(id int64) error {
	return s.repo.DeleteShoppingListItem(id)
}



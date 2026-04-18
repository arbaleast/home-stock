package productdb

import (
	_ "embed"
	"encoding/json"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"strings"
	"sync"
	"time"
)

//go:embed product_db.json
var embeddedDB []byte

type Product struct {
	Barcode     string   `json:"barcode"`
	Name        string   `json:"name"`
	Brand       string   `json:"brand"`
	Category    string   `json:"category"`
	Unit        string   `json:"unit"`
	ExpiryDays  int      `json:"expiry_days"`
	CommonNames []string `json:"common_names"`
}

type ProductDB struct {
	Products map[string]Product
	mu       sync.RWMutex
}

type ProductDBWrapper struct {
	Products []Product `json:"products"`
}

var DB *ProductDB

func Load() error {
	DB = &ProductDB{Products: make(map[string]Product)}

	// Try embedded first
	if len(embeddedDB) > 0 {
		var wrapper ProductDBWrapper
		if err := json.Unmarshal(embeddedDB, &wrapper); err == nil {
			for _, p := range wrapper.Products {
				DB.Products[p.Barcode] = p
			}
			return nil
		}
	}

	// Try external file
	exeDir, err := os.Executable()
	if err == nil {
		extPath := filepath.Join(filepath.Dir(exeDir), "..", "data", "product_db.json")
		if data, err := os.ReadFile(extPath); err == nil {
			var wrapper ProductDBWrapper
			if err := json.Unmarshal(data, &wrapper); err == nil {
				for _, p := range wrapper.Products {
					DB.Products[p.Barcode] = p
				}
				return nil
			}
		}
	}

	return nil
}

// Lookup finds a product by barcode. Returns nil if not found.
func Lookup(barcode string) *Product {
	DB.mu.RLock()
	defer DB.mu.RUnlock()
	if p, ok := DB.Products[barcode]; ok {
		return &p
	}
	return nil
}

// Open Food Facts API integration

var httpClient = &http.Client{Timeout: 10 * time.Second}

// offCategoryMap maps Open Food Facts categories to our Chinese category names.
var offCategoryMap = map[string]string{
	"beverages":           "饮料",
	"drinks":              "饮料",
	"juice":               "饮料",
	"sodas":               "饮料",
	"waters":              "饮料",
	"teas":                "饮料",
	"coffees":             "饮料",
	"milk":                "乳制品",
	"dairy":               "乳制品",
	"cheeses":             "乳制品",
	"yogurts":             "乳制品",
	"butter":              "乳制品",
	"fruits":              "水果",
	"vegetables":          "蔬菜",
	"fresh vegetables":    "蔬菜",
	"fresh fruits":        "水果",
	"frozen foods":        "冷冻食品",
	"frozen vegetables":   "冷冻食品",
	"snacks":              "零食",
	"chips":               "零食",
	"biscuits":            "零食",
	"chocolates":          "零食",
	"candies":             "零食",
	"nuts":                "零食",
	"confectioneries":     "零食",
	"bakery":              "烘焙",
	"bread":               "主食",
	"breads":              "主食",
	"pastries":            "烘焙",
	"cakes":               "烘焙",
	"meat":                "肉类",
	"poultry":             "肉类",
	"fish":                "海鲜",
	"seafood":             "海鲜",
	"shrimp":              "海鲜",
	"eggs":                "蛋类",
	"rice":                "主食",
	"pasta":               "主食",
	"noodles":             "主食",
	"cereals":             "主食",
	"oils":                "调味品",
	"oil":                 "调味品",
	"vinegar":             "调味品",
	"sauce":               "调味品",
	"sauces":              "调味品",
	"condiments":          "调味品",
	"spices":              "调味品",
	"seasoning":           "调味品",
	"flour":               "调味品",
	"sugar":               "调味品",
	"sweets":              "零食",
	"coffee":              "饮料",
	"tea":                 "饮料",
	"water":               "饮料",
	"wine":                "酒类",
	"beer":                "酒类",
	"alcoholic":           "酒类",
	"coffee drinks":       "饮料",
	"energy drinks":       "饮料",
	"energy drink":        "饮料",
	"plant milks":         "饮料",
	"plant milk":          "饮料",
	"soy milks":           "饮料",
	"baby foods":          "母婴",
	"baby food":           "母婴",
	"infant formula":      "母婴",
	"complementary foods": "母婴",
	"cosmetics":           "日化",
	"soap":                "日化",
	"shampoo":             "日化",
	"toothpaste":          "日化",
	"skincare":            "日化",
	"supplements":         "保健品",
	"vitamins":            "保健品",
	"health":              "保健品",
}

var categoryRegex = regexp.MustCompile(`(?i)([a-z][a-z\s]+)`)

// LookupOpenFoodFacts queries the Open Food Facts API for a barcode.
// Returns nil if product not found or on error.
func LookupOpenFoodFacts(barcode string) *Product {
	url := "https://world.openfoodfacts.org/api/v2/product/" + barcode + ".json"

	req, err := http.NewRequest("GET", url, nil)
	if err != nil {
		return nil
	}
	req.Header.Set("User-Agent", "HomeStock/1.0 (Android App)")

	resp, err := httpClient.Do(req)
	if err != nil {
		return nil
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		return nil
	}

	body, err := io.ReadAll(resp.Body)
	if err != nil {
		return nil
	}

	var offResp OFFResponse
	if err := json.Unmarshal(body, &offResp); err != nil {
		return nil
	}

	if offResp.Status != 1 || offResp.Product.ProductName == "" {
		return nil
	}

	p := offResp.Product

	// Map category to Chinese
	category := guessCategory(p.Categories, p.CategoriesTags)

	// Extract unit from quantity field
	unit := extractUnit(p.Quantity)

	// Estimate expiry_days based on category defaults
	expiryDays := guessExpiryDays(category)

	// Build common names from product name variants
	var commonNames []string
	if p.ProductName != "" {
		commonNames = append(commonNames, p.ProductName)
	}
	if p.GenericName != "" && p.GenericName != p.ProductName {
		commonNames = append(commonNames, p.GenericName)
	}

	return &Product{
		Barcode:     barcode,
		Name:        p.ProductName,
		Brand:       p.Brands,
		Category:    category,
		Unit:        unit,
		ExpiryDays:  expiryDays,
		CommonNames: commonNames,
	}
}

type OFFResponse struct {
	Status int64 `json:"status"`
	// status 0 = not found, 1 = found
	Product OFFProduct `json:"product"`
}

type OFFProduct struct {
	ProductName    string   `json:"product_name"`
	Brands         string   `json:"brands"`
	Categories     string   `json:"categories"`
	CategoriesTags []string `json:"categories_tags"`
	Quantity       string   `json:"quantity"`
	GenericName    string   `json:"generic_name"`
}

func guessCategory(categories string, categoriesTags []string) string {
	// Try to match against known categories
	// Split comma-separated categories string into individual tags
	cats := strings.Split(categories, ",")
	allCats := make([]string, 0, len(cats)+len(categoriesTags))
	allCats = append(allCats, categoriesTags...)
	for _, c := range cats {
		allCats = append(allCats, strings.TrimSpace(c))
	}
	for _, cat := range allCats {
		catLower := strings.ToLower(cat)
		// Try direct match (e.g. "en:beverages")
		if short := strings.TrimPrefix(catLower, "en:"); short != catLower {
			if mapped, ok := offCategoryMap[short]; ok {
				return mapped
			}
		}
		// Try partial match
		for key, val := range offCategoryMap {
			if strings.Contains(catLower, key) {
				return val
			}
		}
	}
	return "食品"
}

func extractUnit(quantity string) string {
	if quantity == "" {
		return "瓶"
	}
	// Try to extract unit from patterns like "1L", "500ml", "200g"
	unitPatterns := []string{"L", "l", "ml", "mL", "g", "kg", "kg", "oz", "个", "瓶", "袋", "盒", "罐", "杯", "支", "包", "箱"}
	quantity = strings.ToLower(quantity)
	for _, u := range unitPatterns {
		if strings.Contains(quantity, u) {
			return u
		}
	}
	return "瓶"
}

func guessExpiryDays(category string) int {
	switch category {
	case "饮料":
		return 180
	case "乳制品":
		return 14
	case "水果":
		return 7
	case "蔬菜":
		return 5
	case "肉类":
		return 5
	case "海鲜":
		return 3
	case "蛋类":
		return 14
	case "零食":
		return 180
	case "烘焙":
		return 5
	case "主食":
		return 365
	case "调味品":
		return 365
	case "冷冻食品":
		return 180
	case "酒类":
		return 730
	case "母婴":
		return 180
	default:
		return 90
	}
}
// LookupBarcode tries an external Chinese barcode API first, then falls back to Open Food Facts.
// Returns nil if product not found in any source.
func LookupBarcode(barcode string) *Product {
	// Try 91shops.cn (open Chinese product barcode API)
	if p := lookup91shops(barcode); p != nil {
		return p
	}
	// Fallback: Open Food Facts
	return LookupOpenFoodFacts(barcode)
}

// lookup91shops queries the free 91shops.cn barcode API for Chinese product data.
// Returns nil if not found or on error.
func lookup91shops(barcode string) *Product {
	url := "https://api.91shops.cn/barcode/" + barcode

	req, err := http.NewRequest("GET", url, nil)
	if err != nil {
		return nil
	}
	req.Header.Set("User-Agent", "HomeStock/1.0")

	resp, err := httpClient.Do(req)
	if err != nil {
		return nil
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		return nil
	}

	body, err := io.ReadAll(resp.Body)
	if err != nil {
		return nil
	}

	var r Shops91Response
	if err := json.Unmarshal(body, &r); err != nil {
		return nil
	}

	if r.Barcode == "" || r.Name == "" {
		return nil
	}

	// Map category to our Chinese category names
	category := r.Category
	if category == "" {
		category = guessCategoryFromKeyword(r.Name)
	}

	unit := r.Unit
	if unit == "" {
		unit = guessUnitByCategory(category)
	}

	expiryDays := guessExpiryDays(category)

	return &Product{
		Barcode:     barcode,
		Name:        r.Name,
		Brand:       r.Brand,
		Category:    category,
		Unit:        unit,
		ExpiryDays:  expiryDays,
		CommonNames: nil,
	}
}

type Shops91Response struct {
	Barcode  string `json:"barcode"`
	Name     string `json:"name"`
	Brand    string `json:"brand"`
	Category string `json:"category"`
	Unit     string `json:"unit"`
}

// guessCategoryFromKeyword infers category from product name keywords when API doesn't provide one.
func guessCategoryFromKeyword(name string) string {
	n := strings.ToLower(name)
	switch {
	case strings.Contains(n, "牛奶") || strings.Contains(n, "酸奶") || strings.Contains(n, "奶酪") || strings.Contains(n, "黄油") || strings.Contains(n, "乳"):
		return "乳制品"
	case strings.Contains(n, "可乐") || strings.Contains(n, "雪碧") || strings.Contains(n, "芬达") || strings.Contains(n, "饮料") || strings.Contains(n, "水") || strings.Contains(n, "茶") || strings.Contains(n, "咖啡") || strings.Contains(n, "果汁"):
		return "饮料"
	case strings.Contains(n, "薯片") || strings.Contains(n, "饼干") || strings.Contains(n, "巧克力") || strings.Contains(n, "糖果") || strings.Contains(n, "零食") || strings.Contains(n, "坚果"):
		return "零食"
	case strings.Contains(n, "方便面") || strings.Contains(n, "面条") || strings.Contains(n, "粉丝") || strings.Contains(n, "米") || strings.Contains(n, "面粉"):
		return "主食"
	case strings.Contains(n, "酱油") || strings.Contains(n, "醋") || strings.Contains(n, "盐") || strings.Contains(n, "糖") || strings.Contains(n, "油") || strings.Contains(n, "酱"):
		return "调味品"
	case strings.Contains(n, "洗衣") || strings.Contains(n, "洗洁") || strings.Contains(n, "洗发") || strings.Contains(n, "沐浴") || strings.Contains(n, "纸巾") || strings.Contains(n, "日化"):
		return "日化"
	case strings.Contains(n, "酒") || strings.Contains(n, "啤酒") || strings.Contains(n, "白酒") || strings.Contains(n, "红酒"):
		return "酒类"
	default:
		return "食品"
	}
}

// guessUnitByCategory returns a default unit based on category.
func guessUnitByCategory(category string) string {
	switch category {
	case "饮料":
		return "瓶"
	case "乳制品":
		return "盒"
	case "零食", "主食", "调味品", "冷冻食品":
		return "袋"
	case "酒类":
		return "瓶"
	case "日化":
		return "瓶"
	default:
		return "个"
	}
}

func Suggest(term string) []*Product {
	term = strings.ToLower(strings.TrimSpace(term))
	if term == "" {
		return nil
	}
	DB.mu.RLock()
	defer DB.mu.RUnlock()
	var results []*Product
	for _, p := range DB.Products {
		if strings.Contains(strings.ToLower(p.Name), term) ||
			strings.Contains(strings.ToLower(p.Brand), term) ||
			strings.Contains(strings.ToLower(p.Barcode), term) {
			results = append(results, &p)
		}
		// Also check common names
		for _, cn := range p.CommonNames {
			if strings.Contains(strings.ToLower(cn), term) {
				results = append(results, &p)
				break
			}
		}
	}
	return results
}

# HomeStock

家庭库存管理应用 — Android + Go Backend

## 功能

- **库存管理** — 物品分类、数量追踪、保质期监控
- **条形码** — 扫描添加、ML Kit OCR 识别
- **预测提醒** — 库存消耗预测、过期提醒
- **购物清单** — 自动生成、扫码快速添加
- **数据统计** — 月度消费、分类占比、Top 物品
- **同步备份** — 本地 SQLite、云端同步

## 技术栈

| 层 | 技术 |
|---|---|
| Android | Kotlin, Jetpack Compose, Hilt, Room, Retrofit |
| Backend | Go, Gin, SQLite |
| OCR | Google ML Kit |
| 同步 | WorkManager |

## 项目结构

```
home-stock/
├── android/                  # Android App
│   └── app/src/main/java/com/homestock/
│       ├── data/              # Repository, API, Database
│       ├── di/                # Hilt DI Modules
│       ├── ui/screens/        # Compose UI Screens
│       ├── notification/      # Expiry Check Worker
│       └── widget/            # Home Screen Widget
├── backend/                  # Go REST API
│   └── internal/
│       ├── handler/           # HTTP Handlers (Gin)
│       ├── repository/        # Data Access
│       ├── service/           # Business Logic
│       ├── model/              # Data Models
│       ├── productdb/         # Product Database
│       └── backup/            # Backup Logic
└── docs/                     # Design Docs
```

## 构建

### Backend

```bash
cd backend
go build -o home-stock ./cmd/main.go
./home-stock                  # 默认 :8084
DB_PATH=/path/to/db.sqlite ./home-stock  # 自定义端口/数据库
```

**API Base**: `http://localhost:8084/api/v1`

| 端点 | 方法 | 说明 |
|---|---|---|
| `/health` | GET | 健康检查 |
| `/categories` | GET/POST | 分类 |
| `/items` | GET/POST | 物品 |
| `/items/:id/barcode` | GET | 条码查询 |
| `/inventory` | GET/POST | 库存 |
| `/inventory/consume` | POST | 消耗库存 |
| `/forecast` | GET | 消耗预测 |
| `/expiry-alerts` | GET | 过期提醒 |
| `/stats/monthly` | GET | 月度统计 |
| `/stats/category` | GET | 分类统计 |
| `/stats/top` | GET | Top 物品 |
| `/shopping` | GET | 购物清单 |
| `/backup/export` | GET | 导出备份 |
| `/backup/import` | POST | 导入备份 |

### Android

```bash
cd android
./gradlew assembleDebug      # Debug APK
./gradlew assembleRelease   # Release APK
```

**要求**: JDK 17+, Android SDK 34

**环境变量**:
- `SERVER_URL` — Backend 地址（默认 `http://10.0.2.2:8084`，模拟器用）

### Backend 端口说明

- 真机调试: 内网穿透 SakuraFrp 或 ngrok
- 模拟器: `10.0.2.2:8084` 指向宿主机 localhost

## 开发

### 测试

```bash
# Backend
cd backend
go test ./...

# Android
cd android
./gradlew test
```

### 代码规范

- Backend: `go fmt` / `go vet`
- Android: ktlint (项目配置)

## 许可证

MIT

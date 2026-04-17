# HomeStock — 家庭消耗品自动入库系统

## 1. Overview

**项目目标**：通过扫码快速登记新购家庭消耗品，自动追踪库存余额，结合历史消耗数据预测下次补货时间。

**核心场景**
- A) 库存追踪：记录品名/品牌/分类/数量/单位/阈值，低于阈值提醒
- C) 消耗预测：按品类历史消耗曲线，预测各品类的预计用完日期
- D) 扫码入库：扫描商品条形码，自动匹配库中已有商品，填数量入库

**技术路线**
- 后端：Go + Gin + SQLite，部署于 fnOS（NAS）
- App：Android (Kotlin) + Jetpack Compose + 扫码相机
- 访问：纯局域网，手机与 NAS 同网段直连

---

## 2. Architecture

```
[Android App]  ←HTTP REST→  [Go Backend]  →  [SQLite on fnOS NFS/SMB]
   扫码/Compose           Gin Framework       数据持久化
```

- **后端部署路径**：`/mnt/volume1/home-stock/`
- **数据库路径**：`/mnt/volume1/home-stock/data/home-stock.db`
- **后端端口**：8080
- **App 访问**：`http://<nas-ip>:8080/api/v1/`

**Network Assumption**: 手机与 NAS 同在局域网 192.168.x.x 网段，无外网访问需求。

---

## 3. Data Model

### 3.1 Categories（品类）

| Field     | Type    | Description        |
|-----------|---------|--------------------|
| id        | INTEGER | PK, auto increment |
| name      | TEXT    | 品类名，如"食用油"  |
| created_at| DATETIME| 创建时间            |

### 3.2 Items（商品条目）

| Field       | Type    | Description                     |
|-------------|---------|---------------------------------|
| id          | INTEGER | PK, auto increment              |
| barcode     | TEXT    | 条形码，唯一索引                 |
| name        | TEXT    | 商品名称                         |
| brand       | TEXT    | 品牌，可空                       |
| category_id | INTEGER | FK → categories.id              |
| unit        | TEXT    | 单位（瓶/袋/升/kg）              |
| threshold   | INTEGER | 库存预警阈值（按unit计）         |
| created_at  | DATETIME| 创建时间                         |
| updated_at  | DATETIME| 更新时间                         |

**Barcode 唯一约束**：同一 barcode 只对应一条 Items 记录，扫码时直接命中。

### 3.3 Inventory（实时库存）

| Field     | Type    | Description            |
|-----------|---------|------------------------|
| id        | INTEGER | PK, auto increment     |
| item_id   | INTEGER | FK → items.id，唯一索引 |
| quantity  | REAL    | 当前库存数量            |
| updated_at| DATETIME| 更新时间               |

### 3.4 Consumption Records（消耗记录）

| Field      | Type    | Description              |
|------------|---------|--------------------------|
| id         | INTEGER | PK, auto increment       |
| item_id    | INTEGER | FK → items.id            |
| quantity   | REAL    | 本次消耗/入库数量（正数） |
| record_type| TEXT    | 'purchase' 或 'consume'  |
| record_date| DATE    | 记录日期                  |
| created_at | DATETIME| 创建时间                  |

---

## 4. API Design

Base URL: `/api/v1`

### 4.1 扫码查商品
```
GET /items/barcode/:barcode
```
- 命中 → 返回 item + current inventory
- 未命中 → HTTP 204 No Content

### 4.2 入库（扫码后）
```
POST /inventory/add
Body: { "barcode": "6901234567890", "quantity": 2, "record_date": "2026-04-14" }
```
- barcode 命中 item，自动累加 inventory
- barcode 未命中 → HTTP 404，返回 "品名未注册，请先添加商品"

### 4.3 出库（消耗登记）
```
POST /inventory/consume
Body: { "item_id": 1, "quantity": 1, "record_date": "2026-04-14" }
```
- 扣减 inventory

### 4.4 库存列表
```
GET /inventory?category_id=1&low_stock=1
```
- `low_stock=1` 只返回低于 threshold 的品项

### 4.5 品类管理
```
GET    /categories
POST   /categories      Body: { "name": "洗发水" }
DELETE /categories/:id
```

### 4.6 商品管理
```
GET    /items?category_id=1
POST   /items           Body: { "barcode": "...", "name": "...", "category_id": 1, "unit": "瓶", "threshold": 2 }
PUT    /items/:id
DELETE /items/:id
```

### 4.7 消耗预测
```
GET /forecast?days=30
```
返回各品类的预计用完日期列表：

```json
{
  "forecasts": [
    {
      "item_id": 1,
      "name": "农夫山泉",
      "category": "饮用水",
      "current_qty": 3,
      "avg_daily_consume": 0.5,
      "days_until_empty": 6,
      "estimated_empty_date": "2026-04-20",
      "status": "warning"
    }
  ]
}
```

**状态判断**：
- `days_until_empty <= 3` → `"critical"` (红色)
- `days_until_empty <= threshold` → `"warning"` (橙色)
- 否则 → `"normal"` (绿色)

### 4.8 消耗历史
```
GET /consumption?item_id=1&from=2026-01-01&to=2026-04-14
```

---

## 5. Consumption Prediction Algorithm

消耗预测采用**简单指数平滑**（Simple Exponential Smoothing），按 item 独立建模：

1. 收集该 item 最近 N 笔消耗记录（purchase type）
2. 计算每日平均消耗量 = 总消耗 / 天数跨度
3. 用指数平滑修正：E_t = α * actual + (1-α) * E_{t-1}，α=0.3
4. 预计用完天数 = 当前库存 / E_t

**边界条件**：
- 历史记录不足 3 条：返回 `"insufficient_data"`，不预测
- E_t = 0（除零）：返回 `"infinite"`（表示长期未消耗）

---

## 6. App UI Design

### 6.1 页面结构

```
Tab1: 库存（首页）
  - 搜索框（品名/条码）
  - 分类筛选 tabs
  - 库存列表（品名/剩余/阈值指示器）
  - 低库存红色高亮

Tab2: 扫码入库
  - 全屏相机取景框
  - 扫码成功 → 弹出数量输入框
  - 确认入库 → Toast 成功

Tab3: 预测
  - 按用完日期排序的品目列表
  - 颜色指示器（红/橙/绿）
  - 每行显示：品名/剩余/预计用完日期

Tab4: 添加商品
  - 扫码（自动填条码）
  - 手动输入品名/品牌/分类/单位/阈值

Tab5: 设置
  - 服务器地址配置（默认 192.168.x.x:8080）
  - 阈值设置
```

### 6.2 扫码交互流程

```
打开扫码页 → 相机预览
  ↓ 识别到条码
弹出 BottomSheet：
  - 条码已匹配：显示品名 + 数量输入 + 一键入库
  - 条码未匹配：显示"新品入库"表单（品名/分类/单位/阈值）
```

---

## 7. Project Structure

### Backend (`/vol1/1000/projects/home-stock/backend/`)
```
backend/
├── main.go
├── go.mod
├── internal/
│   ├── handler/     # HTTP handlers
│   ├── model/       # data models
│   ├── repository/  # DB operations
│   └── service/     # business logic + forecast
├── data/            # SQLite DB file
└── Dockerfile       # 可选：容器化部署
```

### Android (`/vol1/1000/projects/home-stock/android/`)
```
android/
├── app/
│   └── src/main/
│       ├── java/com/homestock/
│       │   ├── ui/           # Compose screens
│       │   ├── data/         # API client + models
│       │   ├── domain/       # use cases
│       │   └── di/           # Hilt modules
│       └── res/
└── build.gradle.kts
```

---

## 8. Deployment

### Backend on fnOS

1. 编译 Go 二进制：
   ```bash
   cd /vol1/1000/projects/home-stock/backend
   GOOS=linux GOARCH=amd64 go build -o home-stock .
   ```
2. 将二进制 + `data/` 目录拷贝到 fnOS 共享目录 `/mnt/volume1/home-stock/`
3. 在 fnOS 上创建启动脚本或 systemd service
4. 确认 NAS 局域网 IP，App 配置服务器地址为 `http://<nas-ip>:8080`

### Android Build

- 本地 Android Studio / Gradle 编译
- 调试时手机与电脑同网络，指向 `http://<电脑IP>:8080` 或 fnOS IP

---

## 9. Out of Scope

- 用户认证/权限管理（家庭内网场景不需要）
- 外网访问（VPN/内网穿透）
- 多设备实时同步（单 NAS + 多 App 各自读写，短暂不一致可接受）
- 电商 API 自动下单
- 条码数据库（EAN/UPC lookup API）

---

## 10. Risks

| Risk | Mitigation |
|------|------------|
| SQLite 并发写入多端 App | SQLite WAL 模式允许读并发；App 端做简单重试 |
| 预测算法过于简单 | MVP 用指数平滑，后续可升级 SARIMA |
| 商品条码不在库 | 扫码未命中时引导用户手动添加 |
| fnOS 路径挂载问题 | 确认 NFS/SMB 挂载点，SQLite 用绝对路径 |

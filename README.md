# HomeStock

> 家庭库存管理 — 知道家里有什么、还剩多少、什么时候该买

[![Android CI](https://github.com/arbaleast/home-stock/actions/workflows/android-ci.yml/badge.svg)](https://github.com/arbaleast/home-stock/actions)
[![Backend CI](https://github.com/arbaleast/home-stock/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/arbaleast/home-stock/actions)

Modern full-stack 家庭资产管理应用。Android + Go Backend，手动机 + 自动化并行。

![Android](https://img.shields.io/badge/Android-Kotlin-32de84?logo=android)
![Go](https://img.shields.io/badge/Go-1.21-00ADD8?logo=go)
![License](https://img.shields.io/badge/License-MIT-green)

---

## 痛点

- 冰箱里那瓶牛奶到底过期了没有？
- 洗衣液还够用吗？
- 下班路上想起来卫生纸快没了，但不确定家里还有没有
- 囤的东西太多，用的时候找不到

HomeStock 解决这些问题。

---

## 功能

| 功能 | 说明 |
|---|---|
| 📦 库存追踪 | 扫码 / OCR 识别，自动记录数量变化 |
| 🔔 过期提醒 | 食品、药品快过期了提前通知 |
| 📊 消耗预测 | 基于历史消耗预测什么时候会耗尽 |
| 🛒 购物清单 | 自动生成 + 手动添加，确认采购不再漏 |
| 📈 统计面板 | 月度消费曲线、分类占比、常用物品排行 |
| ☁️ 增量同步 | 离线优先，数据自动同步到后端 |
| 🔙 一键备份 | 导出 / 导入，数据不丢失 |

---

## 截图

| 库存列表 | 扫码入库 | 消耗预测 | 统计面板 |
|:---:|:---:|:---:|:---:|
| ![库存列表](docs/screenshots/01-inventory.png) | ![扫码入库](docs/screenshots/02-scan.png) | ![消耗预测](docs/screenshots/03-forecast.png) | ![统计面板](docs/screenshots/04-stats.png) |

---

## 技术栈

```
Android App (Kotlin)
├── Jetpack Compose  — 现代声明式 UI
├── Hilt             — 依赖注入
├── Room             — 本地数据库
├── Retrofit + OkHttp — 网络层
├── WorkManager      — 后台同步
└── ML Kit           — 条码 / OCR 识别

Go Backend
├── Gin               — HTTP 框架
├── SQLite           — 数据持久化
└── 零外部依赖         — 单二进制部署
```

---

## 项目结构

```
home-stock/
├── android/                      # Android App (Kotlin)
│   └── app/src/main/java/com/homestock/
│       ├── data/                 # Repository / API / Room DAO
│       ├── di/                   # Hilt Modules
│       ├── ui/screens/            # 12 个 Compose Screen
│       ├── notification/          # ExpiryCheckWorker
│       └── widget/               # 桌面小部件
│
├── backend/                      # Go REST API
│   └── internal/
│       ├── handler/              # 20+ HTTP 接口
│       ├── repository/           # 数据访问层
│       ├── service/               # 业务逻辑 (预测/提醒/统计)
│       └── model/                # 数据模型
│
├── docs/                         # 设计文档
└── .github/
    ├── workflows/                # CI/CD
    └── ISSUE_TEMPLATE/           # Issue / PR 模板
```

---

## 快速开始

### Backend

```bash
cd backend
go build -o home-stock ./cmd/main.go
./home-stock
# 监听 :8084
```

### Android

```bash
cd android
./gradlew assembleDebug
# 安装到设备/模拟器
```

### 开发环境要求

- JDK 17+
- Android SDK 34
- Go 1.21+

---

## API 概览

```
Base URL: http://localhost:8084/api/v1

库存管理
  GET    /inventory              # 库存列表（含物品信息）
  POST   /inventory/add          # 入库（支持条码）
  POST   /inventory/consume      # 出库/消耗

数据查询
  GET    /forecast?days=7       # 消耗预测
  GET    /expiry-alerts          # 过期提醒

统计
  GET    /stats/monthly          # 月度消耗曲线
  GET    /stats/category         # 分类占比
  GET    /stats/top              # 常用物品 Top N

其他
  GET    /health                 # 健康检查
  GET    /backup/export          # 导出备份
  POST   /backup/import          # 导入备份
```

完整 API 文档见 [docs/](docs/)

---

## 参与贡献

1. Fork → Feature Branch → PR
2. 提交前运行测试：`go test ./...` / `./gradlew test`
3. Issue 使用模板：[Bug Report](.github/ISSUE_TEMPLATE/bug_report.md) / [Feature](.github/ISSUE_TEMPLATE/feature_request.md)

---

## 许可证

[MIT](LICENSE)

# Project: HomeStock

> 家庭库存管理 — 知道家里有什么、还剩多少、什么时候该买

## Stack

### Android App (Kotlin 1.9.20)
- **UI**: Jetpack Compose + Material3
- **DI**: Hilt 2.48.1（KSP）
- **Local DB**: Room 2.6.1（KSP）
- **Network**: Retrofit 2.9.0 + OkHttp 4.12.0
- **Background**: WorkManager 2.9.0
- **ML**: ML Kit（条码 + OCR）
- **Navigation**: Navigation Compose 2.7.5
- **minSdk**: 26 | **targetSdk**: 34

### Go Backend
- **Go**: 1.26.2
- **HTTP**: Gin 1.12.0
- **DB**: go-sqlite3 1.14.42

## Build & Test Commands

```bash
# Android
cd android && ./gradlew assembleDebug      # 构建 debug APK
cd android && ./gradlew testDebugUnitTest # 运行单元测试
cd android && ./gradlew ktlintCheck       # 代码风格检查
cd android && ./gradlew clean assembleDebug --no-daemon  # 干净构建（~14s KSP）

# Backend
cd backend && go build -o home-stock ./cmd/main.go  # 构建
cd backend && go test ./... -v -count=1             # 测试
cd backend && go vet ./...                          # 代码检查
cd backend && gofmt -l .                             # 格式化检查
```

## Project Structure

```
home-stock/
├── android/
│   ├── app/                    # 主应用模块
│   │   └── src/main/java/com/homestock/
│   │       ├── HomeStockApp.kt
│   │       ├── MainActivity.kt
│   │       ├── di/             # AppModule, NetworkModule, DatabaseModule
│   │       ├── ui/navigation/  # Navigation.kt（组合所有 feature NavGraph）
│   │       └── widget/          # WidgetUpdater（Android Widget）
│   ├── core/
│   │   ├── data/               # Room DAOs, Repository 接口, SyncManager, DataSource
│   │   └── ui/                 # 共享 UI 组件（LoadingIndicator, EmptyState 等）
│   └── feature/                # 独立功能模块（9个）
│       ├── inventory/          # 库存列表
│       ├── scan/               # 扫码入库
│       ├── additem/            # 手动添加
│       ├── forecast/           # 消耗预测
│       ├── history/            # 变动历史
│       ├── category/           # 分类管理
│       ├── shopping/           # 购物清单
│       ├── stats/              # 统计面板
│       └── settings/           # 设置
└── backend/
    ├── cmd/main.go             # 入口
    └── internal/              # 业务逻辑
        ├── service/            # 业务服务
        ├── repository/         # 数据访问
        ├── handler/            # HTTP handlers
        ├── model/              # 数据模型
        ├── productdb/          # 产品库同步
        ├── backup/             # 备份功能
        ├── logging/            # 日志
        └── monitor/            # 监控
```

### 架构原则（高内聚低耦合）

1. **Feature 模块独立** — 每个 feature 是独立模块，可单独编译
2. **依赖单向** — feature → core/data + core/ui，**禁止** feature → app 或 feature → feature
3. **Navigation 组合** — 新增 screen 时：
   - 在对应 feature 模块创建 `ui/navigation/XNavGraph.kt`
   - 在 `Navigation.kt` 调用 `registerXxxRoutes()` 注册
   - **禁止**在 `Navigation.kt` 直接 import screen composable
4. **DI 绑定接口** — `AppModule` 用 `@Binds abstract` 绑定接口，不写 `@Provides` 返回具体类
5. **WidgetUpdater 在 app 层** — WidgetProvider 是 Android 组件，必须在 app，core/data 只提供接口

## Key Conventions

- **Commit Message**: [Conventional Commits](https://www.conventionalcommits.org/)
  - `feat(inventory): add batch delete`
  - `fix(scan): resolve OCR crash on empty image`
  - `refactor(architecture): migrate kapt→KSP`
  - Scope 可选：app, data, ui, scan, category, inventory, forecast, settings, backend
- **Branch**: `feature/<name>` / `fix/<name>` / `refactor/<name>`
- **PR**: 必须关联 Issue， squash merge 到 master
- **KSP > kapt**: 所有支持 KSP 的注解处理器（Hilt/Room）必须用 KSP，不用 kapt

## CI/CD

| Workflow | Trigger | 职责 |
|----------|---------|------|
| `android-ci.yml` | push/PR master | unit test + assembleDebug + ktlint |
| `android-release.yml` | tag v* / 每日 08:00 UTC / manual | 签名 APK + GitHub Release |
| `backend-ci.yml` | push/PR master (backend/**) | test + vet + gofmt + benchmark |

## Things the Agent Must Never Do Here

- ❌ **不要在 Navigation.kt 直接 import feature screen composable** — 必须用注册函数
- ❌ **不要在 feature 模块依赖 app 模块** — 会破坏模块独立性
- ❌ **不要在 `~/.gitignore` 之外的任何地方提交 secrets/keystore** — 用 GitHub Secrets
- ❌ **不要用 kapt 替代 KSP** — Hilt/Room 都支持 KSP，kapt 构建更慢
- ❌ **不要跳过 Issue 直接 coding** — 必须先创建 Issue，再实现

## Known Gotchas

- **Repository 规模**: `HomeStockRepository` 103 行 / 20 方法，规模可控，暂不拆分
- **测试薄弱**: 仅有 1 个 `InventoryDaoTest`，feature 模块无测试，后续可补
- **WidgetUpdater 位置**: 实现在 `app/widget/`，接口在 `core:data`，架构正确
- **NavGraph 路由**: feature NavGraph 用**字符串字面值**（避免 app 编译依赖），app Navigation 用 `R.string`
- **增量构建**: KSP 后增量 11s（之前 kapt 16s），日常开发推荐
- **KSP 版本**: `1.9.20-1.0.14`，需与 Kotlin `1.9.20` 匹配

## Architecture Debt

| 项目 | 现状 | 建议 |
|------|------|------|
| 单元测试覆盖率 | 仅 1 个 DAO 测试 | 补 feature 业务逻辑测试 |
| Repository 规模 | 103 行 / 20 方法 | 可接受，暂不动 |
| Screen sealed class | 分散在 app | 可迁移到 core:ui，ROI 低 |
| Backend benchmark | 有回归检测 | 良好 |

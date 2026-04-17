# HomeStock 实现计划

## Goal

可工作的家庭消耗品管理系统：Go 后端在 fnOS 运行，提供 REST API；Android App 实现扫码入库/库存追踪/消耗预测。

---

## Approach

采用分批实现策略：

**Batch 1：Go 后端核心**
- 先实现后端所有 API + SQLite 数据层
- 用 curl 验证每个接口
- 部署到本地验证

**Batch 2：Android App 骨架 + 库存/品类**
- 项目初始化 + API client + 基础架构
- 库存列表页 + 品类管理页

**Batch 3：扫码入库 + 消耗记录**
- 扫码页 + 入库/出库逻辑
- BottomSheet 扫码结果处理

**Batch 4：消耗预测**
- 预测算法实现 + 预测页 UI

**Batch 5：设置页 + 细节打磨**
- 服务器配置 + 阈值编辑
- 低库存高亮等细节

---

## Steps

### Batch 1：Go 后端（预计 2-3 小时）

- [ ] **1.1** 项目初始化：`go mod init home-stock`，创建 `cmd/` `internal/` 目录结构
- [ ] **1.2** 数据模型：实现 `internal/model/` 下所有 struct（Category/Item/Inventory/ConsumptionRecord）
- [ ] **1.3** 数据库层：SQLite WAL 模式初始化，创建 `categories/items/inventory/consumption_records` 四张表
- [ ] **1.4** Repository 层：`internal/repository/` 实现 CRUD 操作
- [ ] **1.5** Service 层 + 预测算法：`internal/service/` 含业务逻辑 + 指数平滑预测
- [ ] **1.6** Handler 层：`internal/handler/` 实现所有 8 个 API endpoint
- [ ] **1.7** Main 入口：路由注册 + 数据库初始化 + 启动
- [ ] **1.8** 本地编译测试：`go build -o home-stock .` + 本机跑起来
- [ ] **1.9** curl 验证：用 curl 依次测试每个 API 确认正常
- [ ] **1.10 CHECKPOINT** 后端验证完成，汇报状态

### Batch 2：Android 骨架 + 库存/品类（预计 2-3 小时）

- [ ] **2.1** Android 项目初始化（Kotlin + Jetpack Compose + Material 3）
- [ ] **2.2** 依赖配置：Retrofit + OkHttp + Hilt + CameraX + ML Kit Barcode Scanning
- [ ] **2.3** API Client：Retrofit 接口定义 + data class
- [ ] **2.4** Repository 封装：ItemsRepository / InventoryRepository / CategoryRepository
- [ ] **2.5** 库存列表页：Compose LazyColumn，显示品名/数量/阈值指示器，低库存红色高亮
- [ ] **2.6** 分类管理页：Tab 筛选 + 分类列表
- [ ] **2.7 CHECKPOINT** 骨架 + 库存页完成

### Batch 3：扫码入库 + 消耗记录（预计 2-3 小时）

- [ ] **3.1** 扫码页：CameraX 预览 + ML Kit 条码识别
- [ ] **3.2** 扫码结果 BottomSheet：命中/未命中两种 UI
- [ ] **3.3** 入库 API 调用 + Toast 反馈
- [ ] **3.4** 出库/消耗登记页
- [ ] **3.5 CHECKPOINT** 扫码入库完成

### Batch 4：消耗预测（预计 1-2 小时）

- [ ] **4.1** 预测页：调用 `/forecast` API，列表按 days_until_empty 排序
- [ ] **4.2** 颜色指示器：critical/warning/normal 三色
- [ ] **4.3 CHECKPOINT** 预测页完成

### Batch 5：设置页 + 细节（预计 1 小时）

- [ ] **5.1** 设置页：服务器地址 EditText + 保存到 DataStore
- [ ] **5.2** 添加商品页：扫码 + 手动表单
- [ ] **5.3** 阈值编辑功能
- [ ] **5.4 CHECKPOINT** 全部完成

---

## Risks & Mitigations

| Risk | Mitigation |
|------|------------|
| fnOS 编译 Go 困难 | 在本地 Linux 交叉编译，再 scp 到 fnOS |
| Android 扫码库选型 | ML Kit 条码扫描成熟稳定 |
| SQLite 并发 | WAL 模式 + 简单重试机制 |
| 预测算法不准 | MVP 用指数平滑，标记 insufficient_data 状态 |

---

## Definition of Done

- **后端**：curl 测试所有 API 返回正确，数据落 SQLite 文件
- **App**：5 个 Tab 均可正常交互，扫码到入库全流程跑通
- **预测**：有历史消耗数据时能展示预计用完日期

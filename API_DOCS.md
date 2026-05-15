# 项目接口文档（简体中文）

说明：本文件以方便前端对接为目标，包含认证、库存、入库、出库、库位、仪表盘、审计等核心接口的请求/响应格式、示例、注意事项与初始化说明。

1. 通用响应格式
- 所有接口均返回统一包装类型 ApiResponse<T>：
  - code: int （0 表示成功，非 0 表示错误）
  - message: string （提示信息）
  - data: T （接口返回的具体数据）
  - page: PageInfo | null （分页接口返回分页信息）

- PageInfo 字段：
  - page: 当前页（从 0 开始）
  - size: 每页大小
  - totalElements: 总记录数
  - totalPages: 总页数

示例成功响应：
```json
{ "code": 0, "message": "ok", "data": { }, "page": null }
```

示例错误响应：
```json
{ "code": 401, "message": "invalid credentials", "data": null, "page": null }
```

2. 认证（Auth）
- 登录
  - URL: POST /api/auth/login
  - Headers: Content-Type: application/json
  - Body JSON: { "username": "admin", "password": "admin123" }
  - 成功返回（data 示例）：
    ```json
    { "token": "<jwt-string>", "expiresAt": "2026-05-08T20:00:00", "user": { "id":1, "username":"admin" } }
    ```
  - 说明：返回的 token 为 JWT（HMAC256）；后续请求在 Header 中携带 Authorization: Bearer <token> 或 X-Auth-Token: <token>

- 登出
  - URL: POST /api/auth/logout
  - Headers: Authorization: Bearer <token>
  - 返回: ApiResponse.ok(null)

3. 库存接口（Inventory） — 完整 CRUD
- 列表（分页/筛选）
  - URL: GET /api/wms/inventory
  - Query 参数：keyword, category, page (默认 0), size (默认 20), sort
  - 返回: ApiResponse<List<InventoryItem>> + page
  - InventoryItem 关键字段：id, name, sku, category, quantity, locationId, batchNo, createdAt, status
  - 示例：
    curl -X GET "http://localhost:8080/api/wms/inventory?page=0&size=20" -H "Authorization: Bearer <token>"

- 获取单条
  - URL: GET /api/wms/inventory/{id}
  - 返回: ApiResponse<InventoryItem>
  - 示例：
    curl -X GET "http://localhost:8080/api/wms/inventory/123" -H "Authorization: Bearer <token>"

- 创建
  - URL: POST /api/wms/inventory
  - Headers: Authorization + Content-Type: application/json
  - Body (示例):
    ```json
    { "name":"电阻 AA-100", "sku":"AA-100", "category":"电子", "quantity":500, "locationId":12, "batchNo":"BATCH-20260501" }
    ```
  - 返回: ApiResponse<InventoryItem>（创建后返回实体，包含 id 与 createdAt）

- 更新
  - URL: PUT /api/wms/inventory/{id}
  - Body: 完整或部分 InventoryItem JSON（服务端以传入字段覆盖为准）
  - 返回: ApiResponse<InventoryItem>（更新后的实体）

- 删除
  - URL: DELETE /api/wms/inventory/{id}
  - 返回: ApiResponse.ok(null)

- 备注与前端注意点：
  - 后端会在返回的 InventoryItem 中设置 status 字段（"低库存" 或 "正常"），前端无需自己判断阈值。
  - 创建/更新时请不要在请求中传密码等敏感字段；若有敏感字段需要审计，请与后端约定脱敏规则。
  - 低库存预警使用 Redis 缓存以减轻数据库负载：
    - Redis Key: `wms:lowStockCount`
    - 缓存 TTL: 5 分钟（如果读到非法值或缓存 miss，会回退到数据库并重建缓存）。
    - 写操作一致性：当后端发生可能影响库存的写操作（例如在 `POST/PUT/DELETE` 的库存、入库、出库接口）时，服务端会在写库成功后主动刷新（重建）该缓存，保证 Redis 与数据库的一致性。
    - 前端无需直接访问 Redis；直接使用后端的 `/api/wms/dashboard` 和 `/api/wms/inventory` 接口即可获得一致的低库存数据。

4. 入库管理（Inbound Orders） — 完整 CRUD
- 列表
  - URL: GET /api/wms/inbound-orders
  - Query: page, size
  - 返回: ApiResponse<List<InboundOrder>> + page

- 获取单条
  - URL: GET /api/wms/inbound-orders/{id}
  - 返回: ApiResponse<InboundOrder>

- 创建
  - URL: POST /api/wms/inbound-orders
  - Body 示例:
    ```json
    { "orderNo":"IN-202605-010", "supplier":"供应商A", "type":"采购入库", "quantity":100, "eta":"2026-05-10T10:00:00", "operator":"张三" }
    ```
  - 返回: ApiResponse<InboundOrder>（包含 id 与 createdAt）

- 更新
  - URL: PUT /api/wms/inbound-orders/{id}
  - Body: 更新字段 JSON
  - 返回: ApiResponse<InboundOrder>

- 删除
  - URL: DELETE /api/wms/inbound-orders/{id}
  - 返回: ApiResponse.ok(null)

- 说明：创建/更新的审计会被后端自动记录到 `audit_logs`（切面实现），无需 Controller 手动调用。

5. 出库管理（Outbound Orders） — 完整 CRUD
- 列表
  - URL: GET /api/wms/outbound-orders
  - Query: page, size
  - 返回: ApiResponse<List<OutboundOrder>> + page

- 获取单条
  - URL: GET /api/wms/outbound-orders/{id}
  - 返回: ApiResponse<OutboundOrder>

- 创建
  - URL: POST /api/wms/outbound-orders
  - Body 示例:
    ```json
    { "orderNo":"OUT-202605-010", "customer":"客户A", "type":"销售出库", "quantity":50, "destination":"上海仓库", "operator":"李四" }
    ```
  - 返回: ApiResponse<OutboundOrder>（包含 id 与 createdAt）

- 更新
  - URL: PUT /api/wms/outbound-orders/{id}
  - Body: 更新字段 JSON
  - 返回: ApiResponse<OutboundOrder>

- 删除
  - URL: DELETE /api/wms/outbound-orders/{id}
  - 返回: ApiResponse.ok(null)

- 说明：所有写操作（创建/更新/删除）会被 AOP 切面自动记录到 `audit_logs`，包含 userId/username、action、resourceType、resourceId、ip、userAgent、result 等信息。

6. 库位管理（Locations） — 完整 CRUD
- 基本路径：/api/wms/locations
- 说明：管理仓库中的货位/库位信息，包含编码、分区、容量、已用、状态、最近盘点时间等。

- 列表
  - 方法：GET
  - URL: /api/wms/locations
  - 返回：ApiResponse<List<Location>>
  - 示例：curl -X GET "http://localhost:8080/api/wms/locations" -H "Authorization: Bearer <token>"

- 获取单条
  - 方法：GET
  - URL: /api/wms/locations/{id}
  - 返回：ApiResponse<Location>
  - 示例：curl -X GET "http://localhost:8080/api/wms/locations/1" -H "Authorization: Bearer <token>"

- 创建
  - 方法：POST
  - URL: /api/wms/locations
  - Headers: Authorization + Content-Type: application/json
  - Body 示例：
    ```json
    {
      "locationCode": "A-01-01",
      "zone": "A",
      "capacity": 100,
      "used": 0,
      "status": "AVAILABLE",
      "lastInventoryAt": "2026-05-08T10:00:00"
    }
    ```
  - 返回：ApiResponse<Location>（包含 id 与 createdAt/lastInventoryAt）

- 更新
  - 方法：PUT
  - URL: /api/wms/locations/{id}
  - Body：要更新的字段 JSON（服务器以实体替换/覆盖为准）
  - 返回：ApiResponse<Location>（更新后的实体）

- 删除
  - 方法：DELETE
  - URL: /api/wms/locations/{id}
  - 返回：ApiResponse.ok(null)

- 说明：写操作会被 AOP 切面自动记录到 `audit_logs`，无需 Controller 手动写入。

7. 作业调度（Dispatch Tasks） — 完整 CRUD
- 基本路径：/api/wms/dispatch-tasks
- 说明：用于创建、查询和管理仓库的作业调度任务，例如拣货/移库/盘点任务等。

- 列表
  - 方法：GET
  - URL: /api/wms/dispatch-tasks
  - Query: type (可选，用于按任务类型过滤), page, size
  - 返回：ApiResponse<List<DispatchTask>> + page
  - DispatchTask 关键字段：id, taskNo, type, priority, status, relatedOrderNo, locationFrom, locationTo, assignedTo, createdAt

- 获取单条
  - 方法：GET
  - URL: /api/wms/dispatch-tasks/{id}
  - 返回：ApiResponse<DispatchTask>
  - 示例：curl -X GET "http://localhost:8080/api/wms/dispatch-tasks/1" -H "Authorization: Bearer <token>"

- 创建
  - 方法：POST
  - URL: /api/wms/dispatch-tasks
  - Body 示例:
    ```json
    {
      "taskNo": "DT-202605-001",
      "type": "PICK",
      "priority": 5,
      "relatedOrderNo": "OUT-202605-010",
      "locationFrom": "A-01-01",
      "locationTo": "Packing-01",
      "assignedTo": "picker01"
    }
    ```
  - 返回：ApiResponse<DispatchTask>（包含 id 与 createdAt）

- 更新
  - 方法：PUT
  - URL: /api/wms/dispatch-tasks/{id}
  - Body: 更新字段 JSON（例如 status、assignedTo）
  - 返回：ApiResponse<DispatchTask>（更新后的实体）

- 删除
  - 方法：DELETE
  - URL: /api/wms/dispatch-tasks/{id}
  - 返回：ApiResponse.ok(null)

- 说明：写操作会被 AOP 自动记录到 `audit_logs`。

8. 仪表盘（Dashboard）
- 概览
  - URL: GET /api/wms/dashboard
  - 返回: ApiResponse<object>，关键字段：kpis, lowStockCount, alertCount, trends, categories, progress
  - 说明：`lowStockCount` 与 `alertCount` 均使用后端实际计算的低库存数（来自 `InventoryService.lowStockCount()`），不再硬编码为固定值；该计算优先从 Redis 缓存读取（见库存部分的缓存说明）。

9. 审计日志（Audit Logs）
- 表: audit_logs
  - 字段包括：id, user_id, username, action, resource_type, resource_id, request_payload, result, ip, user_agent, duration_ms, created_at
- 查询（API）：
  - GET /api/wms/audit-logs?page=&size=&action=&username=&from=&to=&sort=
  - 示例：curl -X GET "http://localhost:8080/api/wms/audit-logs?page=0&size=20&action=OUTBOUND_CREATE" -H "Authorization: Bearer <token>"

10. 初始化与开发账号
- 脚本位置: sql/create_mywms.sql
- 开发用 admin（仅用于开发/测试）：
  ```sql
  INSERT INTO users (username, password_hash, full_name, email) VALUES ('admin', 'admin123', 'Administrator', 'admin@example.com');
  ```
  - 说明：若 password_hash 不是 bcrypt，后端会在首次登录时自动用 BCrypt 重哈希并写回数据库。

11. 错误处理建议与前端注意事项
- 统一约定：code === 0 成功，非 0 表示错误；前端根据 code 做统一处理（401 -> 跳转登录）
- token 存储建议：优先 httpOnly cookie，或短时内存；避免 localStorage 的 XSS 风险
- 审计延迟：审计写入为异步，短时间内可能未立即可见

12. 常见调试命令（PowerShell / curl 示例）
- 登录获取 token：
  ```bash
  curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}'
  ```
- 库位 CRUD 示例：
  - 创建：
    ```bash
    curl -X POST http://localhost:8080/api/wms/locations -H "Authorization: Bearer <token>" -H "Content-Type: application/json" -d '{"locationCode":"A-01-01","zone":"A","capacity":100}'
    ```
  - 更新：
    ```bash
    curl -X PUT http://localhost:8080/api/wms/locations/1 -H "Authorization: Bearer <token>" -H "Content-Type: application/json" -d '{"capacity":120}'
    ```
  - 删除：
    ```bash
    curl -X DELETE http://localhost:8080/api/wms/locations/1 -H "Authorization: Bearer <token>"
    ```

13. 后续可选项
- 将 Jwt secret 配置化（application.properties / 环境变量）
- 增加审计查询更多筛选项或导出功能
- 将审计写入改为消息队列以提升吞吐与可靠性

---

如需我把文档再生成 OpenAPI (yaml/json) 或增加用户角色权限控制，请告诉我下一步。

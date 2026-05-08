# 项目接口文档（简体中文）

说明：本文件以方便前端对接为目标，包含认证、库存、仪表盘、出库创建与审计等核心接口的请求/响应格式、示例、注意事项与初始化说明。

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
{
  "code": 0,
  "message": "ok",
  "data": { ... },
  "page": null
}
```

示例错误响应：
```json
{
  "code": 401,
  "message": "invalid credentials",
  "data": null,
  "page": null
}
```

2. 认证（Auth）
- 登录
  - URL: POST /api/auth/login
  - Headers: Content-Type: application/json
  - Body JSON:
    { "username": "admin", "password": "admin123" }
  - 成功返回：code=0，data 示例：
    ```json
    {
      "token": "<jwt-string>",
      "expiresAt": "2026-05-08T20:00:00",
      "user": { "id": 1, "username": "admin", "fullName": "Administrator", "email": "admin@example.com" }
    }
    ```
  - 错误码：
    - 400: 参数缺失
    - 401: 凭证错误
  - 说明：返回的 token 为 JWT（HMAC256）；后续请求请在 Header 中携带：Authorization: Bearer <token> 或 X-Auth-Token: <token>

- 登出
  - URL: POST /api/auth/logout
  - Headers: Authorization: Bearer <token> 或 X-Auth-Token
  - 返回: ApiResponse.ok(null)
  - 说明：JWT 为无状态 token，服务端默认不保存黑名单；logout 仅建议客户端删除本地 token。如需立即废弃请告知以实现黑名单方案。

3. 库存接口（Inventory）
- 列表
  - URL: GET /api/wms/inventory
  - Query 参数：keyword, category, page (默认 0), size (默认 20), sort
  - 返回: ApiResponse<List<InventoryItem>>，并返回 page: PageInfo
  - InventoryItem 关键字段：
    - id, name, sku, category, quantity, locationId, batchNo, createdAt
    - status: "低库存" 或 "正常"（后端会按阈值设置，前端可直接使用 item.status === '低库存'）
  - 示例：
    ```bash
    curl -X GET "http://localhost:8080/api/wms/inventory?page=0&size=20" -H "Authorization: Bearer <token>"
    ```

4. 仪表盘（Dashboard）
- 概览
  - URL: GET /api/wms/dashboard
  - 返回: ApiResponse<object>，data 关键字段：
    - kpis: [{ label, value, unit?, trend? }, ...]（包含低库存项）
    - lowStockCount: number
    - alertCount: number（等于 lowStockCount）
    - trends: 近7天的 inbound/outbound/inventory 快照
    - categories: 按 category 聚合的 { name, value }
    - progress: 如采购到货进度
  - 说明：alertCount 已由后端统计低库存数，不再硬编码。

5. 出库单（Outbound Orders）
- 创建
  - URL: POST /api/wms/outbound-orders
  - Headers: Authorization: Bearer <token>, Content-Type: application/json
  - Body: OutboundOrder JSON（至少包含必要字段，如 orderNo, customer, quantity, destination 等，详见后端模型）
  - 返回: ApiResponse<OutboundOrder>（返回包含 id 的创建后实体）
  - 审计：创建成功后后端会异步写入 audit_logs（action=OUTBOUND_CREATE, resource_type=OutboundOrder, resource_id=订单 id, user_id/username 从 token 提取），记录 ip 与 user agent

6. 审计日志（审计表说明）
- 表: audit_logs
  - 字段包括：id, user_id, username, action, resource_type, resource_id, request_payload, result, ip, user_agent, duration_ms, created_at
- 查询示例（直接在 DB）：
  ```sql
  SELECT * FROM audit_logs ORDER BY created_at DESC LIMIT 50;
  ```
- 若需要前端查看审计日志，可请求新增分页查询接口 /api/wms/audit-logs（我可以实现）

- 新增接口：分页/筛选审计日志
  - URL: GET /api/wms/audit-logs
  - Headers: Authorization: Bearer <token>
  - Query 参数（全部可选）：
    - action: string（按 action 精确匹配）
    - username: string（按 username 精确匹配）
    - from: ISO DateTime（例如 2026-05-01T00:00:00）
    - to: ISO DateTime
    - page: int（从 0 开始，默认 0）
    - size: int（默认 20）
    - sort: string（例如 created_at,desc 或 created_at,asc; 默认按 created_at desc）
  - 返回: ApiResponse<List<AuditLog>>，并在 page 字段返回分页信息 PageInfo
  - 示例请求：
    ```bash
    curl -X GET "http://localhost:8080/api/wms/audit-logs?page=0&size=20&action=OUTBOUND_CREATE" -H "Authorization: Bearer <token>"
    ```
  - 示例响应（精简）：
    ```json
    {
      "code": 0,
      "message": "ok",
      "data": [ { "id": 123, "userId": 1, "username": "admin", "action": "OUTBOUND_CREATE", "resourceType": "OutboundOrder", "resourceId": "45", "ip": "127.0.0.1", "userAgent": "...", "createdAt": "2026-05-08T12:34:56" }, ... ],
      "page": { "page":0, "size":20, "totalElements": 157, "totalPages": 8 }
    }
    ```

7. 初始化与开发账号
- 脚本位置: sql/create_mywms.sql
- 我已在脚本中插入一条开发用 admin 记录（仅 dev）：
  ```sql
  INSERT INTO users (username, password_hash, full_name, email) VALUES ('admin', 'admin123', 'Administrator', 'admin@example.com');
  ```
- 说明：服务端会检测存储的 password_hash 是否为 bcrypt（以 "$2" 开头）。如果不是 bcrypt 并且明文匹配，会在首次登录时用 BCrypt 对密码重哈希并写回数据库，从而保证后续为安全存储。上线前请务必替换为强随机 bcrypt 哈希并删除示例账号。

8. 错误处理建议与前端注意事项
- 若接口返回 code !== 0，前端应显示 message 并根据 code 做处理（401 -> 跳转登录）
- token 存储建议：优先 httpOnly cookie，或在内存中保存，避免 localStorage 的 XSS 风险
- token 过期处理：后端返回 401 时前端应引导用户重新登录

9. 常见调试命令（PowerShell / curl 示例）
- 登录并获取 token：
  ```bash
  curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}'
  ```
- 列库存：
  ```bash
  curl -X GET "http://localhost:8080/api/wms/inventory?page=0&size=20" -H "Authorization: Bearer <token>"
  ```
- 创建出库：
  ```bash
  curl -X POST http://localhost:8080/api/wms/outbound-orders -H "Authorization: Bearer <token>" -H "Content-Type: application/json" -d '{"orderNo":"OUT-202605-999","customer":"客户X","quantity":10}'
  ```

10. 后续可选项（如需我实现）
- 将 Jwt secret 从代码硬编码改为配置化（application.properties / 环境变量），并在 README 中说明部署时如何注入
- 添加审计日志分页/筛选接口
- 添加用户管理（创建/修改密码/启用禁用）接口
- 使用 Redis 黑名单或 short-lifetime + refresh token 方案以支持立即强制登出

---

如果你希望我把该文档转为 OpenAPI（yaml/json）或新增审计查询 API，请回复我将继续实现。

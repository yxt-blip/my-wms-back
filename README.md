# my-wms-back

此 README 提供在本地快速运行与联调后端（基于 MyBatis-Plus + MySQL）的步骤，以及常用 API 示例（遵循 `/api/wms` 前缀）。

## 目录
- 准备工作
- 创建数据库（SQL）
- 配置应用
- 构建与运行
- 常用接口与示例请求（PowerShell）
- 已实现的简要说明与后续建议

## 准备工作
- JDK 17
- Maven（项目自带 `mvnw.cmd`，推荐使用）
- 本地或远程 MySQL 8+

## 创建数据库
脚本文件：`sql/create_mywms.sql`（项目根下的 `sql` 目录）。在 MySQL 中运行：

```powershell
mysql -u root -p < "E:\GraduationProject\my-wms\my-wms-back\sql\create_mywms.sql"
```

脚本会创建 `mywms` 数据库、表、索引、视图、示例数据与一个示例存储过程。

> 如果你使用其他 MySQL 用户，请先在脚本中创建用户或修改连接信息。

## 配置应用
编辑文件：`src/main/resources/application.properties`

主要配置项（示例）：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mywms?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&useSSL=false
spring.datasource.username=root
spring.datasource.password=你的密码
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# MyBatis-Plus 驼峰映射
mybatis-plus.configuration.map-underscore-to-camel-case=true
```

将 `spring.datasource.username` 和 `spring.datasource.password` 修改为你的数据库凭据。

## 构建与运行
在 PowerShell 中执行（项目根）：

```powershell
cd "E:\GraduationProject\my-wms\my-wms-back"
.\mvnw.cmd -DskipTests package
.\mvnw.cmd spring-boot:run
```

应用启动后监听 `http://localhost:8080`。

## 常用接口与示例（均以 PowerShell 为例）
统一前缀：`/api/wms`

1. 仓储看板 - GET `/api/wms/dashboard`
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/dashboard" -Method GET
```

返回包含 `kpis`, `trends`, `categories`, `progress`, `alertCount` 的 JSON。

2. 库存查询 - GET `/api/wms/inventory`
支持查询参数：`keyword`, `category`, `page`, `size`, `sort`（示例：`sort=quantity,desc`）

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/inventory?page=0&size=10&keyword=电池&category=电子&sort=quantity,desc" -Method GET
```

3. 入库单列表 - GET `/api/wms/inbound-orders`
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/inbound-orders?page=0&size=10" -Method GET
```

创建入库单 - POST `/api/wms/inbound-orders`
```powershell
$body = @{
  orderNo = "IN-TEST-001"
  supplier = "华东钢材有限公司"
  type = "采购入库"
  quantity = 1260
  eta = "2026-05-06T16:00:00"
  operator = "张倩"
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/inbound-orders" -Method POST -ContentType "application/json" -Body $body
```

4. 出库单列表 / 创建 - 路径 `/api/wms/outbound-orders`（GET / POST，示例同入库单）

5. 库位查询 - GET `/api/wms/locations`
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/locations" -Method GET
```

6. 质量追溯 - GET `/api/wms/traces/{batchNo}`
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/traces/BATCH-20260501" -Method GET
```

7. 作业调度 - GET `/api/wms/dispatch-tasks`（支持 `type` 过滤）
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/wms/dispatch-tasks?type=PICK&page=0&size=10" -Method GET
```

## 已实现的简要说明
- 使用 MyBatis-Plus 实体与 Mapper（`InventoryItem`、`InboundOrder`、`OutboundOrder`、`Location`、`TraceEvent`、`DispatchTask`）。
- 提供了基本的 Controller（最小实现，支持分页/筛选/创建入库/出库单的基础操作）。
- 数据库表结构与示例数据在 `sql/create_mywms.sql` 中定义。

## 后续建议（可选）
- 将 `DataLoader` 改为通过 Mapper 写入数据库（目前示例数据由 SQL 脚本插入）。
- 完善 `POST /inbound-orders` 与 `/outbound-orders` 的明细（items）处理，添加事务与校验。
- 添加验证注解（JSR-303），并统一错误返回结构。
- 增加单元测试与集成测试以自动化检验关键路径。

---
如果你希望我现在执行某个具体动作（例如：A) 把 `DataLoader` 改为写入 DB，B) 完善 POST 创建明细并返回完整对象，C) 添加 DTO 校验并完善错误码，D) 生成一个示例 curl/PowerShell 脚本集合），请输入对应字母，我会继续实现和验证。

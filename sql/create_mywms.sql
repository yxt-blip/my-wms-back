-- MyWMS: 建库与建表脚本（MySQL 8+）
-- 用途：为 my-wms-back 项目创建数据库和初始表结构，包含示例数据与便捷视图/存储过程
-- 使用方法：在 MySQL 中运行：
--   mysql -u root -p < create_mywms.sql

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1) 创建数据库
CREATE DATABASE IF NOT EXISTS `mywms` CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
USE `mywms`;

-- 2) 用户（可选）：创建专用用户并授权（根据需要调整密码）
-- CREATE USER 'mywms_user'@'%' IDENTIFIED BY 'change_this_password';
-- GRANT ALL PRIVILEGES ON mywms.* TO 'mywms_user'@'%';
-- FLUSH PRIVILEGES;

-- 3) 表：inventory_item
DROP TABLE IF EXISTS `inventory_item`;
CREATE TABLE `inventory_item` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `sku` VARCHAR(100) NOT NULL,
  `category` VARCHAR(100),
  `quantity` INT NOT NULL DEFAULT 0,
  `location_id` BIGINT,
  `batch_no` VARCHAR(100),
  `created_at` DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_inventory_sku ON inventory_item(sku);
CREATE INDEX idx_inventory_category ON inventory_item(category);
CREATE INDEX idx_inventory_batch_no ON inventory_item(batch_no);
CREATE INDEX idx_inventory_location ON inventory_item(location_id);
-- 建议：如需全文搜索 name，可启用全文索引（仅 InnoDB/MySQL 5.6+ 支持）
-- CREATE FULLTEXT INDEX ft_inventory_name ON inventory_item(name);

-- 4) 表：inbound_order
DROP TABLE IF EXISTS `inbound_order`;
CREATE TABLE `inbound_order` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `order_no` VARCHAR(100) NOT NULL UNIQUE,
  `supplier` VARCHAR(255),
  `type` VARCHAR(50),
  `quantity` INT DEFAULT 0,
  `eta` DATETIME(3),
  `operator` VARCHAR(100),
  `status` VARCHAR(50) DEFAULT 'CREATED',
  `created_at` DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5) 表：inbound_order_item
DROP TABLE IF EXISTS `inbound_order_item`;
CREATE TABLE `inbound_order_item` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `inbound_order_id` BIGINT NOT NULL,+
  `sku` VARCHAR(100) NOT NULL,
  `name` VARCHAR(255),
  `qty` INT DEFAULT 0,
  `unit` VARCHAR(50),
  `batch_no` VARCHAR(100),
  FOREIGN KEY (`inbound_order_id`) REFERENCES `inbound_order`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6) 表：outbound_order
DROP TABLE IF EXISTS `outbound_order`;
CREATE TABLE `outbound_order` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `order_no` VARCHAR(100) NOT NULL UNIQUE,
  `customer` VARCHAR(255),
  `type` VARCHAR(50),
  `quantity` INT DEFAULT 0,
  `destination` VARCHAR(255),
  `operator` VARCHAR(100),
  `status` VARCHAR(50) DEFAULT 'CREATED',
  `created_at` DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7) 表：outbound_order_item
DROP TABLE IF EXISTS `outbound_order_item`;
CREATE TABLE `outbound_order_item` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `outbound_order_id` BIGINT NOT NULL,
  `sku` VARCHAR(100) NOT NULL,
  `name` VARCHAR(255),
  `qty` INT DEFAULT 0,
  `unit` VARCHAR(50),
  `batch_no` VARCHAR(100),
  FOREIGN KEY (`outbound_order_id`) REFERENCES `outbound_order`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8) 表：location
DROP TABLE IF EXISTS `location`;
CREATE TABLE `location` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `location_code` VARCHAR(50) NOT NULL UNIQUE,
  `zone` VARCHAR(50),
  `capacity` INT DEFAULT 0,
  `used` INT DEFAULT 0,
  `status` VARCHAR(50) DEFAULT 'AVAILABLE',
  `last_inventory_at` DATETIME(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9) 表：trace_event
DROP TABLE IF EXISTS `trace_event`;
CREATE TABLE `trace_event` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `batch_no` VARCHAR(100) NOT NULL,
  `event_type` VARCHAR(50),
  `timestamp` DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
  `ref` VARCHAR(100),
  `location` VARCHAR(100),
  `qty` INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_trace_batch_no ON trace_event(batch_no);
CREATE INDEX idx_trace_type_ts ON trace_event(event_type, timestamp);

-- 10) 表：dispatch_task
DROP TABLE IF EXISTS `dispatch_task`;
CREATE TABLE `dispatch_task` (
  `id` BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `task_no` VARCHAR(100) NOT NULL UNIQUE,
  `type` VARCHAR(50),
  `priority` INT DEFAULT 5,
  `status` VARCHAR(50) DEFAULT 'PENDING',
  `related_order_no` VARCHAR(100),
  `location_from` VARCHAR(100),
  `location_to` VARCHAR(100),
  `assigned_to` VARCHAR(100),
  `created_at` DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_dispatch_type_status ON dispatch_task(type, status);

-- 11) 视图：便于 Dashboard 查询汇总
DROP VIEW IF EXISTS vw_dashboard_overview;
CREATE VIEW vw_dashboard_overview AS
SELECT
  (SELECT COALESCE(SUM(quantity),0) FROM inventory_item) AS total_inventory_qty,
  (SELECT COUNT(DISTINCT sku) FROM inventory_item) AS unique_skus,
  (SELECT COUNT(*) FROM inbound_order WHERE status='CREATED') AS pending_inbound_orders,
  (SELECT COUNT(*) FROM outbound_order WHERE status='CREATED') AS pending_outbound_orders,
  (SELECT COUNT(*) FROM location) AS locations_count;

DROP VIEW IF EXISTS vw_inventory_categories;
CREATE VIEW vw_inventory_categories AS
SELECT category, SUM(quantity) AS total_qty, COUNT(*) AS items_count
FROM inventory_item
GROUP BY category;

-- 12) 存储过程：示例 - 创建入库单并插入明细（可在应用层调用）
DROP PROCEDURE IF EXISTS sp_create_inbound_order;
DELIMITER $$
CREATE PROCEDURE sp_create_inbound_order(
  IN p_order_no VARCHAR(100),
  IN p_supplier VARCHAR(255),
  IN p_type VARCHAR(50),
  IN p_eta DATETIME(3),
  IN p_operator VARCHAR(100)
)
BEGIN
  INSERT INTO inbound_order (order_no, supplier, type, eta, operator, status)
  VALUES (p_order_no, p_supplier, p_type, p_eta, p_operator, 'CREATED');
  -- 返回新建的 id
  SELECT LAST_INSERT_ID() AS inbound_order_id;
END$$
DELIMITER ;

-- 13) 示例数据（更多）
INSERT INTO inventory_item (name, sku, category, quantity, location_id, batch_no) VALUES
('电阻 AA-100', 'AA-100', '电子', 500, 12, 'BATCH-20260501'),
('电容 CC-200', 'CC-200', '电子', 300, 14, 'BATCH-20260502'),
('螺丝 M4', 'SCREW-M4', '五金', 2000, 21, 'BATCH-20260430'),
('电池 AAA', 'BAT-AAA', '电子', 150, 11, 'BATCH-20260503'),
('螺母 M4', 'NUT-M4', '五金', 1200, 22, 'BATCH-20260428');

INSERT INTO inbound_order (order_no, supplier, type, quantity, eta, operator, status) VALUES
('IN-202605-001','华东钢材有限公司','采购入库',1260,'2026-05-06 16:00:00','张倩','CREATED'),
('IN-202605-002','东莞电子厂','采购入库',800,'2026-05-07 10:00:00','李明','RECEIVED');

-- inbound_order_item: 关联第一条入库单
INSERT INTO inbound_order_item (inbound_order_id, sku, name, qty, unit, batch_no) VALUES
( (SELECT id FROM inbound_order WHERE order_no='IN-202605-001' LIMIT 1), 'AA-100', '电阻 AA-100', 500, '件', 'BATCH-20260501'),
( (SELECT id FROM inbound_order WHERE order_no='IN-202605-001' LIMIT 1), 'CC-200', '电容 CC-200', 300, '件', 'BATCH-20260502');

INSERT INTO outbound_order (order_no, customer, type, quantity, destination, operator, status) VALUES
('OUT-202605-001','客户A','销售出库',200,'上海仓库','张强','CREATED'),
('OUT-202605-002','客户B','销售出库',150,'广州仓库','王敏','PICKED');

INSERT INTO outbound_order_item (outbound_order_id, sku, name, qty, unit, batch_no) VALUES
( (SELECT id FROM outbound_order WHERE order_no='OUT-202605-001' LIMIT 1), 'BAT-AAA', '电池 AAA', 100, '件', 'BATCH-20260503');

INSERT INTO location (location_code, zone, capacity, used, status) VALUES
('A-01-01','A',100,45,'AVAILABLE'),
('B-02-05','B',50,50,'OCCUPIED'),
('A-05-03','A',80,30,'AVAILABLE'),
('C-01-01','C',120,0,'AVAILABLE');

INSERT INTO trace_event (batch_no, event_type, timestamp, ref, location, qty) VALUES
('BATCH-20260501','INBOUND','2026-05-01 10:00:00','IN-202605-001','A-01-01',500),
('BATCH-20260501','PUTAWAY','2026-05-01 12:00:00','TASK-001','A-05-03',500),
('BATCH-20260502','INBOUND','2026-05-02 09:30:00','IN-202605-002','B-02-05',300);

INSERT INTO dispatch_task (task_no, type, priority, status, related_order_no, location_from, location_to, assigned_to) VALUES
('TASK-001','PUTAWAY',3,'PENDING','IN-202605-001','A-01-01','A-05-03',NULL),
('TASK-002','PICK',2,'PENDING','OUT-202605-001','A-05-03',NULL,NULL),
('TASK-003','REPLENISH',4,'COMPLETED',NULL,'C-01-01','A-01-01','robot-1');

-- Users table
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(100) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(200) DEFAULT NULL,
  `email` VARCHAR(200) DEFAULT NULL,
  `enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_users_username` (`username`),
  KEY `idx_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tokens table (用于持久化 session token)
CREATE TABLE IF NOT EXISTS `tokens` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `token` VARCHAR(255) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `issued_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expires_at` TIMESTAMP NOT NULL,
  `revoked` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_tokens_token` (`token`),
  KEY `idx_tokens_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Audit logs table
CREATE TABLE IF NOT EXISTS `audit_logs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `username` VARCHAR(100) DEFAULT NULL,
  `action` VARCHAR(100) NOT NULL,
  `resource_type` VARCHAR(50) DEFAULT NULL,
  `resource_id` VARCHAR(100) DEFAULT NULL,
  `request_payload` TEXT,
  `result` TEXT,
  `ip` VARCHAR(45) DEFAULT NULL,
  `user_agent` VARCHAR(255) DEFAULT NULL,
  `duration_ms` INT DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_audit_user_created` (`user_id`, `created_at`),
  KEY `idx_audit_action_created` (`action`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert a default admin user (开发用，明文密码将被首次登录时自动转为 BCrypt 哈希)
INSERT INTO users (username, password_hash, full_name, email) VALUES ('admin', 'admin123', 'Administrator', 'admin@example.com');

-- 14) 额外索引建议（根据查询场景添加）
-- 例如：按 sku+batch 常用查询
CREATE INDEX IF NOT EXISTS idx_inventory_sku_batch ON inventory_item(sku, batch_no);
-- 例如：订单按 created_at 查询
ALTER TABLE inbound_order ADD INDEX idx_inbound_created_at (created_at);
ALTER TABLE outbound_order ADD INDEX idx_outbound_created_at (created_at);

SET FOREIGN_KEY_CHECKS = 1;

-- 15) 使用说明：
-- - 若在应用层使用 MyBatis-Plus，请确保实体类属性与字段名下划线映射一致（mybatis-plus configuration map-underscore-to-camel-case=true）。
-- - sp_create_inbound_order 只是演示，实际应用建议在应用层完成事物控制并使用预编译 SQL 或 MyBatis Mapper。
-- - 如需清空数据可运行 DROP TABLE 语句并重新运行本脚本。

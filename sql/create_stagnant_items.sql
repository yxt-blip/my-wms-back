-- ...new file...
-- Create table for storing stagnant (idle) items detected by scheduled job
-- Using SKU as unique identifier (no warehouse_id in current schema)
CREATE TABLE IF NOT EXISTS stagnant_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  item_id BIGINT NULL,
  sku VARCHAR(100) NOT NULL,
  last_in_time DATETIME NULL,
  last_out_time DATETIME NULL,
  last_inv_time DATETIME NULL,
  last_activity DATETIME NOT NULL,
  days_idle INT NOT NULL DEFAULT 0,
  status TINYINT(1) NOT NULL DEFAULT 1,
  detected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  remark VARCHAR(255) NULL,
  UNIQUE KEY uk_sku (sku),
  INDEX idx_last_activity (last_activity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

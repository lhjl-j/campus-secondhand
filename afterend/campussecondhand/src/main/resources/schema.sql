-- =============================================================
-- 校园二手交易平台 建表脚本（由实体类反推，可重复执行）
-- 由 spring.sql.init.mode=always 在启动时自动执行
-- 注意：condition 为保留字，建表与引用均需反引号
-- =============================================================

CREATE TABLE IF NOT EXISTS users (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username      VARCHAR(64)  NOT NULL,
  email         VARCHAR(128) DEFAULT NULL,
  password      VARCHAR(255) DEFAULT NULL,
  phone         VARCHAR(32)  DEFAULT NULL,
  avatar        VARCHAR(512) DEFAULT NULL,
  status        INT          DEFAULT 1,
  role          INT          DEFAULT 0,
  created_time  DATETIME     DEFAULT NULL,
  updated_time  DATETIME     DEFAULT NULL,
  deleted       INT          DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  KEY idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS products (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id         BIGINT UNSIGNED DEFAULT NULL,
  title           VARCHAR(255) DEFAULT NULL,
  description     TEXT,
  price           DECIMAL(10,2) DEFAULT NULL,
  original_price  DECIMAL(10,2) DEFAULT NULL,
  category        VARCHAR(64)  DEFAULT NULL,
  `condition`     VARCHAR(32)  DEFAULT NULL,
  images          TEXT,
  view_count      INT          DEFAULT 0,
  status          INT          DEFAULT 0,
  created_time    DATETIME     DEFAULT NULL,
  updated_time    DATETIME     DEFAULT NULL,
  sold_time       DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_no        VARCHAR(64)  DEFAULT NULL,
  buyer_id        BIGINT UNSIGNED DEFAULT NULL,
  seller_id       BIGINT UNSIGNED DEFAULT NULL,
  product_id      BIGINT UNSIGNED DEFAULT NULL,
  price           DECIMAL(10,2) DEFAULT NULL,
  status          INT          DEFAULT NULL,
  payment_method  VARCHAR(32)  DEFAULT NULL,
  transaction_id  VARCHAR(128) DEFAULT NULL,
  created_time    DATETIME     DEFAULT NULL,
  updated_time    DATETIME     DEFAULT NULL,
  paid_time       DATETIME     DEFAULT NULL,
  completed_time  DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_buyer (buyer_id),
  KEY idx_seller (seller_id),
  KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS categories (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name          VARCHAR(64)  DEFAULT NULL,
  description   VARCHAR(255) DEFAULT NULL,
  parent_id     BIGINT UNSIGNED DEFAULT NULL,
  icon          VARCHAR(128) DEFAULT NULL,
  sort_order    INT          DEFAULT NULL,
  status        INT          DEFAULT 1,
  created_time  DATETIME     DEFAULT NULL,
  updated_time  DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS favorites (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id       BIGINT UNSIGNED DEFAULT NULL,
  product_id    BIGINT UNSIGNED DEFAULT NULL,
  created_time  DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS messages (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  sender_id     BIGINT UNSIGNED DEFAULT NULL,
  receiver_id   BIGINT UNSIGNED DEFAULT NULL,
  product_id    BIGINT UNSIGNED DEFAULT NULL,
  content       TEXT,
  is_read       INT          DEFAULT 0,
  created_time  DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_receiver (receiver_id),
  KEY idx_sender (sender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

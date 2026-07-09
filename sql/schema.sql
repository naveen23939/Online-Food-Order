-- =====================================================================
-- Online Food Order Processing System - Database Schema
-- Single shared MySQL database, one table "owned" per microservice
-- =====================================================================

CREATE DATABASE IF NOT EXISTS food_order_db;
USE food_order_db;

-- ---------------------------------------------------------------------
-- orders  (owned by Order Service)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name   VARCHAR(120)  NOT NULL,
    item            VARCHAR(255)  NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    status          ENUM('PLACED','PAYMENT_PROCESSING','KITCHEN_PREP',
                          'OUT_FOR_DELIVERY','DELIVERED','CANCELLED')
                    NOT NULL DEFAULT 'PLACED',
    process_instance_id VARCHAR(64) NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- payments  (owned by Payment Service)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    status          ENUM('SUCCESS','FAILED') NOT NULL,
    transaction_ref VARCHAR(64) NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- kitchen_tickets  (owned by Kitchen Service)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS kitchen_tickets (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT NOT NULL,
    item            VARCHAR(255) NOT NULL,
    status          ENUM('PREPARING','READY') NOT NULL DEFAULT 'PREPARING',
    prep_time_secs  INT NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kitchen_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- deliveries  (owned by Delivery Service)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS deliveries (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id        BIGINT NOT NULL,
    driver_name     VARCHAR(120) NOT NULL,
    status          ENUM('ASSIGNED','DELIVERED') NOT NULL DEFAULT 'ASSIGNED',
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delivered_at    TIMESTAMP NULL,
    CONSTRAINT fk_delivery_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

-- Helpful indexes for dashboard polling / lookups
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_kitchen_order_id ON kitchen_tickets(order_id);
CREATE INDEX idx_delivery_order_id ON deliveries(order_id);

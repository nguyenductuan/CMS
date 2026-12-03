-- Shipping recipient data is kept separately from the order header.
CREATE TABLE IF NOT EXISTS shipping_address (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id INT NOT NULL,
    receiver_name VARCHAR(150) NOT NULL,
    receiver_phone VARCHAR(30) NOT NULL,
    province VARCHAR(120) NULL,
    district VARCHAR(120) NULL,
    ward VARCHAR(120) NULL,
    address_detail VARCHAR(500) NOT NULL,
    full_address VARCHAR(800) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_shipping_address_order_id (order_id),
    CONSTRAINT fk_shipping_address_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
);

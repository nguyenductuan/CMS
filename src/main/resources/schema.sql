CREATE TABLE IF NOT EXISTS user_shipping_addresses (
    id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    receiver_name VARCHAR(150),
    receiver_phone VARCHAR(30),
    address VARCHAR(500) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_user_shipping_addresses_user_id (user_id)
);

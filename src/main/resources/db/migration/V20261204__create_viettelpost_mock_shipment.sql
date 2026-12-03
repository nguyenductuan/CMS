-- Persistent mock carrier state: shared by API instances and retained across restarts.
CREATE TABLE IF NOT EXISTS viettelpost_mock_shipment (
    order_number VARCHAR(40) NOT NULL,
    order_reference VARCHAR(64) NOT NULL,
    status INT NOT NULL,
    status_name VARCHAR(200) NOT NULL,
    receiver_name VARCHAR(150) NOT NULL,
    receiver_phone VARCHAR(30) NOT NULL,
    receiver_address VARCHAR(800) NOT NULL,
    cod_amount BIGINT NOT NULL DEFAULT 0,
    weight INT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (order_number),
    UNIQUE KEY uk_viettelpost_mock_order_reference (order_reference),
    KEY idx_viettelpost_mock_status (status)
);

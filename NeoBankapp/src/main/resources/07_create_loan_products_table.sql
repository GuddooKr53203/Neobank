CREATE TABLE IF NOT EXISTS loan_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL UNIQUE,
    min_amount DECIMAL(15,2) NOT NULL,
    max_amount DECIMAL(15,2) NOT NULL,
    annual_interest_rate DECIMAL(8,4) NOT NULL,
    allowed_tenures VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_loan_products_amount_range CHECK (min_amount > 0 AND max_amount > min_amount),
    CONSTRAINT chk_loan_products_interest CHECK (annual_interest_rate >= 0)
) ENGINE=InnoDB;

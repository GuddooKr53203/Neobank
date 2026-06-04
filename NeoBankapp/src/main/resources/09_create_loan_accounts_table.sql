CREATE TABLE IF NOT EXISTS loan_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    loan_application_id BIGINT NOT NULL UNIQUE,
    principal_amount DECIMAL(15,2) NOT NULL,
    annual_interest_rate DECIMAL(8,4) NOT NULL,
    tenure_months INT NOT NULL,
    emi_amount DECIMAL(15,2) NOT NULL,
    disbursed_at DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_accounts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_loan_accounts_application FOREIGN KEY (loan_application_id) REFERENCES loan_applications(id) ON DELETE RESTRICT,
    CONSTRAINT chk_loan_accounts_principal CHECK (principal_amount > 0),
    CONSTRAINT chk_loan_accounts_tenure CHECK (tenure_months > 0),
    CONSTRAINT chk_loan_accounts_emi CHECK (emi_amount > 0)
) ENGINE=InnoDB;

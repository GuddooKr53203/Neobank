CREATE TABLE IF NOT EXISTS loan_repayments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_account_id BIGINT NOT NULL,
    installment_no INT NOT NULL,
    due_date DATE NOT NULL,
    emi_amount DECIMAL(15,2) NOT NULL,
    principal_component DECIMAL(15,2) NOT NULL,
    interest_component DECIMAL(15,2) NOT NULL,
    payment_status ENUM('PENDING','PAID','OVERDUE') NOT NULL DEFAULT 'PENDING',
    paid_at TIMESTAMP NULL,
    CONSTRAINT fk_loan_repayments_account FOREIGN KEY (loan_account_id) REFERENCES loan_accounts(id) ON DELETE CASCADE,
    CONSTRAINT uk_loan_repayments_installment UNIQUE (loan_account_id, installment_no),
    CONSTRAINT chk_loan_repayments_installment_no CHECK (installment_no > 0),
    CONSTRAINT chk_loan_repayments_amounts CHECK (emi_amount >= 0 AND principal_component >= 0 AND interest_component >= 0)
) ENGINE=InnoDB;

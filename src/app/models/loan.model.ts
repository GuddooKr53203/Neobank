export type LoanApplicationStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type LoanRepaymentStatus = 'PENDING' | 'PAID' | 'OVERDUE';
export type LoanDecision = 'APPROVED' | 'REJECTED';

export interface LoanProductRequest {
  productName: string;
  minAmount: number;
  maxAmount: number;
  annualInterestRate: number;
  allowedTenures: number[];
}

export interface LoanProduct {
  id: number;
  productName: string;
  minAmount: number;
  maxAmount: number;
  annualInterestRate: number;
  allowedTenures: number[];
  createdAt: string;
}

export interface LoanApplyRequest {
  loanProductId: number;
  requestedAmount: number;
  requestedTenureMonths: number;
}

export interface LoanApplication {
  id: number;
  userId: number;
  loanProductId: number;
  loanProductName: string;
  requestedAmount: number;
  requestedTenureMonths: number;
  status: LoanApplicationStatus;
  adminRemarks: string | null;
  createdAt: string;
  decidedAt: string | null;
  loanAccountId: number | null;
}

export interface LoanAccount {
  id: number;
  loanApplicationId: number;
  principalAmount: number;
  annualInterestRate: number;
  tenureMonths: number;
  emiAmount: number;
  startDate: string;
  createdAt: string;
}

export interface LoanDecisionRequest {
  decision: LoanDecision;
  adminRemarks?: string;
}

export interface LoanRepayment {
  id: number;
  installmentNumber: number;
  dueDate: string;
  emiAmount: number;
  principalComponent: number;
  interestComponent: number;
  paymentStatus: LoanRepaymentStatus;
}

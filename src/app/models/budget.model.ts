export type BudgetCategory =
  | 'GROCERIES'
  | 'UTILITIES'
  | 'RENT'
  | 'ENTERTAINMENT'
  | 'TRANSFER'
  | 'OTHER';

export interface BudgetRequest {
  category: BudgetCategory;
  month: string; // YYYY-MM
  limitAmount: number;
}

export interface BudgetSummaryItem {
  category: BudgetCategory;
  limitAmount: number;
  spentAmount: number;
  remainingAmount: number;
  utilizationPercent: number;
}

export interface BudgetSummaryResponse {
  userId: number;
  month: string;
  items: BudgetSummaryItem[];
}
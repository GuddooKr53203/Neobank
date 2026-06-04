export type BillStatus = 'PENDING' | 'PAID' | 'OVERDUE';

export interface BillRequest {
  billerName: string;
  amount: number;
  dueDate: string; // yyyy-MM-dd
}

export interface BillResponse {
  id: number;
  billerName: string;
  amount: number;
  dueDate: string;
  status: BillStatus;
  remindMe: boolean;
}
import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export type BudgetItem = {
  category: string;
  limitAmount: number;
  spentAmount: number;
  remainingAmount: number;
  utilizationPercent: number;
};

export type BudgetRecord = {
  id: number;
  category: string;
  budgetMonth: string;
  limitAmount: number;
  spentAmount: number;
};

@Injectable({ providedIn: 'root' })
export class BudgetService {
  private baseUrl = `${environment.apiBaseUrl}/api/budgets`;

  constructor(private http: HttpClient) {}

  createBudget(payload: { category: string; month: string; limitAmount: number }): Observable<HttpResponse<any>> {
    return this.http.post<any>(this.baseUrl, payload, { observe: 'response' });
  }

  /** Fetch raw budget records (always works if budgets exist in DB). */
  getBudgets(month?: string): Observable<BudgetRecord[]> {
    const params = month ? `?month=${month}` : '';
    return this.http.get<BudgetRecord[]>(`${this.baseUrl}${params}`);
  }

  /** Fetch aggregated summary with spent amounts (depends on transaction data). */
  getBudgetSummary(month?: string): Observable<BudgetItem[]> {
    const params = month ? `?month=${month}` : '';
    return this.http
      .get<{ userId: number; month: string; items: BudgetItem[] }>(
        `${this.baseUrl}/summary${params}`
      )
      .pipe(map(resp => resp?.items ?? []));
  }
}
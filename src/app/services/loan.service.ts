import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import {
  LoanAccount,
  LoanApplication,
  LoanApplicationStatus,
  LoanApplyRequest,
  LoanDecisionRequest,
  LoanProduct,
  LoanProductRequest,
  LoanRepayment,
  LoanRepaymentStatus,
} from '../models/loan.model';

@Injectable({ providedIn: 'root' })
export class LoanService {
  private readonly baseUrl = `${environment.apiBaseUrl}/api/loans`;

  constructor(private readonly http: HttpClient) {}

  getLoanProducts(): Observable<LoanProduct[]> {
    return this.http.get<LoanProduct[]>(`${this.baseUrl}/products`);
  }

  createLoanProduct(payload: LoanProductRequest): Observable<LoanProduct> {
    return this.http.post<LoanProduct>(`${this.baseUrl}/products`, payload);
  }

  updateLoanProduct(loanProductId: number, payload: LoanProductRequest): Observable<LoanProduct> {
    return this.http.put<LoanProduct>(`${this.baseUrl}/products/${loanProductId}`, payload);
  }

  apply(payload: LoanApplyRequest): Observable<LoanApplication> {
    return this.http.post<LoanApplication>(`${this.baseUrl}/apply`, payload);
  }

  decide(loanApplicationId: number, payload: LoanDecisionRequest): Observable<LoanApplication> {
    return this.http.put<LoanApplication>(`${this.baseUrl}/${loanApplicationId}/decision`, payload);
  }

  getMyApplications(): Observable<LoanApplication[]> {
    return this.http.get<LoanApplication[]>(`${this.baseUrl}/applications/mine`);
  }

  getPendingApplications(): Observable<LoanApplication[]> {
    return this.http.get<LoanApplication[]>(`${this.baseUrl}/applications/pending`);
  }

  getAdminApplications(status?: LoanApplicationStatus): Observable<LoanApplication[]> {
    const query = status ? `?status=${status}` : '';
    return this.http.get<LoanApplication[]>(`${this.baseUrl}/admin/applications${query}`);
  }

  getMyLoanAccounts(): Observable<LoanAccount[]> {
    return this.http.get<LoanAccount[]>(`${this.baseUrl}/accounts/mine`);
  }

  getRepayments(loanAccountId: number,
                status?: LoanRepaymentStatus,
                page?: number,
                size?: number): Observable<LoanRepayment[]> {
    const search = new URLSearchParams();
    if (status) {
      search.set('status', status);
    }
    if (page !== undefined && page !== null) {
      search.set('page', String(page));
    }
    if (size !== undefined && size !== null) {
      search.set('size', String(size));
    }

    const query = search.toString();
    return this.http.get<LoanRepayment[]>(`${this.baseUrl}/${loanAccountId}/repayments${query ? `?${query}` : ''}`);
  }

  payRepayment(loanAccountId: number, repaymentId: number): Observable<LoanRepayment> {
    const url = `${this.baseUrl}/${loanAccountId}/repayments/${repaymentId}/pay`;
    return this.http.patch<LoanRepayment>(url, {}).pipe(
      catchError((err) => {
        if (err?.status === 404 || err?.status === 405) {
          return this.http.post<LoanRepayment>(url, {});
        }
        return throwError(() => err);
      })
    );
  }
}

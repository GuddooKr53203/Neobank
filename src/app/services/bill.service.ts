import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export type BillStatus = 'PENDING' | 'PAID' | 'OVERDUE';

export type BillResponse = {
  id: number;
  billerName: string;
  amount: number;
  dueDate: string; // yyyy-mm-dd
  status: BillStatus;
  remindMe?: boolean;
};

@Injectable({ providedIn: 'root' })
export class BillService {
  private readonly baseUrl = `${environment.apiBaseUrl}/api/bills`;

  constructor(private readonly http: HttpClient) {}

  createBill(payload: { billerName: string; amount: number; dueDate: string }): Observable<BillResponse> {
    return this.http.post<BillResponse>(this.baseUrl, payload);
  }

  getBills(): Observable<BillResponse[]> {
    return this.http.get<BillResponse[]>(this.baseUrl);
  }

  updateStatus(id: number, status: BillStatus): Observable<BillResponse> {
    return this.http.patch<BillResponse>(`${this.baseUrl}/${id}/status`, { status });
  }
}
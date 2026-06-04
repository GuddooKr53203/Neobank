import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RewardResponse } from '../models/reward.model';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class RewardService {
  private base = `${environment.apiBaseUrl}/api/rewards`;

  constructor(private http: HttpClient) {}

  getMyReward(): Observable<RewardResponse> {
    return this.http.get<RewardResponse>(`${this.base}/me`);
  }

  getByUser(userId: number): Observable<RewardResponse> {
    return this.http.get<RewardResponse>(`${this.base}/${userId}`);
  }
}
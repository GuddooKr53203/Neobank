import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { NavbarComponent } from '../navbar/navbar.component';
import { RewardService } from '../services/reward.service';
import { RewardResponse } from '../models/reward.model';

@Component({
  selector: 'app-rewards',
  standalone: true,
  imports: [CommonModule, NavbarComponent],
  templateUrl: './rewards.html',
  styleUrls: ['./rewards.css'],
})
export class Rewards implements OnInit {
  reward: RewardResponse | null = null;
  loading = false;
  error = '';

  constructor(private rewardService: RewardService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.rewardService.getMyReward().subscribe({
      next: (data) => this.reward = data,
      error: (err) => {
        this.error = err?.status === 401
          ? 'Session expired. Please log in again.'
          : 'Failed to load rewards.';
        this.loading = false;
      },
      complete: () => this.loading = false,
    });
  }
}

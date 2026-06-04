import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanApplication } from '../../models/loan.model';
import { LoanService } from '../../services/loan.service';

@Component({
  selector: 'app-loan-review-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent],
  templateUrl: './loan-review-admin.component.html',
  styleUrl: './loan-review-admin.component.css',
})
export class LoanReviewAdminComponent implements OnInit {
  applications: LoanApplication[] = [];
  remarksById: Record<number, string> = {};
  loading = false;
  error = '';

  constructor(private readonly loanService: LoanService) {}

  ngOnInit(): void {
    this.loadPending();
  }

  loadPending(): void {
    this.loading = true;
    this.error = '';

    this.loanService.getPendingApplications().subscribe({
      next: (apps) => {
        this.applications = apps;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.error = 'Failed to load pending applications.';
      },
    });
  }

  decide(id: number, decision: 'APPROVED' | 'REJECTED'): void {
    this.loanService
      .decide(id, {
        decision,
        adminRemarks: this.remarksById[id] || '',
      })
      .subscribe({
        next: () => this.loadPending(),
        error: (err) => (this.error = err?.error?.message || 'Decision update failed.'),
      });
  }
}

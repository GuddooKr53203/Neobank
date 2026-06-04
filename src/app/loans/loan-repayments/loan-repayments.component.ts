import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanRepayment } from '../../models/loan.model';
import { LoanService } from '../../services/loan.service';

@Component({
  selector: 'app-loan-repayments',
  standalone: true,
  imports: [CommonModule, NavbarComponent],
  templateUrl: './loan-repayments.component.html',
  styleUrl: './loan-repayments.component.css',
})
export class LoanRepaymentsComponent implements OnInit {
  loanAccountId = 0;
  repayments: LoanRepayment[] = [];
  loading = false;
  error = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly loanService: LoanService
  ) {}

  ngOnInit(): void {
    this.loanAccountId = Number(this.route.snapshot.paramMap.get('loanAccountId') || 0);
    if (!this.loanAccountId) {
      this.error = 'Invalid loan account id.';
      return;
    }
    this.loadRepayments();
  }

  loadRepayments(): void {
    this.loading = true;
    this.error = '';
    this.loanService.getRepayments(this.loanAccountId).subscribe({
      next: (data) => {
        this.repayments = data;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.message || 'Failed to load repayment schedule.';
      },
    });
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2,
    }).format(amount);
  }
}

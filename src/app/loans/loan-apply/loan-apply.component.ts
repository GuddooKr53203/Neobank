import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanService } from '../../services/loan.service';
import { LoanApplication, LoanProduct } from '../../models/loan.model';

@Component({
  selector: 'app-loan-apply',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, NavbarComponent],
  templateUrl: './loan-apply.component.html',
  styleUrl: './loan-apply.component.css',
})
export class LoanApplyComponent implements OnInit {
  products: LoanProduct[] = [];
  myApplications: LoanApplication[] = [];
  loading = false;
  submitting = false;
  error = '';
  success = '';

  readonly form;

  constructor(
    private readonly fb: FormBuilder,
    private readonly loanService: LoanService
  ) {
    this.form = this.fb.group({
      loanProductId: [null as number | null, [Validators.required]],
      requestedAmount: [null as number | null, [Validators.required, Validators.min(0.01)]],
      requestedTenureMonths: [null as number | null, [Validators.required, Validators.min(1)]],
    });
  }

  ngOnInit(): void {
    this.loadData();
  }

  get selectedProduct(): LoanProduct | undefined {
    const selected = this.form.controls.loanProductId.value;
    return this.products.find((p) => p.id === selected) ?? undefined;
  }

  loadData(): void {
    this.loading = true;
    this.error = '';

    this.loanService.getLoanProducts().subscribe({
      next: (products) => {
        this.products = products;
        this.loanService.getMyApplications().subscribe({
          next: (apps) => {
            this.myApplications = apps;
            this.loading = false;
          },
          error: () => {
            this.loading = false;
            this.error = 'Failed to load your loan applications.';
          },
        });
      },
      error: () => {
        this.loading = false;
        this.error = 'Failed to load loan products.';
      },
    });
  }

  onProductChange(): void {
    this.form.patchValue({ requestedTenureMonths: null });
  }

  submit(): void {
    this.success = '';
    this.error = '';

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = {
      loanProductId: Number(this.form.controls.loanProductId.value),
      requestedAmount: Number(this.form.controls.requestedAmount.value),
      requestedTenureMonths: Number(this.form.controls.requestedTenureMonths.value),
    };

    this.submitting = true;
    this.loanService.apply(payload).subscribe({
      next: () => {
        this.success = 'Loan application submitted successfully.';
        this.form.reset();
        this.submitting = false;
        this.loadData();
      },
      error: (err) => {
        this.submitting = false;
        this.error = err?.error?.message || 'Loan application failed.';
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

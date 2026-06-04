import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanService } from '../../services/loan.service';
import { LoanProduct } from '../../models/loan.model';

@Component({
  selector: 'app-loan-product-admin',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
  templateUrl: './loan-product-admin.component.html',
  styleUrl: './loan-product-admin.component.css',
})
export class LoanProductAdminComponent implements OnInit {
  products: LoanProduct[] = [];
  editingProductId: number | null = null;
  submitting = false;
  error = '';
  success = '';

  readonly form;

  constructor(private readonly fb: FormBuilder, private readonly loanService: LoanService) {
    this.form = this.fb.group({
      productName: ['', [Validators.required]],
      minAmount: [null as number | null, [Validators.required, Validators.min(0.01)]],
      maxAmount: [null as number | null, [Validators.required, Validators.min(0.01)]],
      annualInterestRate: [null as number | null, [Validators.required, Validators.min(0)]],
      allowedTenuresCsv: ['', [Validators.required]],
    });
  }

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.loanService.getLoanProducts().subscribe({
      next: (products) => (this.products = products),
      error: () => (this.error = 'Failed to load loan products.'),
    });
  }

  edit(product: LoanProduct): void {
    this.editingProductId = product.id;
    this.form.patchValue({
      productName: product.productName,
      minAmount: product.minAmount,
      maxAmount: product.maxAmount,
      annualInterestRate: product.annualInterestRate,
      allowedTenuresCsv: product.allowedTenures.join(','),
    });
  }

  resetForm(): void {
    this.editingProductId = null;
    this.form.reset();
  }

  submit(): void {
    this.error = '';
    this.success = '';

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = {
      productName: String(this.form.controls.productName.value || '').trim(),
      minAmount: Number(this.form.controls.minAmount.value),
      maxAmount: Number(this.form.controls.maxAmount.value),
      annualInterestRate: Number(this.form.controls.annualInterestRate.value),
      allowedTenures: String(this.form.controls.allowedTenuresCsv.value || '')
        .split(',')
        .map((x) => Number(x.trim()))
        .filter((x) => Number.isFinite(x) && x > 0),
    };

    this.submitting = true;
    const req$ = this.editingProductId
      ? this.loanService.updateLoanProduct(this.editingProductId, payload)
      : this.loanService.createLoanProduct(payload);

    req$.subscribe({
      next: () => {
        this.success = this.editingProductId ? 'Loan product updated.' : 'Loan product created.';
        this.submitting = false;
        this.resetForm();
        this.loadProducts();
      },
      error: (err) => {
        this.submitting = false;
        this.error = err?.error?.message || 'Unable to save loan product.';
      },
    });
  }
}

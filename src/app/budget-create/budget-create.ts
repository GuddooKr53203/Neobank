import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, Validators, AbstractControl, ValidationErrors, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { BudgetService } from '../services/budget.service';
import { NavbarComponent } from '../navbar/navbar.component';

function monthValidator(control: AbstractControl): ValidationErrors | null {
  const v = control.value;
  if (!v) return null;

  const s = String(v);
  const isYYYYMM = /^\d{4}-(0[1-9]|1[0-2])$/.test(s);
  const isISODate = /^\d{4}-\d{2}-\d{2}/.test(s);

  return (isYYYYMM || isISODate) ? null : { invalidMonth: true };
}

@Component({
  selector: 'app-budget-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, NavbarComponent, RouterLink],
  templateUrl: './budget-create.html',
  styleUrls: ['./budget-create.css']
})
export class BudgetCreateComponent {
  categories = ['GROCERIES', 'UTILITIES', 'RENT', 'ENTERTAINMENT', 'TRANSFER', 'OTHER'];

  form: FormGroup;

  submitting = false;
  serverFieldErrors: Record<string, string> = {};
  successMessage = '';

  constructor(private fb: FormBuilder, private budgetService: BudgetService, private router: Router) {
    this.form = this.fb.group({
      category: ['', [Validators.required]],
      budgetMonth: ['', [Validators.required, monthValidator]],
      limitAmount: [null, [Validators.required, Validators.min(0.01)]],
    });
  }

  get f() { return this.form.controls; }

  submit() {
    this.successMessage = '';
    this.serverFieldErrors = {};

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = {
      category: this.f['category'].value,
      month: this.normalizeMonth(this.f['budgetMonth'].value),
      limitAmount: Number(this.f['limitAmount'].value)
    };

    this.submitting = true;
    this.budgetService.createBudget(payload).subscribe({
      next: () => {
        this.successMessage = 'Budget created successfully. Redirecting...';
        this.form.reset();
        setTimeout(() => this.router.navigate(['/budgets/dashboard']), 1000);
      },
      error: (err) => {
        this.submitting = false;
        const status = err?.status;
        const body = err?.error;
        if (status === 409) {
          this.serverFieldErrors = { general: body?.message || 'Budget already exists for this category and month.' };
        } else if (status === 400) {
          if (body?.errors && typeof body.errors === 'object') {
            this.serverFieldErrors = body.errors;
          } else {
            this.serverFieldErrors = { general: body?.message || 'Invalid budget data.' };
          }
        } else if (body?.message) {
          this.serverFieldErrors = { general: body.message };
        } else {
          this.serverFieldErrors = { general: 'Failed to create budget.' };
        }
      },
      complete: () => this.submitting = false
    });
  }

  private normalizeMonth(v: string): string {
    if (/^\d{4}-\d{2}$/.test(v)) return v;
    if (/^\d{4}-\d{2}-\d{2}/.test(v)) return v.substring(0, 7);
    return v;
  }
}

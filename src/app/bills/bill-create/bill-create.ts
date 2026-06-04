import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl, ValidationErrors, FormGroup } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NavbarComponent } from '../../navbar/navbar.component';
import { BillService } from '../../services/bill.service';

function futureDateValidator(control: AbstractControl): ValidationErrors | null {
  const v = control.value;
  if (!v) return null;
  // expecting yyyy-mm-dd from <input type="date">
  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return { invalidDate: true };
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  d.setHours(0, 0, 0, 0);
  return d > today ? null : { notFuture: true };
}

@Component({
  selector: 'app-bill-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, NavbarComponent],
  templateUrl: './bill-create.html',
  styleUrls: ['./bill-create.css'],
})
export class BillCreate {
  form: FormGroup;

  submitting = false;
  successMessage = '';
  serverFieldErrors: Record<string, string> = {};

  constructor(
    private readonly fb: FormBuilder,
    private readonly billService: BillService,
    private readonly router: Router
  ) {
    this.form = this.fb.group({
      billerName: ['', [Validators.required, Validators.minLength(2)]],
      dueDate: ['', [Validators.required, futureDateValidator]],
      amount: [null, [Validators.required, Validators.min(0.01)]],
    });
  }

  get f() { return this.form.controls; }

  submit(): void {
    this.successMessage = '';
    this.serverFieldErrors = {};

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = {
      billerName: String(this.f['billerName'].value).trim(),
      dueDate: String(this.f['dueDate'].value),
      amount: Number(this.f['amount'].value),
    };

    this.submitting = true;
    this.billService.createBill(payload).subscribe({
      next: () => {
        this.successMessage = 'Bill created.';
        this.form.reset();
        // optionally navigate to list
        this.router.navigate(['/bills']);
      },
      error: (err) => {
        this.submitting = false;
        const body = err?.error;
        if (err?.status === 409) {
          this.serverFieldErrors = { general: body?.message ?? 'Duplicate bill for this month.' };
        } else if (body?.errors && typeof body.errors === 'object') {
          this.serverFieldErrors = body.errors;
        } else if (body?.message) {
          this.serverFieldErrors = { general: body.message };
        } else {
          this.serverFieldErrors = { general: 'Failed to create bill.' };
        }
      },
      complete: () => this.submitting = false,
    });
  }
}

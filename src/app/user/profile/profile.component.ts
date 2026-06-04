import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { NavbarComponent } from '../../navbar/navbar.component';

type UserRole = 'ADMIN' | 'CUSTOMER';

interface Profile {
  fullName: string;
  email: string;
  role: UserRole;
}

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {
  private api = 'http://localhost:8080/api/users/me';

  role: UserRole | '' = '';
  loading = false;
  success = '';
  error = '';

  form;

  constructor(private fb: FormBuilder, private http: HttpClient, private cdr: ChangeDetectorRef) {
    this.form = this.fb.nonNullable.group({
      fullName: ['', [Validators.required, Validators.minLength(2)]],
      email: [''],
      role: ['']
    });
  }

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.success = '';
    this.error = '';

    this.http.get<Profile>(this.api).subscribe({
      next: (res) => {
        this.role = res.role;
        this.form.patchValue({
          fullName: res.fullName,
          email: res.email,
          role: res.role
        });
        this.cdr.detectChanges(); // Render profile form immediately
      },
      error: (err) => {
        this.error = err?.error?.message || 'Failed to load profile';
        this.cdr.detectChanges(); // Render error immediately
      }
    });
  }

  save(): void {
    if (this.form.invalid) return;

    this.loading = true;
    this.success = '';
    this.error = '';

    const v = this.form.getRawValue();
    const fullName = v.fullName.trim();

    if (!fullName) {
      this.loading = false;
      this.error = 'Full name is required';
      return;
    }

    this.http.put(this.api, { fullName }).subscribe({
      next: () => {
        this.loading = false;
        this.success = 'Profile updated successfully';
        this.cdr.detectChanges(); // Render success message immediately
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.message || `Failed to update profile (${err?.status || 'unknown'})`;
        this.cdr.detectChanges(); // Render error immediately
      }
    });
  }
}

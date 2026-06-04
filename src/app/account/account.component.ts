import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NavbarComponent } from '../navbar/navbar.component';
import { AuthService } from '../services/auth.service';
import { AccountBalanceService } from '../services/account-balance.service';
import { AccountData, AccountType, CreateAccountData, UserApiService } from '../services/user-api.service';

type AccountFormDetails = {
  fullName: string;
  gender: string;
  dob: string;
  mobile: string;
  email: string;
  aadhaar: string;
  pan: string;
  addressLine1: string;
  city: string;
  state: string;
  pincode: string;
  nomineeName: string;
  nomineeRelation: string;
};

@Component({
  selector: 'app-account',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
  templateUrl: './account.component.html',
  styleUrl: './account.component.css',
})
export class AccountComponent implements OnInit {
  loading = false;
  creating = false;
  submitted = false;
  error = '';
  success = '';

  accounts: AccountData[] = [];
  selectedAccount: AccountData | null = null;

  // stores extra form info keyed by account id
  accountDetailsMap: Record<number, AccountFormDetails> = {};
  selectedDetails: AccountFormDetails | null = null;

  readonly accountTypeOptions: Array<{ value: AccountType; label: string; description: string }> = [
    {
      value: 'SAVING',
      label: 'Saving Account',
      description: 'Best for daily savings with easy access and secure balance tracking.',
    },
    {
      value: 'CURRENT',
      label: 'Current Account',
      description: 'Best for frequent transactions and business-oriented operations.',
    },
  ];

  readonly form;
  private readonly detailsStorageKeyPrefix = 'nb360_account_details_';

  constructor(private readonly fb: FormBuilder, private readonly userApi: UserApiService, private readonly authService: AuthService, private readonly balanceService: AccountBalanceService, private readonly cdr: ChangeDetectorRef) {
    this.form = this.fb.nonNullable.group({
      accountType: ['SAVING' as AccountType, [Validators.required]],
      fullName:    ['', [Validators.required, Validators.minLength(3)]],
      gender:      ['', [Validators.required]],
      dob:         ['', [Validators.required]],
      mobile:      ['', [Validators.required, Validators.pattern(/^[6-9]\d{9}$/)]],
      email:       ['', [Validators.required, Validators.email]],
      aadhaar:     ['', [Validators.required, Validators.pattern(/^\d{12}$/)]],
      pan:         ['', [Validators.required, Validators.pattern(/^[A-Z]{5}[0-9]{4}[A-Z]$/)]],
      addressLine1: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(120)]],
      city:         ['', [Validators.required, Validators.minLength(2), Validators.maxLength(60)]],
      state:        ['', [Validators.required, Validators.minLength(2), Validators.maxLength(60)]],
      pincode:      ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
      nomineeName:  ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
      nomineeRelation: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(40)]],
    });
  }

  ngOnInit(): void {
    this.loadPersistedAccountDetails();
    this.loadAccounts();
    // Pre-fill email from session
    const sessionEmail = this.authService.getUserEmail();
    if (sessionEmail) {
      this.form.get('email')?.setValue(sessionEmail);
      this.form.get('email')?.disable();
    }
    // Pre-fill fullName from profile API
    this.userApi.getProfile().subscribe({
      next: (profile) => {
        this.form.get('fullName')?.setValue(profile.fullName);
        this.form.get('fullName')?.disable();
        this.cdr.detectChanges(); // Render profile form immediately
      }
    });
  }

  loadAccounts(): void {
    this.loading = true;
    this.error = '';
    this.userApi.getMyAccounts().subscribe({
      next: (data) => {
        this.accounts = data;
        this.loading = false;
        this.cdr.detectChanges(); // Render account list immediately
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.error = this.resolveAccountApiError(err, 'list');
        this.cdr.detectChanges(); // Render error immediately
      },
    });
  }

  createAccount(): void {
    this.submitted = true;
    if (this.form.invalid) return;

    const selectedType = this.form.getRawValue().accountType;
    const hasSameType = this.accounts.some((account) => account.accountType === selectedType);
    if (hasSameType) {
      this.error = 'No more than 1 SAVING or 1 CURRENT account can be created.';
      this.success = '';
      this.cdr.detectChanges(); // Render duplicate-type validation immediately
      return;
    }

    this.creating = true;
    this.error = '';
    this.success = '';

    const payload: CreateAccountData = this.form.getRawValue();
    this.userApi.createAccount(payload).subscribe({
      next: (created) => {
        this.creating = false;
        this.success = `Account created successfully (${created.accountNumber})`;
        const raw = this.form.getRawValue();
        this.accountDetailsMap[created.id] = {
          fullName: raw.fullName,
          gender: raw.gender,
          dob:      raw.dob,
          mobile:   raw.mobile,
          email:    raw.email,
          aadhaar:  raw.aadhaar,
          pan:      raw.pan,
          addressLine1: raw.addressLine1,
          city: raw.city,
          state: raw.state,
          pincode: raw.pincode,
          nomineeName: raw.nomineeName,
          nomineeRelation: raw.nomineeRelation,
        };
        this.persistAccountDetails();
        this.accounts = [created, ...this.accounts];
        this.selectedAccount = created;
        this.selectedDetails = this.accountDetailsMap[created.id];
        this.cdr.detectChanges(); // Render account creation success immediately
        
        // Notify all components about account creation
        this.balanceService.notifyAccountCreated(created);
      },
      error: (err: HttpErrorResponse) => {
        this.creating = false;
        this.error = this.resolveAccountApiError(err, 'create');
        this.cdr.detectChanges(); // Render error immediately
      },
    });
  }

  viewAccount(id: number): void {
    this.error = '';
    this.success = '';

    this.userApi.getAccountById(id).subscribe({
      next: (account) => {
        this.selectedAccount = account;
        this.selectedDetails = this.accountDetailsMap[account.id] ?? null;
        this.cdr.detectChanges(); // Render account details immediately
      },
      error: (err: HttpErrorResponse) => {
        this.error = this.resolveAccountApiError(err, 'view');
        this.cdr.detectChanges(); // Render error immediately
      },
    });
  }

  get selectedTypeDescription(): string {
    const selected = this.form.getRawValue().accountType;
    return this.accountTypeOptions.find((x) => x.value === selected)?.description || '';
  }

  hasError(controlName: string, errorName: string): boolean {
    const control = this.form.get(controlName);
    return !!control && control.hasError(errorName) && (control.touched || this.submitted);
  }

  displayType(type: AccountType): string {
    return type === 'SAVING' ? 'Saving Account' : 'Current Account';
  }

  private getDetailsStorageKey(): string {
    const email = this.authService.getUserEmail() || 'guest';
    return `${this.detailsStorageKeyPrefix}${email}`;
  }

  private loadPersistedAccountDetails(): void {
    if (typeof window === 'undefined') {
      return;
    }

    try {
      const raw = sessionStorage.getItem(this.getDetailsStorageKey());
      this.accountDetailsMap = raw ? (JSON.parse(raw) as Record<number, AccountFormDetails>) : {};
    } catch {
      this.accountDetailsMap = {};
    }
  }

  private persistAccountDetails(): void {
    if (typeof window === 'undefined') {
      return;
    }

    sessionStorage.setItem(this.getDetailsStorageKey(), JSON.stringify(this.accountDetailsMap));
  }

  private resolveAccountApiError(err: HttpErrorResponse, operation: 'create' | 'list' | 'view'): string {
    if (err.status === 0) return 'Network error: backend is not reachable.';
    if (err.status === 401) return 'Unauthorized. Please login again.';

    if (err.status === 409) {
      return (err.error?.message as string) || 'You already have this account type. Only one Saving and one Current account are allowed.';
    }

    if (err.status === 403) {
      if (operation === 'view') return 'Forbidden: You do not own this account.';
      if (operation === 'create') return 'Forbidden: Account creation is denied for this session.';
      return 'Forbidden: You do not have permission to access accounts.';
    }

    if (err.status === 404) return 'Account not found.';
    if (err.status === 400) return (err.error?.message as string) || 'Invalid account data.';

    return (err.error?.message as string) || 'Account operation failed.';
  }
}

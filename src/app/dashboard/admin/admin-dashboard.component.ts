import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit, OnDestroy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Router } from '@angular/router';
import { NavbarComponent } from '../../navbar/navbar.component';
import { AuthService } from '../../services/auth.service';
import { AccountData, AccountType, UserApiService } from '../../services/user-api.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, RouterLink],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.css',
})
export class AdminDashboardComponent implements OnInit, OnDestroy {
  loading = false;
  error = '';

  allAccounts: AccountData[] = [];
  filteredAccounts: AccountData[] = [];
  
  // Filter options
  searchTerm = '';
  selectedAccountType: 'ALL' | AccountType = 'ALL';

  readonly accountTypeOptions: Array<{ value: 'ALL' | AccountType; label: string }> = [
    { value: 'ALL', label: 'All Types' },
    { value: 'SAVING', label: 'Saving' },
    { value: 'CURRENT', label: 'Current' },
  ];

  private destroy$ = new Subject<void>();

  constructor(
    private readonly userApi: UserApiService,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadAllAccounts();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadAllAccounts(): void {
    this.loading = true;
    this.error = '';
    this.userApi.getAllAccounts()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          this.allAccounts = data;
          this.applyFilters();
          this.loading = false;
          this.cdr.detectChanges(); // Render account list immediately
        },
        error: (err: HttpErrorResponse) => {
          this.loading = false;
          console.error('Failed to load accounts:', err);
          if (err.status === 0) {
            this.error = 'Network error: Backend is not reachable. Make sure the server is running on port 8080.';
          } else if (err.status === 401) {
            this.error = 'Unauthorized. Please login again.';
            this.authService.logout();
            this.router.navigate(['/login']);
          } else if (err.status === 403) {
            this.error = 'Forbidden: You do not have admin access.';
          } else if (err.status === 404) {
            this.error = 'Endpoint not found. Ensure backend is updated.';
          } else {
            this.error = err.error?.message || 'Failed to load accounts. Please try again.';
          }
          this.cdr.detectChanges(); // Render error immediately
        },
      });
  }

  /**
   * Apply search and filter to accounts
   */
  applyFilters(): void {
    let filtered = this.allAccounts;

    // Filter by account type
    if (this.selectedAccountType !== 'ALL') {
      filtered = filtered.filter((acc) => acc.accountType === this.selectedAccountType);
    }

    // Filter by search term (account number or email if available)
    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter((acc) =>
        acc.accountNumber.toLowerCase().includes(term)
      );
    }

    this.filteredAccounts = filtered;
    this.cdr.detectChanges(); // Render filtered results immediately
  }

  onSearchChange(): void {
    this.applyFilters();
  }

  onTypeFilterChange(): void {
    this.applyFilters();
  }

  getAccountTypeLabel(type: AccountType): string {
    return type === 'SAVING' ? 'Saving Account' : 'Current Account';
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2,
    }).format(amount);
  }


}

import { AfterViewInit, Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { finalize, timeout } from 'rxjs/operators';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanRepayment, LoanRepaymentStatus } from '../../models/loan.model';
import { LoanService } from '../../services/loan.service';

@Component({
  selector: 'app-repayment-schedule',
  standalone: true,
  imports: [CommonModule, RouterLink, NavbarComponent, MatTableModule, MatPaginatorModule, MatSortModule],
  templateUrl: './repayment-schedule.component.html',
  styleUrl: './repayment-schedule.component.css',
})
export class RepaymentScheduleComponent implements OnInit, AfterViewInit {
  loanAccountId = 0;
  loading = false;
  actionLoading = false;
  error = '';
  statusFilter: 'ALL' | LoanRepaymentStatus = 'ALL';

  readonly displayedColumns = ['installmentNumber', 'dueDate', 'emiAmount', 'principalComponent', 'interestComponent', 'paymentStatus', 'actions'];
  readonly dataSource = new MatTableDataSource<LoanRepayment>([]);

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly loanService: LoanService
  ) {}

  ngOnInit(): void {
    this.loanAccountId = Number(this.route.snapshot.paramMap.get('loanAccountId') || 0);
    if (this.loanAccountId > 0) {
      this.loadSchedule();
    } else {
      this.error = 'Invalid loan account id.';
    }
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
    this.dataSource.sortingDataAccessor = (item, property) => {
      if (property === 'dueDate') {
        return new Date(item.dueDate).getTime();
      }
      if (property === 'paymentStatus') {
        return item.paymentStatus;
      }
      if (['installmentNumber', 'emiAmount', 'principalComponent', 'interestComponent'].includes(property)) {
        return Number((item as never as Record<string, unknown>)[property]);
      }
      return String((item as never as Record<string, unknown>)[property] ?? '');
    };
  }

  onStatusFilterChange(value: string): void {
    this.statusFilter = value as 'ALL' | LoanRepaymentStatus;
    this.loadSchedule();
  }

  loadSchedule(): void {
    if (!this.loanAccountId) {
      return;
    }

    this.loading = true;
    this.error = '';

    this.loanService
      .getRepayments(this.loanAccountId, this.statusFilter === 'ALL' ? undefined : this.statusFilter)
      .pipe(
        timeout(15000),
        finalize(() => {
          this.loading = false;
        })
      )
      .subscribe({
        next: (rows) => {
          this.dataSource.data = this.coerceRows(rows);
        },
        error: (err) => {
          this.error = this.resolveLoadError(err);
        },
      });
  }

  markAsPaid(row: LoanRepayment): void {
    if (row.paymentStatus === 'PAID' || this.actionLoading) {
      return;
    }

    this.actionLoading = true;
    this.error = '';

    this.loanService.payRepayment(this.loanAccountId, row.id).subscribe({
      next: (updated) => {
        this.actionLoading = false;
        this.dataSource.data = this.dataSource.data.map((x) => (x.id === updated.id ? updated : x));
      },
      error: (err) => {
        this.actionLoading = false;
        this.error = err?.error?.message || 'Failed to update repayment status.';
      },
    });
  }

  statusClass(status: LoanRepaymentStatus): string {
    if (status === 'PAID') {
      return 'status-paid';
    }
    if (status === 'OVERDUE') {
      return 'status-overdue';
    }
    return 'status-pending';
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2,
    }).format(amount);
  }

  private resolveLoadError(err: unknown): string {
    const genericErr = err as Error;
    const httpErr = err as HttpErrorResponse;

    if (genericErr?.name === 'TimeoutError') {
      return 'Repayment API timed out. Ensure backend is running on port 8080 and try again.';
    }

    if (httpErr?.status === 0) {
      return 'Backend is not reachable. Start Spring Boot server and retry.';
    }

    if (httpErr?.status === 401) {
      return 'Session expired. Please login again.';
    }

    if (httpErr?.status === 403) {
      return 'You are not allowed to view this loan account schedule.';
    }

    if (httpErr?.status === 404) {
      return 'Loan account not found.';
    }

    return httpErr?.error?.message || 'Failed to load repayment schedule.';
  }

  private coerceRows(payload: unknown): LoanRepayment[] {
    if (Array.isArray(payload)) {
      return payload as LoanRepayment[];
    }

    const wrapped = payload as { content?: LoanRepayment[]; items?: LoanRepayment[] } | null;
    if (wrapped?.content && Array.isArray(wrapped.content)) {
      return wrapped.content;
    }
    if (wrapped?.items && Array.isArray(wrapped.items)) {
      return wrapped.items;
    }

    return [];
  }
}

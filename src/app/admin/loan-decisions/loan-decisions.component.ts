import { AfterViewInit, Component, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { forkJoin } from 'rxjs';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanDecision } from '../../models/loan.model';
import { LoanService } from '../../services/loan.service';
import { UserApiService } from '../../services/user-api.service';

type DecisionRow = {
  id: number;
  userId: number;
  applicantName: string;
  loanProductName: string;
  requestedAmount: number;
  requestedTenureMonths: number;
  createdAt: string;
};

@Component({
  selector: 'app-loan-decisions',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, MatTableModule, MatPaginatorModule, MatSortModule],
  templateUrl: './loan-decisions.component.html',
  styleUrl: './loan-decisions.component.css',
})
export class LoanDecisionsComponent implements AfterViewInit {
  loading = false;
  submitting = false;
  error = '';

  readonly displayedColumns = ['applicantName', 'loanProductName', 'requestedAmount', 'requestedTenureMonths', 'createdAt', 'actions'];
  readonly dataSource = new MatTableDataSource<DecisionRow>([]);

  modalOpen = false;
  selectedDecision: LoanDecision = 'APPROVED';
  selectedRow: DecisionRow | null = null;
  remarks = '';

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(
    private readonly loanService: LoanService,
    private readonly userApiService: UserApiService
  ) {
    this.loadPendingApplications();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
    this.dataSource.sortingDataAccessor = (item, property) => {
      if (property === 'createdAt') {
        return new Date(item.createdAt).getTime();
      }
      if (property === 'requestedAmount' || property === 'requestedTenureMonths') {
        return Number(item[property]);
      }
      return (item as never as Record<string, unknown>)[property] as string | number;
    };
  }

  loadPendingApplications(): void {
    this.loading = true;
    this.error = '';

    forkJoin({
      applications: this.loanService.getAdminApplications('PENDING'),
      users: this.userApiService.getAllUsers(),
    }).subscribe({
      next: ({ applications, users }) => {
        const userMap = new Map(users.map((u) => [u.id, u.fullName]));
        const rows: DecisionRow[] = applications.map((app) => ({
          id: app.id,
          userId: app.userId,
          applicantName: userMap.get(app.userId) || `User #${app.userId}`,
          loanProductName: app.loanProductName,
          requestedAmount: app.requestedAmount,
          requestedTenureMonths: app.requestedTenureMonths,
          createdAt: app.createdAt,
        }));

        this.dataSource.data = rows;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.message || 'Failed to load pending loan applications.';
      },
    });
  }

  openDecisionModal(row: DecisionRow, decision: LoanDecision): void {
    this.selectedRow = row;
    this.selectedDecision = decision;
    this.remarks = '';
    this.modalOpen = true;
  }

  closeDecisionModal(): void {
    if (this.submitting) {
      return;
    }
    this.modalOpen = false;
    this.selectedRow = null;
    this.remarks = '';
  }

  submitDecision(): void {
    if (!this.selectedRow) {
      return;
    }

    this.submitting = true;
    this.error = '';

    const row = this.selectedRow;
    const previousRows = [...this.dataSource.data];

    // optimistic UI update
    this.dataSource.data = this.dataSource.data.filter((x) => x.id !== row.id);

    this.loanService
      .decide(row.id, {
        decision: this.selectedDecision,
        adminRemarks: this.remarks.trim() || undefined,
      })
      .subscribe({
        next: () => {
          this.submitting = false;
          this.closeDecisionModal();
        },
        error: (err) => {
          this.submitting = false;
          this.dataSource.data = previousRows;
          this.error = err?.error?.message || 'Failed to submit decision.';
          this.closeDecisionModal();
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

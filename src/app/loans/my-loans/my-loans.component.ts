import { AfterViewInit, Component, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { forkJoin } from 'rxjs';
import { NavbarComponent } from '../../navbar/navbar.component';
import { LoanService } from '../../services/loan.service';

type LoanAccountRow = {
  id: number;
  loanApplicationId: number;
  productName: string;
  principalAmount: number;
  emiAmount: number;
  tenureMonths: number;
  disbursementDate: string;
};

@Component({
  selector: 'app-my-loans',
  standalone: true,
  imports: [CommonModule, RouterLink, NavbarComponent, MatTableModule, MatPaginatorModule, MatSortModule],
  templateUrl: './my-loans.component.html',
  styleUrl: './my-loans.component.css',
})
export class MyLoansComponent implements AfterViewInit {
  loading = false;
  error = '';

  readonly displayedColumns = ['id', 'productName', 'principalAmount', 'emiAmount', 'tenureMonths', 'disbursementDate'];
  readonly dataSource = new MatTableDataSource<LoanAccountRow>([]);

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(
    private readonly loanService: LoanService,
    private readonly router: Router
  ) {
    this.loadData();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
    this.dataSource.sortingDataAccessor = (item, property) => {
      if (property === 'principalAmount' || property === 'emiAmount' || property === 'tenureMonths' || property === 'id') {
        return Number(item[property as keyof LoanAccountRow]);
      }
      if (property === 'disbursementDate') {
        return new Date(item.disbursementDate).getTime();
      }
      return String(item[property as keyof LoanAccountRow] ?? '');
    };
  }

  loadData(): void {
    this.loading = true;
    this.error = '';

    forkJoin({
      accounts: this.loanService.getMyLoanAccounts(),
      applications: this.loanService.getMyApplications(),
    }).subscribe({
      next: ({ accounts, applications }) => {
        const productByApplicationId = new Map(applications.map((app) => [app.id, app.loanProductName]));
        this.dataSource.data = accounts.map((account) => ({
          id: account.id,
          loanApplicationId: account.loanApplicationId,
          productName: productByApplicationId.get(account.loanApplicationId) || `Application #${account.loanApplicationId}`,
          principalAmount: account.principalAmount,
          emiAmount: account.emiAmount,
          tenureMonths: account.tenureMonths,
          disbursementDate: account.startDate,
        }));
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.message || 'Failed to load active loan accounts.';
      },
    });
  }

  openSchedule(row: LoanAccountRow): void {
    this.router.navigate(['/loans/repayment-schedule', row.id]);
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2,
    }).format(amount);
  }
}

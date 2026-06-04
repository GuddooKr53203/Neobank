import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Chart } from 'chart.js/auto';
import { BudgetService, BudgetItem } from '../../services/budget.service';
import { NavbarComponent } from '../../navbar/navbar.component';

type BudgetRow = BudgetItem;

@Component({
  selector: 'app-budget-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, NavbarComponent],
  templateUrl: './budget-dashboard.html',
  styleUrls: ['./budget-dashboard.css'],
})
export class BudgetDashboard implements OnInit {
  rows: BudgetRow[] = [];
  chart: Chart | null = null;
  loading = false;
  error = '';
  selectedMonth: string = '';

  constructor(private budgetService: BudgetService) {}

  ngOnInit(): void {
    const now = new Date();
    this.selectedMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    const month = this.selectedMonth || undefined;

    // Primary: load raw budgets (simple, reliable)
    this.budgetService.getBudgets(month).subscribe({
      next: (records) => {
        console.log('[Dashboard] raw budgets for month=' + month + ':', records);
        if (records && records.length > 0) {
          this.applyRecords(records, month);
        } else if (month) {
          // Month filter returned empty — try without filter to see ALL budgets
          console.log('[Dashboard] no budgets for ' + month + ', loading all...');
          this.budgetService.getBudgets().subscribe({
            next: (allRecords) => {
              console.log('[Dashboard] all budgets:', allRecords);
              if (allRecords && allRecords.length > 0) {
                this.applyRecords(allRecords, undefined);
              } else {
                this.rows = [];
                this.loading = false;
              }
            },
            error: (e) => {
              console.error('[Dashboard] all budgets error:', e);
              this.rows = [];
              this.loading = false;
            },
          });
        } else {
          this.rows = [];
          this.loading = false;
        }
      },
      error: (err) => {
        console.error('[Dashboard] budget list error:', err);
        this.error = err?.error?.message || err?.message || 'Failed to load budgets.';
        this.loading = false;
      },
    });
  }

  private applyRecords(records: any[], month?: string): void {
    this.rows = records.map((r: any) => ({
      category: r.category,
      limitAmount: r.limitAmount,
      spentAmount: r.spentAmount || 0,
      remainingAmount: r.limitAmount - (r.spentAmount || 0),
      utilizationPercent: r.limitAmount > 0 ? Math.round(((r.spentAmount || 0) / r.limitAmount) * 100) : 0,
    }));
    this.loading = false;
    setTimeout(() => this.renderChart(), 0);
  }

  onMonthChange(): void {
    this.load();
  }

  totalLimit(): number { return this.rows.reduce((s, r) => s + (r.limitAmount || 0), 0); }
  totalSpent(): number { return this.rows.reduce((s, r) => s + (r.spentAmount || 0), 0); }

  categoryIcon(cat: string): string {
    const icons: Record<string, string> = {
      GROCERIES: '🛒', UTILITIES: '⚡', RENT: '🏠',
      ENTERTAINMENT: '🎬', TRANSFER: '💸', OTHER: '📦',
    };
    return icons[cat] || '📦';
  }

  utilizationPct(r: BudgetRow): number {
    if (!r.limitAmount) return 0;
    return Math.round((r.spentAmount / r.limitAmount) * 100);
  }

  barClass(r: BudgetRow): string {
    const pct = this.utilizationPct(r);
    if (pct < 75) return 'green';
    if (pct < 100) return 'amber';
    return 'red';
  }

  cappedWidthPct(r: BudgetRow): number {
    return Math.min(this.utilizationPct(r), 100);
  }

  private renderChart(): void {
    const labels = this.rows.map(r => r.category);
    const spent = this.rows.map(r => r.spentAmount);
    const limits = this.rows.map(r => r.limitAmount);

    if (this.chart) this.chart.destroy();

    const canvas = document.getElementById('budgetChart') as HTMLCanvasElement | null;
    if (!canvas) return;

    this.chart = new Chart(canvas, {
      type: 'doughnut',
      data: {
        labels,
        datasets: [
          { label: 'Spent', data: spent },
          { label: 'Limit', data: limits }
        ]
      }
    });
  }
}

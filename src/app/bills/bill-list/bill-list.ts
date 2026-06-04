import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { NavbarComponent } from '../../navbar/navbar.component';
import { BillService, BillResponse, BillStatus } from '../../services/bill.service';

@Component({
  selector: 'app-bill-list',
  standalone: true,
  imports: [CommonModule, RouterLink, NavbarComponent],
  templateUrl: './bill-list.html',
  styleUrls: ['./bill-list.css'],
})
export class BillList implements OnInit {
  bills: BillResponse[] = [];
  loading = false;
  error = '';

  constructor(private readonly billService: BillService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.billService.getBills().subscribe({
      next: (data) => this.bills = data ?? [],
      error: (err) => {
        this.error = err?.status === 401
          ? 'Session expired. Please log in again.'
          : 'Failed to load bills.';
        this.loading = false;
      },
      complete: () => this.loading = false,
    });
  }

  setStatus(b: BillResponse, status: BillStatus): void {
    this.billService.updateStatus(b.id, status).subscribe({
      next: (updated) => {
        this.bills = this.bills.map(x => x.id === updated.id ? updated : x);
      },
      error: (err) => {
        this.error =
          err?.status === 400 ? 'Invalid status transition.' :
          err?.status === 403 ? 'Not allowed.' :
          'Failed to update bill status.';
      }
    });
  }

  badgeClass(b: BillResponse): string {
    if (b.status === 'PAID') return 'badge paid';
    if (b.status === 'OVERDUE') return 'badge overdue';
    if (b.remindMe) return 'badge remind';
    return 'badge pending';
  }
}

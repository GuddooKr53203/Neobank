import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Subject, interval, takeUntil } from 'rxjs';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css'],
})
export class NavbarComponent implements OnInit, OnDestroy {
  isLoggedIn = false;
  userEmail: string | null = null;
  dashboardLink = '/dashboard/customer';
  menuOpen = false;
  private destroy$ = new Subject<void>();

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.updateLoginStatus();
    interval(500)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.updateLoginStatus();
        this.cdr.detectChanges();
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private updateLoginStatus(): void {
    this.isLoggedIn = this.authService.isLoggedIn();
    this.userEmail = this.authService.getUserEmail();
    this.dashboardLink = this.authService.getDashboardRoute();
  }

  onLogout(): void {
    this.authService.logout();
    this.updateLoginStatus();
    this.cdr.detectChanges();
    this.router.navigate(['/login']);
  }
}

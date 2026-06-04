import { Routes } from '@angular/router';
import { RegisterComponent } from './auth/register/register.component';
import { LoginComponent } from './auth/login/login.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { authGuard } from './auth/auth.guard';
import { LandingComponent } from './landing/landing.component';
import { ProfileComponent } from './user/profile/profile.component';
import { roleGuard } from './guards/role.guard';
import { AdminDashboardComponent } from './dashboard/admin/admin-dashboard.component';
import { CustomerDashboardComponent } from './dashboard/customer/customer-dashboard.component';
import { AccountComponent } from './account/account.component';
import { TransactionComponent } from './transaction/transaction.component';
import { BudgetCreateComponent } from './budget-create/budget-create';
import { BudgetDashboard } from './budget/budget-dashboard/budget-dashboard';
import { Rewards } from './rewards/rewards';
import { BillList } from './bills/bill-list/bill-list';
import { BillCreate } from './bills/bill-create/bill-create';
import { LoanApplyComponent } from './loans/loan-apply/loan-apply.component';
import { LoanProductAdminComponent } from './loans/loan-product-admin/loan-product-admin.component';
import { LoanRepaymentsComponent } from './loans/loan-repayments/loan-repayments.component';
import { LoanDecisionsComponent } from './admin/loan-decisions/loan-decisions.component';
import { MyLoansComponent } from './loans/my-loans/my-loans.component';
import { RepaymentScheduleComponent } from './loans/repayment-schedule/repayment-schedule.component';

export const routes: Routes = [
	{ path: '', pathMatch: 'full', redirectTo: 'landing' },
	{ path: 'landing', component: LandingComponent },
	{ path: 'register', component: RegisterComponent },
	{ path: 'login', component: LoginComponent },
	{ path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
	{ path: 'dashboard/admin', component: AdminDashboardComponent, canActivate: [authGuard, roleGuard], data: { roles: ['ADMIN'] } },
	{ path: 'dashboard/customer', component: CustomerDashboardComponent, canActivate: [authGuard, roleGuard], data: { roles: ['CUSTOMER', 'ADMIN'] } },
	{ path: 'accounts', component: AccountComponent, canActivate: [authGuard] },
	{ path: 'transactions', component: TransactionComponent, canActivate: [authGuard] },
	{ path: 'profile', component: ProfileComponent, canActivate: [authGuard] },
	{ path: 'budgets/create', component: BudgetCreateComponent, canActivate: [authGuard] },
	{ path: 'budgets/dashboard', component: BudgetDashboard, canActivate: [authGuard] },
	{ path: 'budget', component: BudgetDashboard, canActivate: [authGuard] },
	{ path: 'bills', component: BillList, canActivate: [authGuard] },
	{ path: 'bills/create', component: BillCreate, canActivate: [authGuard] },
	{ path: 'loans/apply', component: LoanApplyComponent, canActivate: [authGuard, roleGuard], data: { roles: ['CUSTOMER'] } },
	{ path: 'loans/my-loans', component: MyLoansComponent, canActivate: [authGuard, roleGuard], data: { roles: ['CUSTOMER', 'ADMIN'] } },
	{ path: 'loans/products', component: LoanProductAdminComponent, canActivate: [authGuard, roleGuard], data: { roles: ['ADMIN'] } },
	{ path: 'admin/loans', component: LoanProductAdminComponent, canActivate: [authGuard, roleGuard], data: { roles: ['ADMIN'] } },
	{ path: 'admin/loan-decisions', component: LoanDecisionsComponent, canActivate: [authGuard, roleGuard], data: { roles: ['ADMIN'] } },
	{ path: 'loans/review', component: LoanDecisionsComponent, canActivate: [authGuard, roleGuard], data: { roles: ['ADMIN'] } },
	{ path: 'loans/repayment-schedule/:loanAccountId', component: RepaymentScheduleComponent, canActivate: [authGuard, roleGuard], data: { roles: ['CUSTOMER', 'ADMIN'] } },
	{ path: 'loans/accounts/:loanAccountId/repayments', component: RepaymentScheduleComponent, canActivate: [authGuard, roleGuard], data: { roles: ['CUSTOMER', 'ADMIN'] } },
	{ path: 'loans/repayments-legacy/:loanAccountId', component: LoanRepaymentsComponent, canActivate: [authGuard, roleGuard], data: { roles: ['CUSTOMER', 'ADMIN'] } },
	{ path: 'rewards', component: Rewards, canActivate: [authGuard] },
	{ path: '**', redirectTo: 'landing' },
];

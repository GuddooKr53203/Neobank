import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { LoanProductAdminComponent } from './loan-product-admin.component';
import { LoanService } from '../../services/loan.service';

describe('LoanProductAdminComponent', () => {
  let component: LoanProductAdminComponent;
  let fixture: ComponentFixture<LoanProductAdminComponent>;

  const loanServiceMock = {
    getLoanProducts: () => of([]),
    createLoanProduct: () =>
      of({
        id: 1,
        productName: 'Home Loan',
        minAmount: 100000,
        maxAmount: 5000000,
        annualInterestRate: 8.5,
        allowedTenures: [12, 24],
        createdAt: new Date().toISOString(),
      }),
    updateLoanProduct: () =>
      of({
        id: 1,
        productName: 'Home Loan',
        minAmount: 100000,
        maxAmount: 5000000,
        annualInterestRate: 8.5,
        allowedTenures: [12, 24],
        createdAt: new Date().toISOString(),
      }),
  } as unknown as LoanService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoanProductAdminComponent],
      providers: [{ provide: LoanService, useValue: loanServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(LoanProductAdminComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

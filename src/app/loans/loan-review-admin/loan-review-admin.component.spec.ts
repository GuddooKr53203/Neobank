import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { LoanReviewAdminComponent } from './loan-review-admin.component';
import { LoanService } from '../../services/loan.service';

describe('LoanReviewAdminComponent', () => {
  let component: LoanReviewAdminComponent;
  let fixture: ComponentFixture<LoanReviewAdminComponent>;

  const loanServiceMock = {
    getPendingApplications: () => of([]),
    decide: () =>
      of({
        id: 1,
        userId: 1,
        loanProductId: 1,
        loanProductName: 'Test',
        requestedAmount: 10000,
        requestedTenureMonths: 12,
        status: 'APPROVED',
        adminRemarks: null,
        createdAt: new Date().toISOString(),
        decidedAt: new Date().toISOString(),
        loanAccountId: 3,
      }),
  } as unknown as LoanService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoanReviewAdminComponent],
      providers: [{ provide: LoanService, useValue: loanServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(LoanReviewAdminComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { LoanApplyComponent } from './loan-apply.component';
import { LoanService } from '../../services/loan.service';

describe('LoanApplyComponent', () => {
  let component: LoanApplyComponent;
  let fixture: ComponentFixture<LoanApplyComponent>;

  const loanServiceMock = {
    getLoanProducts: () => of([]),
    getMyApplications: () => of([]),
    apply: () =>
      of({
        id: 1,
        userId: 1,
        loanProductId: 1,
        loanProductName: 'Test',
        requestedAmount: 10000,
        requestedTenureMonths: 12,
        status: 'PENDING',
        adminRemarks: null,
        createdAt: new Date().toISOString(),
        decidedAt: null,
        loanAccountId: null,
      }),
  } as unknown as LoanService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoanApplyComponent],
  providers: [{ provide: LoanService, useValue: loanServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(LoanApplyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { LoanRepaymentsComponent } from './loan-repayments.component';
import { LoanService } from '../../services/loan.service';

describe('LoanRepaymentsComponent', () => {
  let component: LoanRepaymentsComponent;
  let fixture: ComponentFixture<LoanRepaymentsComponent>;

  const loanServiceMock = {
    getRepayments: () => of([]),
  } as Partial<LoanService>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoanRepaymentsComponent],
      providers: [
        { provide: LoanService, useValue: loanServiceMock },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => '1' } } },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoanRepaymentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

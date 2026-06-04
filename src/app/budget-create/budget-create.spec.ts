import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BudgetCreateComponent } from './budget-create';

describe('BudgetCreate', () => {
  let component: BudgetCreateComponent;
  let fixture: ComponentFixture<BudgetCreateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BudgetCreateComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BudgetCreateComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { TestBed } from '@angular/core/testing';

import { UnpaidMonthService } from './unpaid-month.service';

describe('UnpaidMonthService', () => {
  let service: UnpaidMonthService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UnpaidMonthService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

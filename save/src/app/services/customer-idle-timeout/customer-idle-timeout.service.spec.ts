import { TestBed } from '@angular/core/testing';

import { CustomerIdleTimeoutService } from './customer-idle-timeout.service';

describe('CustomerIdleTimeoutService', () => {
  let service: CustomerIdleTimeoutService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CustomerIdleTimeoutService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

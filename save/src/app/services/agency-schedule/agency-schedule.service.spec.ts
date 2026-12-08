import { TestBed } from '@angular/core/testing';

import { AgencyScheduleService } from './agency-schedule.service';

describe('AgencyScheduleService', () => {
  let service: AgencyScheduleService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AgencyScheduleService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

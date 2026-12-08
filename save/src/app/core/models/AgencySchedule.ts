import { Time } from "@angular/common";

export interface AgencySchedule {
  id?: number;
  publicId?: string;
  date: Date | null;
  startTime: Time | null;
  endTime: Time | null;
}

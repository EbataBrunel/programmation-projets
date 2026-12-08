import { ReportType } from "../enum/ReportType";

export interface Report {
  id?: number;

  publicId?: string;

  reportType: ReportType | null;

  summary: string;

  date: string;

  createdAt?: string;

  userId: number;

  userLastName?: string;

  userFirstName?: string;
}

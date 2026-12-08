import { LoanRequestStatus } from "../enum/LoanRequestStatus";

export interface LoanRequest {

  id?: number;

  publicId?: string;

  customerId: number;

  customerLastName?: string;

  customerFirstName?: string;

  amount: number | null;

  durationMonths: number;

  reason: string;

  startDate?: string | null;

  endDate?: string | null;

  monthlyPayment?: number | null;

  status?: LoanRequestStatus;

  finished?: boolean;

  createdAt?: string;

  processedAt?: string | null;

  adminPublicId?: string | null;

  adminLastName?: string | null;

  adminFirstName?: string | null;

  adminComment?: string | null;

  interestRate?: number | null;

  totalAmount?: number | null;

  totalPayment?: number | null;

}

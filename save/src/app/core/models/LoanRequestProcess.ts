import { LoanRequestStatus } from "../enum/LoanRequestStatus";

export interface LoanRequestProcess {

  status: LoanRequestStatus | null;

  startDate?: string | null;

  endDate?: string | null;

  monthlyPayment?: number | null;

  adminComment?: string | null;

  interestRate: number | null;
}

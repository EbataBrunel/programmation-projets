export interface LoanPaymentCount {
  loanRequestId: number;
  loanRequestPublicId: string;
  customerLastName: string;
  customerFirstName: string;
  startDate: string;
  endDate: string;
  finished: boolean;
  paymentCount: number;
}

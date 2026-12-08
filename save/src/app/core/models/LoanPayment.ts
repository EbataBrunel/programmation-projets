export interface LoanPayment {
  id?: number;
  publicId?: string;
  loanRequestId: number;
  loanCustomerLastName?: string;
  loanCustomerFirstName?: string;
  amount: number | null;
  month: string | null;
  comment: string;
  createdAt?: string;
  paymentDate?: string;
  adminId?: number;
  adminLastName?: string;
  adminFirstName?: string;
}

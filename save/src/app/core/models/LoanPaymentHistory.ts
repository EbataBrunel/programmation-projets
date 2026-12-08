export interface LoanPaymentHistory {
  id: number;
  loanPaymentPublicId: string;
  operation: 'CREATE' | 'UPDATE' | 'DELETE';

  loanRequestIdBefore: number | null;
  loanRequestIdAfter: number | null;

  amountBefore: number | null;
  amountAfter: number | null;

  monthBefore: string | null;
  monthAfter: string | null;

  commentBefore: string | null;
  commentAfter: string | null;

  paymentDateBefore: string | null;
  paymentDateAfter: string | null;

  adminIdBefore: number | null;
  adminIdAfter: number | null;
  changedByAdminId: number | null;
  changedByAdminName: string | null;

  changedAt: string;
}

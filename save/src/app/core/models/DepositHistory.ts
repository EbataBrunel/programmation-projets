export interface DepositHistory {
  id: number;
  depositId: number;
  depositPublicId: string;
  operation: 'CREATE' | 'UPDATE' | 'DELETE';
  amountBefore: number | null;
  amountAfter: number | null;
  cardIdBefore: number | null;
  cardNumBefore: string | null;
  cardIdAfter: number | null;
  cardNumAfter: string | null;
  changedByUserId: number | null;
  changedByUserName: string | null;
  changedAt: string;
}

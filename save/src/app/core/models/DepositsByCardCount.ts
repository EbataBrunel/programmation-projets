export interface DepositsByCardCount {
  id: number;

  publicId: string;

  number: string;

  closed: boolean;

  finished: boolean;

  withdrawn: boolean;

  amount: number;

  amountTotal: number;

  authorizedTotal: number;

  withdrawnTotal: number;

  totalDeposit: number;
}

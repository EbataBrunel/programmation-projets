import { Deposit } from "./Deposit";

export interface Card {

  id?: number;

  publicId?: string;

  number?: string;

  maxDeposit?: number;

  maxSpaceRemove?: number;

  amount: number | null;

  firstDeposit: number | null;

  authorizedTotal?: number;

  amountTotal?: number;

  withdrawnTotal?: number;

  startDate?: Date;

  endDate?: Date;

  withdrawnDate?: Date;

  passageDate?: Date;

  closed?: boolean;

  finished?: boolean;

  withdrawn?: boolean;

  customerId: number;

  customerLastName?: string;

  customerFirstName?: string;

  userId?: number;

  userLastName?: string;

  userFirstName?: string;


  deposits?: Deposit[];

}

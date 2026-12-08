import { CashBoxType } from "../enum/CashBoxType";
import { CashBoxNature } from "../enum/CashBoxNature";

export interface CashBox{
  id?: number;

  publicId?: string;

  cashBoxType: CashBoxType|null;

  amount: number | null;

  cashBoxNature: CashBoxNature|null;

  comment?: string;

  createdAt?: Date;

  userId?: number;

  userName?: string;
}

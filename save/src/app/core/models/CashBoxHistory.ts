import { CashBoxNature } from "../enum/CashBoxNature";
import { CashBoxType } from "../enum/CashBoxType";

export interface CashBoxHistory {

  id: number;
  cashBoxId: number;
  cashBoxPublicId: string;
  operation : 'CREATE' | 'UPDATE' | 'DELETE';

  cashBoxTypeBefore: CashBoxType | null;
  cashBoxTypeAfter: CashBoxType | null;

  amountBefore: number | null;
  amountAfter: number | null;

  cashBoxNatureBefore: CashBoxNature | null;
  cashBoxNatureAfter: CashBoxNature | null;

  commentBefore: string | null;
  commentAfter: string | null;

  userIdBefore: number;
  userIdAfter: number;

  userNameBefore: string;
  userNameAfter: string;

  changedAt: string;

}

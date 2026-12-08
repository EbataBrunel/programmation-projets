import { WithdrawalCard } from "./WithdrawalCard";

export interface CustomerWithdrawal {
  customerId: number;
  customerName: string;
  totalAmount: number;
  cards: WithdrawalCard[];
}

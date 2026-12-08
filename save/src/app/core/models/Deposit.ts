import { Card } from "./Card";

export interface Deposit {

  id?: number;

  publicId?: string;

  cardId: number;

  cardNumber?: string;

  amount: number;

  createdAt?: Date;

  userId?: number;

  userLastName?: string;

  userFirstName?: string;

}

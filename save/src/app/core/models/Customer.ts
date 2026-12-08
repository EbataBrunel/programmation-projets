import { Person } from './Person';
import { Card } from './Card';

export interface Customer extends Person {
  enabled?: boolean;
  password?: string;
  userId: number;
  userLastName?: string;
  userFirstName?: string;
  adviseId: number;
  adviseLastName?: string;
  adviseFirstName?: string;
  cards: Card[];
}

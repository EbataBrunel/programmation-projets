import { Person } from "./Person";

export interface UserProfile extends Person{

  userId: number;

  userName: string;

  userEmail: string;

}

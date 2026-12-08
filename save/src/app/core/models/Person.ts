import { Gender } from '../enum/Gender';
import { Reason } from '../enum/Reason';

export interface Person {
  id?: number;
  publicId?: string;

  firstName?: string;
  lastName?: string;
  dateBirth?: string;

  gender?: Gender;

  phone?: string;
  address?: string;
  country?: string;
  city?: string;
  borough?: string;
  profession?: string;
  photo?: string;

  registrationDate?: string;
  reasonRemoval?: Reason;
}

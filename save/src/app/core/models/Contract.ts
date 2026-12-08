import { ContractStatus } from "../enum/ContractStatus";
import { ContractType } from "../enum/ContractType";

export interface Contract {

  id?: number;

  publicId?: string;

  userId: number;

  userLastName?: string;

  userFirstName?: string;

  startDate: string | null;

  endDate?: string | null;

  monthlySalary: number | null;

  contractType: ContractType | null;

  contractStatus?: ContractStatus | null;

  createdAt?: string;

  adminId?: number;

  adminLastName?: string;

  adminFirstName?: string;
}

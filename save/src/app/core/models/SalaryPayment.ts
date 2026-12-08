import { SalaryPaymentMethod } from "../enum/SalaryPaymentMethod";
import { SalaryPaymentStatus } from "../enum/SalaryPaymentStatus";

export interface SalaryPayment {
  publicId?: string;
  reference?: string;
  userId: number;
  userName?: string;
  adminId?: number;
  adminName?: string;
  salaryMonth: string | null;
  grossAmount: number | null;
  deduction: number | null;
  indemnity: number | null;
  netAmount?: number;
  paymentDate: string;
  status?: SalaryPaymentStatus;
  paymentMethod: SalaryPaymentMethod | null;
  description: string;
  notes: string;
  createdAt?: string;
  updatedAt?: string;
}

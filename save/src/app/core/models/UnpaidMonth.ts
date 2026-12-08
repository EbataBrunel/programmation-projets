export interface UnpaidMonth {
  id?: number;

  publicId?: string;

  userId: number;

  userLastName?: string;

  userFirstName?: string;

  month: string | null;

  reason: string;

  createdAt?: string;

  adminId?: number;

  adminLastName?: string;

  adminFirstName?: string;
}

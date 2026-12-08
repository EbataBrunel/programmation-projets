export interface Setting{
  publicId?: number;
  nameApp: string;
  nameDev: string;
  version: string;
  theme: string|null;
  bodyTheme: string|null;
  menuTheme: string|null;
  headTheme: string|null;
  footTheme: string|null;
  textColor: string|null;
  currency: string;
  address: string;
  email: string;
  phone: string;
  logo: string;
  width: number;
  height: number;
  maxDeposit: number;
  maxSpaceRemove: number;

}

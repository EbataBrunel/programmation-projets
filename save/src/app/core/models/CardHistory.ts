export interface CardHistory {
  revision: number;
  date: string;
  action: string;
  card: Record<string, unknown>;
}

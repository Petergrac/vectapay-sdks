import type { MoneyDto } from "./money";

export type DisputeStatus = "OPEN" | "RESOLVED";

export interface DisputeResponseDto {
  id: string;
  paymentId: string;
  paymentReference: string | null;
  provider: string;
  status: DisputeStatus;
  rawStatus: string;
  reason: string | null;
  amount: MoneyDto;
  evidenceDueAt: string | null;
  resolvedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PaginatedDisputesDto {
  items: DisputeResponseDto[];
  total: number;
  page: number;
  pageSize: number;
}

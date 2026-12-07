import type {
  DisputeResponseDto,
  DisputeStatus,
  PaginatedDisputesDto,
} from "@vectapay/contracts";
import { buildQueryString, type HttpClient } from "../core";

export interface ListDisputesParams {
  page?: number;
  pageSize?: number;
  status?: DisputeStatus;
}

export class DisputesResource {
  constructor(private readonly http: HttpClient) {}

  list(params: ListDisputesParams = {}): Promise<PaginatedDisputesDto> {
    return this.http.requestWithRetry(
      "GET",
      `/disputes${buildQueryString(params)}`,
    );
  }

  get(disputeId: string): Promise<DisputeResponseDto> {
    return this.http.requestWithRetry("GET", `/disputes/${disputeId}`);
  }
}

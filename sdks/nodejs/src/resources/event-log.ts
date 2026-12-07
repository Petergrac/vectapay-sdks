import type { PaginatedEventLogDto } from "@vectapay/contracts";
import { buildQueryString, type HttpClient } from "../core";

export interface ListEventLogParams {
  page?: number;
  pageSize?: number;
  eventType?: string;
}

export class EventLogResource {
  constructor(private readonly http: HttpClient) {}

  list(params: ListEventLogParams = {}): Promise<PaginatedEventLogDto> {
    return this.http.requestWithRetry(
      "GET",
      `/events${buildQueryString(params)}`,
    );
  }
}

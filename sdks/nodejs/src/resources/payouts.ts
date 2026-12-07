import { ProviderEnvironment } from "@vectapay/contracts";
import type {
  AccountBalanceResponseDto,
  B2CCommandId,
  BulkB2CPreviewResponseDto,
  BulkB2CResponseDto,
  PaginatedPayoutBatchesDto,
  PaginatedScheduledPayoutBatchesDto,
  PayoutBalanceHistoryDto,
  PayoutBatchDetailsDto,
  PayoutSummaryDto,
  ScheduledPayoutBatchActionResponseDto,
  ScheduledPayoutBatchDetailsDto,
  ScheduledPayoutBatchStatus,
  ScheduledSingleB2CResponseDto,
  TemporaryB2CCredentialsInput,
} from "@vectapay/contracts";
import { buildQueryString, type HttpClient } from "../core";
import { toDecimalUnitNumber, type MoneyInput } from "../money";

export { ProviderEnvironment };

export interface SendPayoutRequest {
  phone: string;
  amount: MoneyInput;
  commandId: B2CCommandId;
  remarks?: string;
  occasion?: string;
  providerAccountId?: string;
  idempotencyKey?: string;
  metadata?: Record<string, unknown>;
  temporaryCredentials?: TemporaryB2CCredentialsInput;
}

export interface BulkPayoutRequest {
  /** A CSV file with `phone_number`, `amount`, `remarks`, `occasion` columns. */
  file: Blob;
  filename?: string;
  commandId: B2CCommandId;
  providerAccountId: string;
  metadata?: Record<string, unknown>;
  temporaryCredentials?: TemporaryB2CCredentialsInput;
}

export interface BalanceQueryParams {
  providerAccountId?: string;
  temporaryCredentials?: TemporaryB2CCredentialsInput;
}

export interface ListBatchesParams {
  page?: number;
  limit?: number;
  providerAccountId?: string;
}

export interface ListScheduledBatchesParams extends ListBatchesParams {
  search?: string;
  status?: ScheduledPayoutBatchStatus;
}

export class PayoutsResource {
  constructor(private readonly http: HttpClient) {}

  send(
    environment: ProviderEnvironment,
    request: SendPayoutRequest,
  ): Promise<ScheduledSingleB2CResponseDto> {
    return this.http.requestWithRetry("POST", `/b2c/${environment}`, {
      phoneNumber: request.phone,
      amount: toDecimalUnitNumber(request.amount),
      commandId: request.commandId,
      remarks: request.remarks,
      occasion: request.occasion,
      providerAccountId: request.providerAccountId,
      idempotencyKey: request.idempotencyKey,
      requestMetadata: request.metadata,
      temporaryCredentials: request.temporaryCredentials,
    });
  }

  bulkPreview(
    environment: ProviderEnvironment,
    request: BulkPayoutRequest,
  ): Promise<BulkB2CPreviewResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/bulk-preview/${environment}`,
      this.buildBulkForm(request),
    );
  }

  bulk(
    environment: ProviderEnvironment,
    request: BulkPayoutRequest,
  ): Promise<BulkB2CResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/bulk/${environment}`,
      this.buildBulkForm(request),
    );
  }

  private buildBulkForm(request: BulkPayoutRequest): FormData {
    const form = new FormData();
    form.append("file", request.file, request.filename ?? "payouts.csv");
    form.append("commandId", request.commandId);
    form.append("providerAccountId", request.providerAccountId);
    if (request.metadata)
      form.append("requestMetadata", JSON.stringify(request.metadata));
    if (request.temporaryCredentials) {
      form.append(
        "temporaryCredentials",
        JSON.stringify(request.temporaryCredentials),
      );
    }
    return form;
  }

  getBalance(
    environment: ProviderEnvironment,
    params: BalanceQueryParams = {},
  ): Promise<AccountBalanceResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/balance/${environment}`,
      params,
    );
  }

  listBatches(
    params: ListBatchesParams = {},
  ): Promise<PaginatedPayoutBatchesDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/payouts/batches${buildQueryString(params)}`,
    );
  }

  getBatch(
    batchId: string,
    params: { page?: number; limit?: number } = {},
  ): Promise<PayoutBatchDetailsDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/payouts/batches/${batchId}/payments${buildQueryString(params)}`,
    );
  }

  retryFailedInBatch(batchId: string): Promise<{ success: boolean }> {
    return this.http.requestWithRetry(
      "POST",
      `/payments/payouts/batches/${batchId}/retry-failed`,
    );
  }

  retryPayout(paymentId: string): Promise<{ success: boolean }> {
    return this.http.requestWithRetry(
      "POST",
      `/payments/${paymentId}/retry-payout`,
    );
  }

  listScheduledBatches(
    params: ListScheduledBatchesParams = {},
  ): Promise<PaginatedScheduledPayoutBatchesDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/payouts/scheduled-batches${buildQueryString(params)}`,
    );
  }

  getScheduledBatch(
    batchId: string,
    params: { page?: number; limit?: number } = {},
  ): Promise<ScheduledPayoutBatchDetailsDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/payouts/scheduled-batches/${batchId}${buildQueryString(params)}`,
    );
  }

  cancelScheduledBatch(
    batchId: string,
  ): Promise<ScheduledPayoutBatchActionResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/scheduled-batches/${batchId}/cancel`,
    );
  }

  resendApproval(
    batchId: string,
  ): Promise<ScheduledPayoutBatchActionResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/scheduled-batches/${batchId}/resend-approval`,
    );
  }

  restoreScheduledBatch(
    batchId: string,
  ): Promise<ScheduledPayoutBatchActionResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/scheduled-batches/${batchId}/restore`,
    );
  }

  refreshRelease(
    batchId: string,
  ): Promise<ScheduledPayoutBatchActionResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/scheduled-batches/${batchId}/refresh-release`,
    );
  }

  executeScheduledBatchNow(
    batchId: string,
    confirmationText: string,
  ): Promise<ScheduledPayoutBatchActionResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/b2c/scheduled-batches/${batchId}/execute-now`,
      {
        confirmationText,
      },
    );
  }

  summary(): Promise<PayoutSummaryDto> {
    return this.http.requestWithRetry("GET", "/payments/payouts/summary");
  }

  balanceHistory(params: {
    providerAccountId: string;
    days?: number;
  }): Promise<PayoutBalanceHistoryDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/payouts/balance-history${buildQueryString(params)}`,
    );
  }
}

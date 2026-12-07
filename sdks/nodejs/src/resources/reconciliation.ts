import type {
  MerchantReconciliationSummaryDto,
  PaymentResponseDto,
  ReconciliationSummaryDto,
} from "@vectapay/contracts";
import type { HttpClient } from "../core";

export interface ReconcilePaymentRequest {
  matchedReference?: string;
  note?: string;
}

export class ReconciliationResource {
  constructor(private readonly http: HttpClient) {}

  summary(): Promise<ReconciliationSummaryDto> {
    return this.http.requestWithRetry(
      "GET",
      "/payments/reconciliation/summary",
    );
  }

  merchantSummary(): Promise<MerchantReconciliationSummaryDto> {
    return this.http.requestWithRetry(
      "GET",
      "/payments/reconciliation/merchant-summary",
    );
  }

  match(
    paymentId: string,
    request: ReconcilePaymentRequest = {},
  ): Promise<PaymentResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/payments/${paymentId}/reconciliation/match`,
      request,
    );
  }

  dispute(
    paymentId: string,
    request: ReconcilePaymentRequest = {},
  ): Promise<PaymentResponseDto> {
    return this.http.requestWithRetry(
      "POST",
      `/payments/${paymentId}/reconciliation/dispute`,
      request,
    );
  }
}

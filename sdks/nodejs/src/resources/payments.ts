import { PublicPaymentStatus } from "@vectapay/contracts";
import type {
  PaginatedPaymentsDto,
  PaymentDetailsResponse,
  PaymentResponseDto,
  PaymentStatusQueryResponseDto,
  PaymentSummaryDto,
} from "@vectapay/contracts";

// Re-exported as a value (not just a type) — @vectapay/contracts is a private workspace package,
// so this is the only way an external consumer can get the runtime enum to compare against.
export { PublicPaymentStatus };
import { buildQueryString, type HttpClient } from "../core";
import { toDecimalUnitNumber, type MoneyInput } from "../money";
import { iterateOffsetPages, type OffsetPage } from "../pagination";

export interface CollectPaymentCustomer {
  /** Kenyan mobile number (`254…`) — mobile-money push (M-Pesa STK / Airtel USSD). */
  phone?: string;
  /** Customer email — Paystack hosted checkout (card / bank / M-Pesa without Daraja). */
  email?: string;
}

export interface CollectPaymentRequest {
  /** One of `phone` (mobile money) or `email` (Paystack checkout) is required.
   * When both are set, `phone` wins and the charge goes over mobile money. */
  customer: CollectPaymentCustomer;
  amount: MoneyInput;
  /** Shown to the customer on the payment prompt and their statement — your order/invoice number. */
  reference: string;
  description: string;
  providerAccountId?: string;
  /** Where Paystack returns the customer's browser after a hosted checkout.
   * Only used for the `email` (card) path — ignored for mobile money. */
  returnUrl?: string;
  idempotencyKey?: string;
  metadata?: Record<string, unknown>;
}

export interface CollectPaymentResult {
  success: boolean;
  message: string;
  data: {
    merchantRequestId: string | null;
    checkoutRequestId: string | null;
    paymentId: string;
    status: PublicPaymentStatus;
    providerAccountUsed: { id: string; name: string; environment: string };
    /** Set for the Paystack hosted-checkout path — send the customer's browser here. */
    checkoutRedirectUrl?: string | null;
  };
}

export interface ListPaymentsParams {
  status?: PublicPaymentStatus;
  phoneNumber?: string;
  accountNumber?: string;
  providerAccountId?: string;
  startDate?: string;
  endDate?: string;
  minAmount?: number;
  maxAmount?: number;
  page?: number;
  limit?: number;
}

export interface PaymentStatusSnapshot {
  status: PublicPaymentStatus;
  receiptNumber?: string;
  createdAt: string;
  updatedAt: string;
}

export interface RefundPaymentRequest {
  /** Omit to refund the full remaining balance. */
  amount?: MoneyInput;
  reason?: string;
}

export class PaymentsResource {
  constructor(private readonly http: HttpClient) {}

  /** Collects a payment on either rail — `customer.phone` sends a mobile-money
   * prompt (M-Pesa STK / Airtel USSD), `customer.email` (no phone) opens a
   * Paystack hosted checkout and returns `checkoutRedirectUrl` to send the
   * customer's browser to. A successful response means the prompt was sent or
   * the checkout was created — not that the customer has paid. Listen for the
   * `payment.succeeded` webhook to confirm payment. */
  collect(request: CollectPaymentRequest): Promise<CollectPaymentResult> {
    if (!request.customer?.phone && !request.customer?.email) {
      throw new Error(
        "collect() requires customer.phone (mobile money) or customer.email (Paystack checkout)",
      );
    }
    return this.http.requestWithRetry("POST", "/payments/collect", {
      phone: request.customer.phone,
      email: request.customer.email,
      amount: toDecimalUnitNumber(request.amount),
      accountNumber: request.reference,
      description: request.description,
      returnUrl: request.returnUrl,
      providerAccountId: request.providerAccountId,
      idempotencyKey: request.idempotencyKey,
      requestMetadata: request.metadata,
    });
  }

  get(paymentId: string): Promise<PaymentDetailsResponse> {
    return this.http.requestWithRetry("GET", `/payments/${paymentId}`);
  }

  status(paymentId: string): Promise<PaymentStatusSnapshot> {
    return this.http.requestWithRetry("GET", `/payments/${paymentId}/status`);
  }

  /** Live status query by provider payment reference (STK checkout id, Paystack reference, Airtel transaction id). */
  statusByCheckoutRequestId(
    checkoutRequestId: string,
  ): Promise<PaymentStatusQueryResponseDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/status-query/${encodeURIComponent(checkoutRequestId)}`,
    );
  }

  list(params: ListPaymentsParams = {}): Promise<PaginatedPaymentsDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments${buildQueryString(params)}`,
    );
  }

  /** Iterates every payment matching `params`, fetching pages as needed. */
  listIterator(
    params: Omit<ListPaymentsParams, "page"> = {},
  ): AsyncGenerator<PaymentResponseDto> {
    return iterateOffsetPages<PaymentResponseDto>(
      (page) =>
        this.list({ ...params, page }) as unknown as Promise<
          OffsetPage<PaymentResponseDto>
        >,
    );
  }

  recent(): Promise<PaymentResponseDto[]> {
    return this.http.requestWithRetry("GET", "/payments/recent");
  }

  summary(): Promise<PaymentSummaryDto> {
    return this.http.requestWithRetry("GET", "/payments/summary");
  }

  refund(
    paymentId: string,
    request: RefundPaymentRequest = {},
  ): Promise<PaymentResponseDto> {
    return this.http.requestWithRetry("POST", `/payments/${paymentId}/refund`, {
      amount: request.amount ? toDecimalUnitNumber(request.amount) : undefined,
      reason: request.reason,
    });
  }

  retryWebhook(paymentId: string): Promise<{
    queued: boolean;
    message: string;
    paymentId?: string;
  }> {
    return this.http.requestWithRetry(
      "POST",
      `/payments/${paymentId}/retry-webhook`,
    );
  }

  webhookDeliveries(paymentId: string): Promise<unknown> {
    return this.http.requestWithRetry("GET", `/payments/${paymentId}/webhooks`);
  }
}

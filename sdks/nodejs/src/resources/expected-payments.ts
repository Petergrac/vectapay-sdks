import type {
  ExpectedPaymentDetailDto,
  ExpectedPaymentStatus,
  ExpectedPaymentSummaryDto,
  PaginatedExpectedPaymentsDto,
} from "@vectapay/contracts";
import { buildQueryString, type HttpClient } from "../core";
import { toDecimalUnitNumber, type MoneyInput } from "../money";

export interface CreateExpectedPaymentRequest {
  providerAccountId: string;
  /** The account number the customer will type in on M-Pesa — what an incoming Paybill/Till
   *  payment is matched against. */
  reference: string;
  amount: MoneyInput;
  description?: string;
  customerName?: string;
  customerPhone?: string;
}

export interface ListExpectedPaymentsParams {
  page?: number;
  limit?: number;
  status?: ExpectedPaymentStatus;
}

export interface UpdateExpectedPaymentRequest {
  amount: MoneyInput;
}

/** Orders and invoices a merchant pre-declares so an incoming Paybill/Till payment can be
 *  matched to them automatically — the dashboard calls these "Orders & invoices". */
export class ExpectedPaymentsResource {
  constructor(private readonly http: HttpClient) {}

  create(
    request: CreateExpectedPaymentRequest,
  ): Promise<ExpectedPaymentSummaryDto> {
    return this.http.requestWithRetry("POST", "/expected-payments", {
      providerAccountId: request.providerAccountId,
      reference: request.reference,
      amount: toDecimalUnitNumber(request.amount),
      description: request.description,
      customerName: request.customerName,
      customerPhone: request.customerPhone,
    });
  }

  list(
    params: ListExpectedPaymentsParams = {},
  ): Promise<PaginatedExpectedPaymentsDto> {
    return this.http.requestWithRetry(
      "GET",
      `/expected-payments${buildQueryString(params)}`,
    );
  }

  get(expectedPaymentId: string): Promise<ExpectedPaymentDetailDto> {
    return this.http.requestWithRetry(
      "GET",
      `/expected-payments/${expectedPaymentId}`,
    );
  }

  /** Corrects the amount on an order/invoice. Rejected once any payment has been linked to it. */
  update(
    expectedPaymentId: string,
    request: UpdateExpectedPaymentRequest,
  ): Promise<ExpectedPaymentDetailDto> {
    return this.http.requestWithRetry(
      "PATCH",
      `/expected-payments/${expectedPaymentId}`,
      { amount: toDecimalUnitNumber(request.amount) },
    );
  }

  /** Cancels an open order/invoice. Rejected if it's already settled or cancelled. */
  cancel(expectedPaymentId: string): Promise<void> {
    return this.http.requestWithRetry(
      "POST",
      `/expected-payments/${expectedPaymentId}/cancel`,
    );
  }
}

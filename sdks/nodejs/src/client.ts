import { HttpClient, type VectaPayClientConfig } from "./core";
import { AnalyticsResource } from "./resources/analytics";
import { DisputesResource } from "./resources/disputes";
import { EventLogResource } from "./resources/event-log";
import { ExpectedPaymentsResource } from "./resources/expected-payments";
import { PaymentsResource } from "./resources/payments";
import { PayoutsResource } from "./resources/payouts";
import { ReconciliationResource } from "./resources/reconciliation";
import { SubscriptionsResource } from "./resources/subscriptions";

/** The SDK's entry point — one client per API key. */
export class VectaPayClient {
  /** Collect, list, refund, and check the status of payments. */
  readonly payments: PaymentsResource;
  /** Send single or bulk payouts and track scheduled batches. */
  readonly payouts: PayoutsResource;
  /** Revenue, volume, and status-distribution reporting. */
  readonly analytics: AnalyticsResource;
  /** Match or dispute unreconciled C2B payments. */
  readonly reconciliation: ReconciliationResource;
  /** Read payment disputes (Paystack). */
  readonly disputes: DisputesResource;
  /** Read the account's event log. */
  readonly eventLog: EventLogResource;
  /** Pre-declare orders and invoices so an incoming Paybill/Till payment matches automatically. */
  readonly expectedPayments: ExpectedPaymentsResource;
  /** Charge a subscription's billing period — card (Paystack) or mobile money (STK). */
  readonly subscriptions: SubscriptionsResource;

  constructor(config: VectaPayClientConfig) {
    const http = new HttpClient(config);
    this.payments = new PaymentsResource(http);
    this.payouts = new PayoutsResource(http);
    this.analytics = new AnalyticsResource(http);
    this.reconciliation = new ReconciliationResource(http);
    this.disputes = new DisputesResource(http);
    this.eventLog = new EventLogResource(http);
    this.expectedPayments = new ExpectedPaymentsResource(http);
    this.subscriptions = new SubscriptionsResource(http);
  }
}

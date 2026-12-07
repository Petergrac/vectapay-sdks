package ke.co.vectapay.sdk;

import ke.co.vectapay.sdk.resources.AnalyticsResource;
import ke.co.vectapay.sdk.resources.DisputesResource;
import ke.co.vectapay.sdk.resources.EventLogResource;
import ke.co.vectapay.sdk.resources.ExpectedPaymentsResource;
import ke.co.vectapay.sdk.resources.PaymentsResource;
import ke.co.vectapay.sdk.resources.PayoutsResource;
import ke.co.vectapay.sdk.resources.ReconciliationResource;
import ke.co.vectapay.sdk.resources.SubscriptionsResource;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.VectaPayClientConfig;

/** The SDK's entry point — one client per API key. Build the config with {@link VectaPayClientConfig#builder()}. */
public final class VectaPayClient {
    private final HttpTransport http;

    /** Collect, list, refund, and check the status of payments. */
    public final PaymentsResource payments;

    /** Pre-declare orders and invoices so incoming Paybill/Till payments match automatically. */
    public final ExpectedPaymentsResource expectedPayments;

    /** Send single or bulk payouts and track scheduled batches. */
    public final PayoutsResource payouts;

    /** Revenue, volume, and status-distribution reporting. */
    public final AnalyticsResource analytics;

    /** Match or dispute unreconciled C2B payments. */
    public final ReconciliationResource reconciliation;

    /** Read payment disputes (Paystack). */
    public final DisputesResource disputes;

    /** Read the outbox event log. */
    public final EventLogResource eventLog;

    /** Recurring billing — plans, customer subscriptions, per-period charges. */
    public final SubscriptionsResource subscriptions;

    public VectaPayClient(VectaPayClientConfig config) {
        this.http = new HttpTransport(config);
        this.payments = new PaymentsResource(http);
        this.expectedPayments = new ExpectedPaymentsResource(http);
        this.payouts = new PayoutsResource(http);
        this.analytics = new AnalyticsResource(http);
        this.reconciliation = new ReconciliationResource(http);
        this.disputes = new DisputesResource(http);
        this.eventLog = new EventLogResource(http);
        this.subscriptions = new SubscriptionsResource(http);
    }
}

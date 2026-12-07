using VectaPay.Sdk.Resources;

namespace VectaPay.Sdk;

/// <summary>The SDK's entry point — one client per API key.</summary>
public sealed class VectaPayClient : IDisposable
{
    private readonly VectaPayHttpTransport _http;

    /// <summary>Collect, list, refund, and check the status of payments.</summary>
    public PaymentsResource Payments { get; }

    /// <summary>Pre-declare orders and invoices so incoming Paybill/Till payments match automatically.</summary>
    public ExpectedPaymentsResource ExpectedPayments { get; }

    /// <summary>Send single or bulk payouts and track scheduled batches.</summary>
    public PayoutsResource Payouts { get; }

    /// <summary>Revenue, volume, and status-distribution reporting.</summary>
    public AnalyticsResource Analytics { get; }

    /// <summary>Match or dispute unreconciled C2B payments.</summary>
    public ReconciliationResource Reconciliation { get; }

    /// <summary>Read payment disputes (Paystack).</summary>
    public DisputesResource Disputes { get; }

    /// <summary>Read the outbox event log.</summary>
    public EventLogResource EventLog { get; }

    /// <summary>Recurring billing — plans, customer subscriptions, per-period charges.</summary>
    public SubscriptionsResource Subscriptions { get; }

    public VectaPayClient(VectaPayClientConfig config)
    {
        _http = new VectaPayHttpTransport(config);
        Payments = new PaymentsResource(_http);
        ExpectedPayments = new ExpectedPaymentsResource(_http);
        Payouts = new PayoutsResource(_http);
        Analytics = new AnalyticsResource(_http);
        Reconciliation = new ReconciliationResource(_http);
        Disputes = new DisputesResource(_http);
        EventLog = new EventLogResource(_http);
        Subscriptions = new SubscriptionsResource(_http);
    }

    public void Dispose() => _http.Dispose();
}

package ke.co.vectapay.sdk.model;

/** Which environment a provider account operates in. */
public enum ProviderEnvironment {
    SANDBOX,
    PRODUCTION;

    public static ProviderEnvironment fromWire(String value) {
        return valueOf(value);
    }

    public String wireValue() {
        return name();
    }
}

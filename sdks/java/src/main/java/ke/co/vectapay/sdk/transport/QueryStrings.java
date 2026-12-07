package ke.co.vectapay.sdk.transport;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Builds a {@code ?a=1&b=2} query string from a parameter map, skipping {@code null} values. */
public final class QueryStrings {
    private QueryStrings() {
    }

    public static String build(Map<String, ?> params) {
        if (params == null || params.isEmpty()) return "";
        Map<String, Object> present = new LinkedHashMap<>();
        for (Map.Entry<String, ?> entry : params.entrySet()) {
            if (entry.getValue() != null) present.put(entry.getKey(), entry.getValue());
        }
        if (present.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("?");
        boolean first = true;
        for (Map.Entry<String, Object> entry : present.entrySet()) {
            if (!first) sb.append('&');
            first = false;
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            sb.append('=');
            sb.append(URLEncoder.encode(String.valueOf(entry.getValue()), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}

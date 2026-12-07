package ke.co.vectapay.sdk.json;

/**
 * A minimal recursive-descent JSON parser. Scoped to exactly the JSON this SDK needs to read
 * (API responses and webhook payloads) — not a general-purpose parser, but it does implement the
 * full JSON grammar (objects, arrays, strings with escapes, numbers, booleans, null).
 */
public final class JsonParser {
    private final String source;
    private int pos;

    private JsonParser(String source) {
        this.source = source;
        this.pos = 0;
    }

    public static JsonValue parse(String source) {
        JsonParser parser = new JsonParser(source);
        parser.skipWhitespace();
        JsonValue value = parser.parseValue();
        parser.skipWhitespace();
        if (parser.pos != source.length()) {
            throw new JsonParseException("Unexpected trailing content at position " + parser.pos);
        }
        return value;
    }

    private JsonValue parseValue() {
        if (pos >= source.length()) {
            throw new JsonParseException("Unexpected end of input");
        }
        char c = source.charAt(pos);
        return switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> new JsonString(parseString());
            case 't', 'f' -> parseBoolean();
            case 'n' -> parseNull();
            default -> {
                if (c == '-' || Character.isDigit(c)) {
                    yield parseNumber();
                }
                throw new JsonParseException("Unexpected character '" + c + "' at position " + pos);
            }
        };
    }

    private JsonObject parseObject() {
        expect('{');
        JsonObject object = new JsonObject();
        skipWhitespace();
        if (peek() == '}') {
            pos++;
            return object;
        }
        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw new JsonParseException("Expected string key at position " + pos);
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            JsonValue value = parseValue();
            object.put(key, value);
            skipWhitespace();
            char next = peek();
            if (next == ',') {
                pos++;
            } else if (next == '}') {
                pos++;
                break;
            } else {
                throw new JsonParseException("Expected ',' or '}' at position " + pos);
            }
        }
        return object;
    }

    private JsonArray parseArray() {
        expect('[');
        JsonArray array = new JsonArray();
        skipWhitespace();
        if (peek() == ']') {
            pos++;
            return array;
        }
        while (true) {
            skipWhitespace();
            array.add(parseValue());
            skipWhitespace();
            char next = peek();
            if (next == ',') {
                pos++;
            } else if (next == ']') {
                pos++;
                break;
            } else {
                throw new JsonParseException("Expected ',' or ']' at position " + pos);
            }
        }
        return array;
    }

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= source.length()) {
                throw new JsonParseException("Unterminated string");
            }
            char c = source.charAt(pos++);
            if (c == '"') {
                break;
            }
            if (c == '\\') {
                if (pos >= source.length()) {
                    throw new JsonParseException("Unterminated escape sequence");
                }
                char escape = source.charAt(pos++);
                switch (escape) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 > source.length()) {
                            throw new JsonParseException("Truncated unicode escape");
                        }
                        String hex = source.substring(pos, pos + 4);
                        sb.append((char) Integer.parseInt(hex, 16));
                        pos += 4;
                    }
                    default -> throw new JsonParseException("Invalid escape '\\" + escape + "'");
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private JsonNumber parseNumber() {
        int start = pos;
        if (peek() == '-') {
            pos++;
        }
        while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
            pos++;
        }
        if (pos < source.length() && source.charAt(pos) == '.') {
            pos++;
            while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
                pos++;
            }
        }
        if (pos < source.length() && (source.charAt(pos) == 'e' || source.charAt(pos) == 'E')) {
            pos++;
            if (pos < source.length() && (source.charAt(pos) == '+' || source.charAt(pos) == '-')) {
                pos++;
            }
            while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
                pos++;
            }
        }
        return new JsonNumber(source.substring(start, pos));
    }

    private JsonBoolean parseBoolean() {
        if (source.startsWith("true", pos)) {
            pos += 4;
            return JsonBoolean.TRUE;
        }
        if (source.startsWith("false", pos)) {
            pos += 5;
            return JsonBoolean.FALSE;
        }
        throw new JsonParseException("Invalid literal at position " + pos);
    }

    private JsonNull parseNull() {
        if (source.startsWith("null", pos)) {
            pos += 4;
            return JsonNull.INSTANCE;
        }
        throw new JsonParseException("Invalid literal at position " + pos);
    }

    private void skipWhitespace() {
        while (pos < source.length() && Character.isWhitespace(source.charAt(pos))) {
            pos++;
        }
    }

    private char peek() {
        if (pos >= source.length()) {
            throw new JsonParseException("Unexpected end of input");
        }
        return source.charAt(pos);
    }

    private void expect(char c) {
        if (pos >= source.length() || source.charAt(pos) != c) {
            throw new JsonParseException("Expected '" + c + "' at position " + pos);
        }
        pos++;
    }

    public static final class JsonParseException extends RuntimeException {
        public JsonParseException(String message) {
            super(message);
        }
    }
}

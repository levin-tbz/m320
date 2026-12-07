package service;

import model.Departure;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StationboardJsonParser {
    private static final DateTimeFormatter COMPACT_OFFSET_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ");
    public List<Departure> parseDepartures(String json) throws TransportApiException {
        Object parsed = new JsonReader(json).parse();
        Map<String, Object> root = asObject(parsed);
        if (root == null) {
            throw new TransportApiException("Unexpected API response format.");
        }
        List<Object> entries = asArray(root.get("stationboard"));
        if (entries == null) {
            return List.of();
        }
        List<Departure> departures = new ArrayList<>();
        for (Object item : entries) {
            Map<String, Object> entry = asObject(item);
            if (entry == null) {
                continue;
            }
            departures.add(mapDeparture(entry));
        }
        return departures;
    }

    private Departure mapDeparture(Map<String, Object> entry) {
        String category = asString(entry.get("category"), "").trim();
        String number = asString(entry.get("number"), "").trim();
        String combinedLine = (category + " " + number).trim();
        String rawName = asString(entry.get("name"), "").trim();
        String lineName = !combinedLine.isEmpty() ? combinedLine : (rawName.isEmpty() ? "?" : rawName);
        String destination = asString(entry.get("to"), "Unknown");

        Map<String, Object> stop = asObject(entry.get("stop"));
        String platform = "";
        OffsetDateTime scheduledDeparture = null;
        Integer delayMinutes = null;
        boolean cancelled = false;

        if (stop != null) {
            platform = asString(stop.get("platform"), "");
            if (platform.isEmpty()) {
                Map<String, Object> prognosis = asObject(stop.get("prognosis"));
                if (prognosis != null) {
                    platform = asString(prognosis.get("platform"), "");
                }
            }
            String departureText = asString(stop.get("departure"), null);
            Long departureTimestamp = asLong(stop.get("departureTimestamp"));
            scheduledDeparture = parseOffsetDateTime(departureText, departureTimestamp);
            delayMinutes = asInteger(stop.get("delay"));
            cancelled = asBoolean(stop.get("cancelled"));
        }

        return new Departure(
                lineName,
                category,
                destination,
                platform.isEmpty() ? "-" : platform,
                scheduledDeparture,
                delayMinutes,
                cancelled
        );
    }

    private OffsetDateTime parseOffsetDateTime(String text, Long timestampSeconds) {
        if (text != null && !text.isBlank()) {
            try {
                return OffsetDateTime.parse(text, COMPACT_OFFSET_FORMAT);
            } catch (DateTimeParseException ignored) {
            }
            try {
                return OffsetDateTime.parse(text);
            } catch (DateTimeParseException ignored) {
            }
        }
        if (timestampSeconds != null) {
            return Instant.ofEpochSecond(timestampSeconds)
                    .atZone(ZoneId.systemDefault())
                    .toOffsetDateTime();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asObject(Object value) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<Object> asArray(Object value) {
        if (value instanceof List<?> list) {
            return (List<Object>) list;
        }
        return null;
    }

    private String asString(Object value, String fallback) {
        if (value instanceof String text) {
            return text;
        }
        return fallback;
    }

    private Integer asInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }

    private Long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return null;
    }

    private boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        return false;
    }

    private static class JsonReader {
        private final String input;
        private int position;

        JsonReader(String input) {
            this.input = input == null ? "" : input;
            this.position = 0;
        }

        Object parse() throws TransportApiException {
            skipWhitespace();
            Object value = readValue();
            skipWhitespace();
            if (position != input.length()) {
                throw new TransportApiException("Unexpected trailing characters in JSON response.");
            }
            return value;
        }

        private Object readValue() throws TransportApiException {
            skipWhitespace();
            if (position >= input.length()) {
                throw new TransportApiException("Unexpected end of JSON response.");
            }
            char c = input.charAt(position);
            return switch (c) {
                case '{' -> readObject();
                case '[' -> readArray();
                case '"' -> readString();
                case 't', 'f' -> readBoolean();
                case 'n' -> readNull();
                default -> {
                    if (c == '-' || (c >= '0' && c <= '9')) {
                        yield readNumber();
                    }
                    throw new TransportApiException("Unexpected JSON character at position " + position + ".");
                }
            };
        }

        private Map<String, Object> readObject() throws TransportApiException {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                position++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = readString();
                skipWhitespace();
                expect(':');
                Object value = readValue();
                map.put(key, value);
                skipWhitespace();
                if (peek('}')) {
                    position++;
                    return map;
                }
                expect(',');
            }
        }

        private List<Object> readArray() throws TransportApiException {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                position++;
                return list;
            }
            while (true) {
                list.add(readValue());
                skipWhitespace();
                if (peek(']')) {
                    position++;
                    return list;
                }
                expect(',');
            }
        }

        private String readString() throws TransportApiException {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (position < input.length()) {
                char c = input.charAt(position++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (position >= input.length()) {
                        throw new TransportApiException("Unterminated escape sequence in JSON string.");
                    }
                    char escaped = input.charAt(position++);
                    switch (escaped) {
                        case '"', '\\', '/' -> sb.append(escaped);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> sb.append(readUnicodeEscape());
                        default -> throw new TransportApiException("Invalid escape sequence in JSON string.");
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new TransportApiException("Unterminated JSON string.");
        }

        private char readUnicodeEscape() throws TransportApiException {
            if (position + 4 > input.length()) {
                throw new TransportApiException("Incomplete unicode escape in JSON string.");
            }
            String hex = input.substring(position, position + 4);
            position += 4;
            try {
                return (char) Integer.parseInt(hex, 16);
            } catch (NumberFormatException e) {
                throw new TransportApiException("Invalid unicode escape in JSON string.", e);
            }
        }

        private Number readNumber() throws TransportApiException {
            int start = position;
            if (peek('-')) {
                position++;
            }
            while (position < input.length() && Character.isDigit(input.charAt(position))) {
                position++;
            }
            boolean isFloat = false;
            if (peek('.')) {
                isFloat = true;
                position++;
                while (position < input.length() && Character.isDigit(input.charAt(position))) {
                    position++;
                }
            }
            if (peek('e') || peek('E')) {
                isFloat = true;
                position++;
                if (peek('+') || peek('-')) {
                    position++;
                }
                while (position < input.length() && Character.isDigit(input.charAt(position))) {
                    position++;
                }
            }
            String token = input.substring(start, position);
            try {
                if (isFloat) {
                    return Double.parseDouble(token);
                }
                return Long.parseLong(token);
            } catch (NumberFormatException e) {
                throw new TransportApiException("Invalid JSON number: " + token, e);
            }
        }

        private Boolean readBoolean() throws TransportApiException {
            if (input.startsWith("true", position)) {
                position += 4;
                return Boolean.TRUE;
            }
            if (input.startsWith("false", position)) {
                position += 5;
                return Boolean.FALSE;
            }
            throw new TransportApiException("Invalid JSON boolean at position " + position + ".");
        }

        private Object readNull() throws TransportApiException {
            if (input.startsWith("null", position)) {
                position += 4;
                return null;
            }
            throw new TransportApiException("Invalid JSON null at position " + position + ".");
        }

        private void skipWhitespace() {
            while (position < input.length()) {
                char c = input.charAt(position);
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                    position++;
                } else {
                    break;
                }
            }
        }

        private boolean peek(char expected) {
            return position < input.length() && input.charAt(position) == expected;
        }

        private void expect(char expected) throws TransportApiException {
            if (!peek(expected)) {
                throw new TransportApiException("Expected '" + expected + "' at position " + position + ".");
            }
            position++;
        }
    }
}

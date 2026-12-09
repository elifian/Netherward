package dev.elifian.netherward.common.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Json5 {
    private final String text;
    private int index;

    private Json5(String text) {
        this.text = text;
    }

    public static Map<String, Object> parse(String text) {
        Json5 parser = new Json5(text);
        Map<String, Object> values = parser.object();
        parser.skip();
        if (parser.index < text.length()) throw parser.failure("unexpected trailing content");
        return values;
    }

    private Map<String, Object> object() {
        expect('{');
        Map<String, Object> values = new LinkedHashMap<>();
        if (consume('}')) return values;
        while (true) {
            String key = key();
            expect(':');
            values.put(key, value());
            if (consume('}')) return values;
            expect(',');
            if (consume('}')) return values;
        }
    }

    private String key() {
        skip();
        char character = peek();
        if (character == '"' || character == '\'') return string();
        int start = this.index;
        while (this.index < this.text.length() && identifier(this.text.charAt(this.index))) this.index++;
        if (start == this.index) throw failure("expected a key");
        return this.text.substring(start, this.index);
    }

    private Object value() {
        skip();
        char character = peek();
        if (character == '{') return object();
        if (character == '"' || character == '\'') return string();
        return literal();
    }

    private Object literal() {
        int start = this.index;
        while (this.index < this.text.length() && literal(this.text.charAt(this.index))) this.index++;
        String token = this.text.substring(start, this.index).replace("_", "");
        if (token.isEmpty()) throw failure("expected a value");
        return switch (token) {
            case "true" -> Boolean.TRUE;
            case "false" -> Boolean.FALSE;
            case "null" -> null;
            default -> number(token);
        };
    }

    private static Object number(String token) {
        boolean negative = token.startsWith("-");
        String body = negative || token.startsWith("+") ? token.substring(1) : token;
        if (body.startsWith("0x") || body.startsWith("0X")) {
            long value = Long.parseUnsignedLong(body.substring(2), 16);
            return negative ? -value : value;
        }
        try {
            return Long.parseLong(token);
        } catch (NumberFormatException exception) {
            return Double.parseDouble(token);
        }
    }

    private String string() {
        char quote = this.text.charAt(this.index++);
        StringBuilder value = new StringBuilder();
        while (this.index < this.text.length()) {
            char character = this.text.charAt(this.index++);
            if (character == quote) return value.toString();
            if (character != '\\') {
                value.append(character);
                continue;
            }
            if (this.index >= this.text.length()) break;
            char escape = this.text.charAt(this.index++);
            switch (escape) {
                case 'b' -> value.append('\b');
                case 'f' -> value.append('\f');
                case 'n' -> value.append('\n');
                case 'r' -> value.append('\r');
                case 't' -> value.append('\t');
                case 'u' -> {
                    value.append((char) Integer.parseInt(this.text.substring(this.index, this.index + 4), 16));
                    this.index += 4;
                }
                default -> value.append(escape);
            }
        }
        throw failure("unterminated string");
    }

    private boolean consume(char expected) {
        skip();
        if (this.index < this.text.length() && this.text.charAt(this.index) == expected) {
            this.index++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!consume(expected)) throw failure("expected '" + expected + "'");
    }

    private char peek() {
        if (this.index >= this.text.length()) throw failure("unexpected end of input");
        return this.text.charAt(this.index);
    }

    private void skip() {
        while (this.index < this.text.length()) {
            char character = this.text.charAt(this.index);
            if (Character.isWhitespace(character)) {
                this.index++;
            } else if (character == '/' && this.index + 1 < this.text.length() && this.text.charAt(this.index + 1) == '/') {
                int newline = this.text.indexOf('\n', this.index);
                this.index = newline < 0 ? this.text.length() : newline + 1;
            } else if (character == '/' && this.index + 1 < this.text.length() && this.text.charAt(this.index + 1) == '*') {
                int close = this.text.indexOf("*/", this.index + 2);
                if (close < 0) throw failure("unterminated comment");
                this.index = close + 2;
            } else {
                return;
            }
        }
    }

    private IllegalArgumentException failure(String message) {
        return new IllegalArgumentException(message + " at offset " + this.index);
    }

    private static boolean identifier(char character) {
        return Character.isLetterOrDigit(character) || character == '_' || character == '$';
    }

    private static boolean literal(char character) {
        return Character.isLetterOrDigit(character) || character == '.' || character == '+' || character == '-' || character == '_';
    }
}

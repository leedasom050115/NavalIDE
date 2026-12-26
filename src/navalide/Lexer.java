package navalide;

import java.util.ArrayList;
import java.util.List;

/** Lexical analyzer for the NavalIDE DSL. */
public class Lexer {
    public enum Type {
        IDENTIFIER, NUMBER,
        EQUALS, EQUAL_EQUAL, NOT_EQUAL, GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,
        PLUS, MINUS, STAR, SLASH, CARET,
        LEFT_BRACE, RIGHT_BRACE, LEFT_PAREN, RIGHT_PAREN,
        LEFT_BRACKET, RIGHT_BRACKET, COMMA,
        DOT, SUPERSCRIPT, SEMICOLON, NEWLINE, EOF
    }
    public static final class Token {
    private final Type type;
    private final String text;
    private final int line;
    Token(Type type,String text,int line) {
        this.type = type;
        this.text = text;
        this.line = line;
    }
    public Type type() { return type; }
    public String text() { return text; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Token)) return false; Token that=(Token)other; return java.util.Objects.equals(this.type, that.type) && java.util.Objects.equals(this.text, that.text) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(type, text, line); }
 
    }

    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private int index = 0;
    private int line = 1;

    public Lexer(String source) { this.source = source == null ? "" : source; }

    public List<Token> tokenize() {
        while (index < source.length()) {
            char c = source.charAt(index);
            if (c == '\r' || c == '\n') {
                if (c == '\r' && peek(1) == '\n') index++;
                tokens.add(new Token(Type.NEWLINE, "\\n", line));
                index++; line++; continue;
            }
            if (Character.isWhitespace(c)) { index++; continue; }
            if (c == '/' && peek(1) == '/') {
                while (index < source.length() && source.charAt(index) != '\r' && source.charAt(index) != '\n') index++;
                continue;
            }
            if (isIdentifierStart(c)) {
                int start = index++;
                while (isIdentifierPart(peek(0))) index++;
                tokens.add(new Token(Type.IDENTIFIER, source.substring(start, index), line));
                continue;
            }
            if (Character.isDigit(c) || (c == '.' && Character.isDigit(peek(1)))) {
                readNumber(); continue;
            }
            switch (c) {
                case '=': addDouble('=', Type.EQUAL_EQUAL, Type.EQUALS); break;
                case '!':
                    if (peek(1) != '=') throw new DslException(line, "'!'\uB294 '!=' \uBE44\uAD50 \uC5F0\uC0B0\uC790\uB85C \uC0AC\uC6A9\uD558\uC138\uC694.");
                    tokens.add(new Token(Type.NOT_EQUAL, "!=", line)); index += 2; break;
                case '>': addDouble('=', Type.GREATER_EQUAL, Type.GREATER); break;
                case '<': addDouble('=', Type.LESS_EQUAL, Type.LESS); break;
                case '+': add(Type.PLUS); break;
                case '-': add(Type.MINUS); break;
                case '*': case '\u00B7': add(Type.STAR); break;
                case '/': add(Type.SLASH); break;
                case '^': add(Type.CARET); break;
                case '{': add(Type.LEFT_BRACE); break;
                case '}': add(Type.RIGHT_BRACE); break;
                case '(': add(Type.LEFT_PAREN); break;
                case ')': add(Type.RIGHT_PAREN); break;
                case '[': add(Type.LEFT_BRACKET); break;
                case ']': add(Type.RIGHT_BRACKET); break;
                case ',': add(Type.COMMA); break;
                case '.': add(Type.DOT); break;
                case '\u00B3': case '\u2074': case '\u00B2': add(Type.SUPERSCRIPT); break;
                case ';': add(Type.SEMICOLON); break;
                default: throw new DslException(line, "\uC778\uC2DD\uD560 \uC218 \uC5C6\uB294 \uBB38\uC790: '" + c + "'");
            }
        }
        tokens.add(new Token(Type.EOF, "", line));
        return Compat.copyList(tokens);
    }

    private void add(Type type) {
        tokens.add(new Token(type, String.valueOf(source.charAt(index)), line)); index++;
    }
    private void addDouble(char next, Type two, Type single) {
        if (peek(1) == next) { tokens.add(new Token(two, source.substring(index, index + 2), line)); index += 2; }
        else add(single);
    }
    private void readNumber() {
        int start = index;
        while (Character.isDigit(peek(0))) index++;
        if (peek(0) == '.') { index++; while (Character.isDigit(peek(0))) index++; }
        if (peek(0) == 'e' || peek(0) == 'E') {
            index++;
            if (peek(0) == '+' || peek(0) == '-') index++;
            if (!Character.isDigit(peek(0))) throw new DslException(line, "\uC22B\uC790\uC758 \uC9C0\uC218 \uD45C\uAE30\uAC00 \uC62C\uBC14\uB974\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4.");
            while (Character.isDigit(peek(0))) index++;
        }
        tokens.add(new Token(Type.NUMBER, source.substring(start, index), line));
    }
    private char peek(int offset) {
        int at = index + offset;
        return at < source.length() ? source.charAt(at) : '\0';
    }
    private static boolean isIdentifierStart(char c) { return Character.isLetter(c) || c == '_'; }
    private static boolean isIdentifierPart(char c) { return Character.isLetterOrDigit(c) || c == '_'; }
}

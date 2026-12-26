package navalide;

import java.util.ArrayList;
import java.util.List;
import navalide.Lexer.Token;
import navalide.Lexer.Type;

/** Builds an AST from expressions and nested blocks. */
public class Parser {
    public interface Statement { }
    public interface Expression { }

    public static final class NumberExpr implements Expression {
    private final double value;
    private final int line;
    NumberExpr(double value,int line) {
        this.value = value;
        this.line = line;
    }
    public double value() { return value; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof NumberExpr)) return false; NumberExpr that=(NumberExpr)other; return java.util.Objects.equals(this.value, that.value) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(value, line); }
 

    }
    public static final class VariableExpr implements Expression {
    private final String name;
    private final int line;
    VariableExpr(String name,int line) {
        this.name = name;
        this.line = line;
    }
    public String name() { return name; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof VariableExpr)) return false; VariableExpr that=(VariableExpr)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(name, line); }
 
    }
    public static final class MemberExpr implements Expression {
    private final String objectName;
    private final String member;
    private final boolean functionCall;
    private final List<Expression> arguments;
    private final int line;
    MemberExpr(String objectName,String member,boolean functionCall,List<Expression> arguments,int line) {
        this.objectName = objectName;
        this.member = member;
        this.functionCall = functionCall;
        this.arguments = arguments;
        this.line = line;
    }
    public String objectName() { return objectName; }
    public String member() { return member; }
    public boolean functionCall() { return functionCall; }
    public List<Expression> arguments() { return arguments; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof MemberExpr)) return false; MemberExpr that=(MemberExpr)other; return java.util.Objects.equals(this.objectName, that.objectName) && java.util.Objects.equals(this.member, that.member) && java.util.Objects.equals(this.functionCall, that.functionCall) && java.util.Objects.equals(this.arguments, that.arguments) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(objectName, member, functionCall, arguments, line); }
 
    }
    public static final class CallExpr implements Expression {
    private final String name;
    private final List<Expression> arguments;
    private final int line;
    CallExpr(String name,List<Expression> arguments,int line) {
        this.name = name;
        this.arguments = arguments;
        this.line = line;
    }
    public String name() { return name; }
    public List<Expression> arguments() { return arguments; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof CallExpr)) return false; CallExpr that=(CallExpr)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.arguments, that.arguments) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(name, arguments, line); }
 
    }
    public static final class ArrayExpr implements Expression {
    private final List<Expression> items;
    private final int line;
    ArrayExpr(List<Expression> items,int line) {
        this.items = items;
        this.line = line;
    }
    public List<Expression> items() { return items; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ArrayExpr)) return false; ArrayExpr that=(ArrayExpr)other; return java.util.Objects.equals(this.items, that.items) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(items, line); }
 
    }
    public static final class UnaryExpr implements Expression {
    private final String operator;
    private final Expression value;
    private final int line;
    UnaryExpr(String operator,Expression value,int line) {
        this.operator = operator;
        this.value = value;
        this.line = line;
    }
    public String operator() { return operator; }
    public Expression value() { return value; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof UnaryExpr)) return false; UnaryExpr that=(UnaryExpr)other; return java.util.Objects.equals(this.operator, that.operator) && java.util.Objects.equals(this.value, that.value) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(operator, value, line); }
 
    }
    public static final class BinaryExpr implements Expression {
    private final Expression left;
    private final String operator;
    private final Expression right;
    private final int line;
    BinaryExpr(Expression left,String operator,Expression right,int line) {
        this.left = left;
        this.operator = operator;
        this.right = right;
        this.line = line;
    }
    public Expression left() { return left; }
    public String operator() { return operator; }
    public Expression right() { return right; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof BinaryExpr)) return false; BinaryExpr that=(BinaryExpr)other; return java.util.Objects.equals(this.left, that.left) && java.util.Objects.equals(this.operator, that.operator) && java.util.Objects.equals(this.right, that.right) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(left, operator, right, line); }
 
    }

    public static final class Assignment implements Statement {
    private final String name;
    private final Expression value;
    private final String unit;
    private final int line;
    Assignment(String name,Expression value,String unit,int line) {
        this.name = name;
        this.value = value;
        this.unit = unit;
        this.line = line;
    }
    public String name() { return name; }
    public Expression value() { return value; }
    public String unit() { return unit; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Assignment)) return false; Assignment that=(Assignment)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.value, that.value) && java.util.Objects.equals(this.unit, that.unit) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(name, value, unit, line); }
 

    }
    public static final class Definition implements Statement {
    private final String type;
    private final String name;
    private final List<Statement> statements;
    private final int line;
    Definition(String type,String name,List<Statement> statements,int line) {
        this.type = type;
        this.name = name;
        this.statements = statements;
        this.line = line;
    }
    public String type() { return type; }
    public String name() { return name; }
    public List<Statement> statements() { return statements; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Definition)) return false; Definition that=(Definition)other; return java.util.Objects.equals(this.type, that.type) && java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.statements, that.statements) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(type, name, statements, line); }
 
    }
    public static final class Print implements Statement {
    private final Expression value;
    private final String label;
    private final int line;
    Print(Expression value,String label,int line) {
        this.value = value;
        this.label = label;
        this.line = line;
    }
    public Expression value() { return value; }
    public String label() { return label; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Print)) return false; Print that=(Print)other; return java.util.Objects.equals(this.value, that.value) && java.util.Objects.equals(this.label, that.label) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(value, label, line); }
 
    }
    public static final class ChartStatement implements Statement {
    private final String kind;
    private final List<Expression> arguments;
    private final int line;
    ChartStatement(String kind,List<Expression> arguments,int line) {
        this.kind = kind;
        this.arguments = arguments;
        this.line = line;
    }
    public String kind() { return kind; }
    public List<Expression> arguments() { return arguments; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ChartStatement)) return false; ChartStatement that=(ChartStatement)other; return java.util.Objects.equals(this.kind, that.kind) && java.util.Objects.equals(this.arguments, that.arguments) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(kind, arguments, line); }
 
    }
    public static final class IfStatement implements Statement {
    private final Expression condition;
    private final List<Statement> thenStatements;
    private final List<Statement> elseStatements;
    private final int line;
    IfStatement(Expression condition,List<Statement> thenStatements,List<Statement> elseStatements,int line) {
        this.condition = condition;
        this.thenStatements = thenStatements;
        this.elseStatements = elseStatements;
        this.line = line;
    }
    public Expression condition() { return condition; }
    public List<Statement> thenStatements() { return thenStatements; }
    public List<Statement> elseStatements() { return elseStatements; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof IfStatement)) return false; IfStatement that=(IfStatement)other; return java.util.Objects.equals(this.condition, that.condition) && java.util.Objects.equals(this.thenStatements, that.thenStatements) && java.util.Objects.equals(this.elseStatements, that.elseStatements) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(condition, thenStatements, elseStatements, line); }
 
    }
    public static final class ForStatement implements Statement {
    private final String variable;
    private final Expression start;
    private final Expression end;
    private final Expression step;
    private final List<Statement> statements;
    private final int line;
    ForStatement(String variable,Expression start,Expression end,Expression step,List<Statement> statements,int line) {
        this.variable = variable;
        this.start = start;
        this.end = end;
        this.step = step;
        this.statements = statements;
        this.line = line;
    }
    public String variable() { return variable; }
    public Expression start() { return start; }
    public Expression end() { return end; }
    public Expression step() { return step; }
    public List<Statement> statements() { return statements; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ForStatement)) return false; ForStatement that=(ForStatement)other; return java.util.Objects.equals(this.variable, that.variable) && java.util.Objects.equals(this.start, that.start) && java.util.Objects.equals(this.end, that.end) && java.util.Objects.equals(this.step, that.step) && java.util.Objects.equals(this.statements, that.statements) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(variable, start, end, step, statements, line); }
 
    }
    public static final class FunctionDef implements Statement {
    private final String name;
    private final List<String> parameters;
    private final List<Statement> statements;
    private final int line;
    FunctionDef(String name,List<String> parameters,List<Statement> statements,int line) {
        this.name = name;
        this.parameters = parameters;
        this.statements = statements;
        this.line = line;
    }
    public String name() { return name; }
    public List<String> parameters() { return parameters; }
    public List<Statement> statements() { return statements; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof FunctionDef)) return false; FunctionDef that=(FunctionDef)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.parameters, that.parameters) && java.util.Objects.equals(this.statements, that.statements) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(name, parameters, statements, line); }
 
    }
    public static final class ReturnStatement implements Statement {
    private final Expression value;
    private final int line;
    ReturnStatement(Expression value,int line) {
        this.value = value;
        this.line = line;
    }
    public Expression value() { return value; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ReturnStatement)) return false; ReturnStatement that=(ReturnStatement)other; return java.util.Objects.equals(this.value, that.value) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(value, line); }
 
    }
    public static final class DomainFunctionDef implements Statement {
    private final String domain;
    private final String name;
    private final List<String> parameters;
    private final List<Statement> statements;
    private final int line;
    DomainFunctionDef(String domain,String name,List<String> parameters,List<Statement> statements,int line) {
        this.domain = domain;
        this.name = name;
        this.parameters = parameters;
        this.statements = statements;
        this.line = line;
    }
    public String domain() { return domain; }
    public String name() { return name; }
    public List<String> parameters() { return parameters; }
    public List<Statement> statements() { return statements; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof DomainFunctionDef)) return false; DomainFunctionDef that=(DomainFunctionDef)other; return java.util.Objects.equals(this.domain, that.domain) && java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.parameters, that.parameters) && java.util.Objects.equals(this.statements, that.statements) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(domain, name, parameters, statements, line); }
 
    }
    public static final class ModelStatement implements Statement {
    private final String objectName;
    private final int line;
    ModelStatement(String objectName,int line) {
        this.objectName = objectName;
        this.line = line;
    }
    public String objectName() { return objectName; }
    public int line() { return line; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ModelStatement)) return false; ModelStatement that=(ModelStatement)other; return java.util.Objects.equals(this.objectName, that.objectName) && java.util.Objects.equals(this.line, that.line); }
    @Override public int hashCode() { return java.util.Objects.hash(objectName, line); }
 
    }

    private final List<Token> tokens;
    private int index;

    public Parser(List<Token> tokens) { this.tokens = tokens; }

    public List<Statement> parse() {
        List<Statement> statements = new ArrayList<>();
        skipLineEnds();
        while (!is(Type.EOF)) { statements.add(parseStatement()); skipLineEnds(); }
        return Compat.copyList(statements);
    }

    private Statement parseStatement() {
        Token first = current();
        if (!is(Type.IDENTIFIER)) throw error(first, "\uBA85\uB839 \uB610\uB294 \uBCC0\uC218\uBA85\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        switch (first.text()) {
            case "ship": case "beam": case "wave": return parseDefinition();
            case "print": return parsePrint();
            case "plot": case "bar": return parseChart();
            case "if": return parseIf();
            case "for": return parseFor();
            case "function": return parseFunction();
            case "return": return parseReturn();
            case "domainfunction": return parseDomainFunction();
            case "model": return parseModel();
            default: return parseAssignment();
        }
    }

    private Definition parseDefinition() {
        Token kind = take();
        Token name = consume(Type.IDENTIFIER, "\uACC4\uC0B0 \uB300\uC0C1 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        return new Definition(kind.text(), name.text(), parseBlock(), kind.line());
    }

    private IfStatement parseIf() {
        Token keyword = take();
        consume(Type.LEFT_PAREN, "if \uB4A4\uC5D0 '('\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        Expression condition = parseExpression();
        consume(Type.RIGHT_PAREN, "if \uC870\uAC74\uC758 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        List<Statement> thenBranch = parseBlock();
        skipLineEnds();
        List<Statement> elseBranch = Compat.list();
        if (word("else")) { take(); elseBranch = parseBlock(); }
        return new IfStatement(condition, thenBranch, elseBranch, keyword.line());
    }

    private ForStatement parseFor() {
        Token keyword = take();
        Token name = consume(Type.IDENTIFIER, "\uBC18\uBCF5 \uBCC0\uC218 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        consume(Type.EQUALS, "for \uBC18\uBCF5 \uBCC0\uC218 \uB4A4\uC5D0 '='\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        Expression start = parseExpression();
        consumeWord("to", "for \uBB38\uC740 'for i = 1 to 10' \uD615\uC2DD\uC73C\uB85C \uC791\uC131\uD558\uC138\uC694.");
        Expression end = parseExpression();
        Expression step = null;
        if (word("step")) { take(); step = parseExpression(); }
        return new ForStatement(name.text(), start, end, step, parseBlock(), keyword.line());
    }

    private FunctionDef parseFunction() {
        Token keyword = take();
        Token name = consume(Type.IDENTIFIER, "\uD568\uC218 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        consume(Type.LEFT_PAREN, "\uD568\uC218 \uB9E4\uAC1C\uBCC0\uC218 \uC55E\uC5D0 '('\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        List<String> params = new ArrayList<>();
        if (!is(Type.RIGHT_PAREN)) {
            do {
                Token p = consume(Type.IDENTIFIER, "\uB9E4\uAC1C\uBCC0\uC218 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
                if (params.contains(p.text())) throw error(p, "\uC911\uBCF5\uB41C \uB9E4\uAC1C\uBCC0\uC218 \uC774\uB984: " + p.text());
                params.add(p.text());
            } while (match(Type.COMMA));
        }
        consume(Type.RIGHT_PAREN, "\uB9E4\uAC1C\uBCC0\uC218 \uBAA9\uB85D\uC758 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        return new FunctionDef(name.text(), Compat.copyList(params), parseBlock(), keyword.line());
    }

    private DomainFunctionDef parseDomainFunction() {
        Token key = take();
        Token domain = consume(Type.IDENTIFIER, "domainfunction \uB4A4\uC5D0 ship, beam, wave \uC911 \uD558\uB098\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        if (!Compat.list("ship", "beam", "wave").contains(domain.text()))
            throw error(domain, "\uC9C0\uC6D0\uD558\uB294 \uACC4\uC0B0 \uB300\uC0C1\uC740 ship, beam, wave\uC785\uB2C8\uB2E4.");
        Token name = consume(Type.IDENTIFIER, "\uC0AC\uC6A9\uC790 \uB0B4\uC7A5 \uD568\uC218 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        consume(Type.LEFT_PAREN, "\uD568\uC218 \uB9E4\uAC1C\uBCC0\uC218 \uBAA9\uB85D '('\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        List<String> params = new ArrayList<>();
        if (!is(Type.RIGHT_PAREN)) {
            do {
                Token arg = consume(Type.IDENTIFIER, "\uB9E4\uAC1C\uBCC0\uC218 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
                if (params.contains(arg.text())) throw error(arg, "\uC911\uBCF5\uB41C \uB9E4\uAC1C\uBCC0\uC218: " + arg.text());
                params.add(arg.text());
            } while (match(Type.COMMA));
        }
        consume(Type.RIGHT_PAREN, "\uD568\uC218 \uB9E4\uAC1C\uBCC0\uC218 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        return new DomainFunctionDef(domain.text(), name.text(), Compat.copyList(params), parseBlock(), key.line());
    }

    private ModelStatement parseModel() {
        Token key = take();
        consume(Type.LEFT_PAREN, "model \uB4A4\uC5D0 '('\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        Token name = consume(Type.IDENTIFIER, "model(A)\uCC98\uB7FC \uACC4\uC0B0 \uB300\uC0C1 \uC774\uB984\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        consume(Type.RIGHT_PAREN, "model()\uC758 \uB2EB\uB294 \uAD04\uD638 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        requireLineEnd("model() \uBA85\uB839 \uB05D\uC5D0\uC11C \uC904\uBC14\uAFC8\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        return new ModelStatement(name.text(), key.line());
    }

    private ReturnStatement parseReturn() {
        Token keyword = take();
        Expression value = parseExpression();
        requireLineEnd("return \uB4A4\uC5D0\uB294 \uD55C \uAC1C\uC758 \uC218\uC2DD\uC744 \uC785\uB825\uD558\uC138\uC694.");
        return new ReturnStatement(value, keyword.line());
    }

    private List<Statement> parseBlock() {
        consume(Type.LEFT_BRACE, "\uC5EC\uB294 \uC911\uAD04\uD638 '{'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        requireLineEnd("'{' \uB4A4\uC5D0\uB294 \uC904\uBC14\uAFC8\uC744 \uC785\uB825\uD558\uC138\uC694.");
        List<Statement> body = new ArrayList<>();
        skipLineEnds();
        while (!is(Type.RIGHT_BRACE)) {
            if (is(Type.EOF)) throw error(current(), "\uB2EB\uB294 \uC911\uAD04\uD638 '}'\uAC00 \uC5C6\uC2B5\uB2C8\uB2E4.");
            body.add(parseStatement()); skipLineEnds();
        }
        take();
        // Also accept else directly after the closing brace on the same line.
        if (!word("else")) requireLineEnd("'}' \uB2E4\uC74C\uC5D0\uB294 \uC904\uBC14\uAFC8\uC744 \uC785\uB825\uD558\uC138\uC694.");
        return Compat.copyList(body);
    }

    private Assignment parseAssignment() {
        Token name = consume(Type.IDENTIFIER, "\uBCC0\uC218\uBA85\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        consume(Type.EQUALS, "\uBCC0\uC218\uBA85 \uB4A4\uC5D0 '='\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        Expression value = parseExpression();
        StringBuilder unit = new StringBuilder();
        if (is(Type.IDENTIFIER)) {
            while (!is(Type.NEWLINE) && !is(Type.EOF) && !is(Type.SEMICOLON)
                    && !is(Type.RIGHT_BRACE)) {
                Token t = current();
                if (t.type() != Type.IDENTIFIER && t.type() != Type.SLASH && t.type() != Type.STAR
                        && t.type() != Type.CARET && t.type() != Type.SUPERSCRIPT && t.type() != Type.NUMBER) {
                    throw error(t, "\uB2E8\uC704 \uD45C\uD604\uC774 \uC62C\uBC14\uB974\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4.");
                }
                unit.append(t.text()); take();
            }
        }
        requireLineEnd("\uB300\uC785\uC2DD \uB4A4\uC5D0 \uC608\uC0C1\uD558\uC9C0 \uBABB\uD55C \uBB38\uC790\uAC00 \uC788\uC2B5\uB2C8\uB2E4.");
        return new Assignment(name.text(), value, unit.toString(), name.line());
    }

    private Print parsePrint() {
        Token keyword = take();
        consume(Type.LEFT_PAREN, "print \uB4A4\uC5D0 '('\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        int from = index;
        Expression expr = parseExpression();
        int to = index;
        consume(Type.RIGHT_PAREN, "print\uC758 \uB2EB\uB294 \uAD04\uD638 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        requireLineEnd("print() \uBA85\uB839 \uB05D\uC5D0\uC11C \uC904\uBC14\uAFC8\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        StringBuilder label = new StringBuilder();
        for (int i = from; i < to; i++) label.append(tokens.get(i).text());
        return new Print(expr, label.toString(), keyword.line());
    }

    private ChartStatement parseChart() {
        Token keyword = take();
        consume(Type.LEFT_PAREN, "\uADF8\uB798\uD504 \uD568\uC218 \uB4A4\uC5D0 '('\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        List<Expression> args = parseArguments();
        consume(Type.RIGHT_PAREN, "\uADF8\uB798\uD504 \uD568\uC218\uC758 \uB2EB\uB294 \uAD04\uD638 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        requireLineEnd("\uADF8\uB798\uD504 \uBA85\uB839 \uB05D\uC5D0\uC11C \uC904\uBC14\uAFC8\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        return new ChartStatement(keyword.text(), args, keyword.line());
    }

    private List<Expression> parseArguments() {
        List<Expression> args = new ArrayList<>();
        if (!is(Type.RIGHT_PAREN)) {
            do { args.add(parseExpression()); } while (match(Type.COMMA));
        }
        return Compat.copyList(args);
    }

    private Expression parseExpression() { return parseComparison(); }

    private Expression parseComparison() {
        Expression left = parseAddSubtract();
        while (is(Type.EQUAL_EQUAL) || is(Type.NOT_EQUAL) || is(Type.GREATER)
                || is(Type.GREATER_EQUAL) || is(Type.LESS) || is(Type.LESS_EQUAL)) {
            Token op = take();
            left = new BinaryExpr(left, op.text(), parseAddSubtract(), op.line());
        }
        return left;
    }
    private Expression parseAddSubtract() {
        Expression left = parseMultiplyDivide();
        while (is(Type.PLUS) || is(Type.MINUS)) {
            Token op = take(); left = new BinaryExpr(left, op.text(), parseMultiplyDivide(), op.line());
        }
        return left;
    }
    private Expression parseMultiplyDivide() {
        Expression left = parseUnary();
        while (is(Type.STAR) || is(Type.SLASH)) {
            Token op = take(); left = new BinaryExpr(left, op.text(), parseUnary(), op.line());
        }
        return left;
    }
    private Expression parseUnary() {
        if (is(Type.PLUS) || is(Type.MINUS)) {
            Token op = take(); return new UnaryExpr(op.text(), parseUnary(), op.line());
        }
        return parsePower();
    }
    private Expression parsePower() {
        Expression base = parsePrimary();
        if (is(Type.CARET)) { Token op = take(); return new BinaryExpr(base, op.text(), parseUnary(), op.line()); }
        return base;
    }
    private Expression parsePrimary() {
        Token token = current();
        if (is(Type.NUMBER)) {
            take();
            try {
                double n = Double.parseDouble(token.text());
                if (!Double.isFinite(n)) throw new NumberFormatException();
                return new NumberExpr(n, token.line());
            } catch (NumberFormatException ex) { throw error(token, "\uC22B\uC790\uAC00 \uC62C\uBC14\uB974\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4: " + token.text()); }
        }
        if (is(Type.LEFT_BRACKET)) {
            take();
            List<Expression> items = new ArrayList<>();
            if (!is(Type.RIGHT_BRACKET)) {
                do { items.add(parseExpression()); } while (match(Type.COMMA));
            }
            consume(Type.RIGHT_BRACKET, "\uBC30\uC5F4\uC758 \uB2EB\uB294 \uB300\uAD04\uD638 ']'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
            return new ArrayExpr(Compat.copyList(items), token.line());
        }
        if (is(Type.IDENTIFIER)) {
            take();
            if (match(Type.DOT)) {
                Token member = consume(Type.IDENTIFIER, "'.' \uB4A4\uC5D0 \uBCC0\uC218\uBA85\uC774\uB098 \uD568\uC218\uBA85\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
                boolean called = false;
                List<Expression> args = Compat.list();
                if (match(Type.LEFT_PAREN)) {
                    args = parseArguments();
                    consume(Type.RIGHT_PAREN, "\uAC1D\uCCB4 \uD568\uC218\uC758 \uB2EB\uB294 \uAD04\uD638 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
                    called = true;
                }
                return new MemberExpr(token.text(), member.text(), called, args, token.line());
            }
            if (match(Type.LEFT_PAREN)) {
                List<Expression> args = parseArguments();
                consume(Type.RIGHT_PAREN, "\uD568\uC218 \uD638\uCD9C\uC758 \uB2EB\uB294 \uAD04\uD638 ')'\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
                return new CallExpr(token.text(), args, token.line());
            }
            return new VariableExpr(token.text(), token.line());
        }
        if (match(Type.LEFT_PAREN)) {
            Expression expr = parseExpression();
            consume(Type.RIGHT_PAREN, "\uC2DD\uC758 \uB2EB\uB294 \uAD04\uD638 ')'\uAC00 \uC5C6\uC2B5\uB2C8\uB2E4.");
            return expr;
        }
        throw error(token, "\uC218\uC2DD\uC5D0 \uC22B\uC790, \uBCC0\uC218, \uBC30\uC5F4 \uB610\uB294 \uD568\uC218\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
    }

    private void requireLineEnd(String message) {
        if (is(Type.SEMICOLON)) take();
        if (is(Type.NEWLINE)) take();
        else if (!is(Type.EOF) && !is(Type.RIGHT_BRACE)) throw error(current(), message);
    }
    private void skipLineEnds() { while (is(Type.NEWLINE) || is(Type.SEMICOLON)) take(); }
    private boolean match(Type type) { if (!is(type)) return false; take(); return true; }
    private boolean word(String value) { return is(Type.IDENTIFIER) && current().text().equals(value); }
    private void consumeWord(String value, String message) { if (!word(value)) throw error(current(), message); take(); }
    private Token consume(Type type, String message) { if (!is(type)) throw error(current(), message); return take(); }
    private Token take() { return tokens.get(index++); }
    private boolean is(Type type) { return current().type() == type; }
    private Token current() { return tokens.get(index); }
    private DslException error(Token token, String msg) { return new DslException(token.line(), msg); }
}

/** Keeps the original DSL source line number in errors. */
class DslException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int line;
    DslException(int line, String message) { super(line + "\uBC88\uC9F8 \uC904: " + message); this.line = line; }
    int line() { return line; }
}

package navalide;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Executes the DSL syntax tree and retains runtime results per execution. */
public class Interpreter {
    private static final int MAX_STEPS = 100_000;
    private static final int MAX_LOOP = 10_000;
    private static final int MAX_RECURSION = 32;
    private static final int MAX_CHART_POINTS = 2000;
    private final DecimalFormat format = new DecimalFormat("#,##0.######",
            DecimalFormatSymbols.getInstance(Locale.US));

    public static final class Warning {
    private final int line;
    private final String message;
    Warning(int line,String message) {
        this.line = line;
        this.message = message;
    }
    public int line() { return line; }
    public String message() { return message; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Warning)) return false; Warning that=(Warning)other; return java.util.Objects.equals(this.line, that.line) && java.util.Objects.equals(this.message, that.message); }
    @Override public int hashCode() { return java.util.Objects.hash(line, message); }
 

    }
    public static final class ChartData {
    private final String kind;
    private final List<Double> x;
    private final List<Double> y;
    private final String title;
    ChartData(String kind,List<Double> x,List<Double> y,String title) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.title = title;
    }
    public String kind() { return kind; }
    public List<Double> x() { return x; }
    public List<Double> y() { return y; }
    public String title() { return title; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ChartData)) return false; ChartData that=(ChartData)other; return java.util.Objects.equals(this.kind, that.kind) && java.util.Objects.equals(this.x, that.x) && java.util.Objects.equals(this.y, that.y) && java.util.Objects.equals(this.title, that.title); }
    @Override public int hashCode() { return java.util.Objects.hash(kind, x, y, title); }
 
    }
    public static final class ModelData {
    private final String name;
    private final String type;
    private final Map<String, Double> variables;
    ModelData(String name,String type,Map<String, Double> variables) {
        this.name = name;
        this.type = type;
        this.variables = variables;
    }
    public String name() { return name; }
    public String type() { return type; }
    public Map<String, Double> variables() { return variables; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ModelData)) return false; ModelData that=(ModelData)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.type, that.type) && java.util.Objects.equals(this.variables, that.variables); }
    @Override public int hashCode() { return java.util.Objects.hash(name, type, variables); }
 
    }
    public static final class ExecutionReport {
    private final String output;
    private final List<Warning> warnings;
    private final List<ChartData> charts;
    private final List<ModelData> models;
    ExecutionReport(String output,List<Warning> warnings,List<ChartData> charts,List<ModelData> models) {
        this.output = output;
        this.warnings = warnings;
        this.charts = charts;
        this.models = models;
    }
    public String output() { return output; }
    public List<Warning> warnings() { return warnings; }
    public List<ChartData> charts() { return charts; }
    public List<ModelData> models() { return models; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof ExecutionReport)) return false; ExecutionReport that=(ExecutionReport)other; return java.util.Objects.equals(this.output, that.output) && java.util.Objects.equals(this.warnings, that.warnings) && java.util.Objects.equals(this.charts, that.charts) && java.util.Objects.equals(this.models, that.models); }
    @Override public int hashCode() { return java.util.Objects.hash(output, warnings, charts, models); }
 
    }

    private final Map<String, RuntimeValue> globals = new LinkedHashMap<>();
    private final Map<String, EngineeringObject> objects = new LinkedHashMap<>();
    private final Map<String, Parser.FunctionDef> functions = new LinkedHashMap<>();
    private final Map<String, Parser.DomainFunctionDef> domainFunctions = new LinkedHashMap<>();
    private final List<String> requestedModels = new ArrayList<>();
    private final List<Warning> warnings = new ArrayList<>();
    private final List<ChartData> charts = new ArrayList<>();
    private final StringBuilder output = new StringBuilder();
    private int steps;
    private int depth;

    private static final class Scope {
    private final EngineeringObject engineering;
    private final Map<String, RuntimeValue> locals;
    Scope(EngineeringObject engineering,Map<String, RuntimeValue> locals) {
        this.engineering = engineering;
        this.locals = locals;
    }
    public EngineeringObject engineering() { return engineering; }
    public Map<String, RuntimeValue> locals() { return locals; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Scope)) return false; Scope that=(Scope)other; return java.util.Objects.equals(this.engineering, that.engineering) && java.util.Objects.equals(this.locals, that.locals); }
    @Override public int hashCode() { return java.util.Objects.hash(engineering, locals); }

        static Scope global() { return new Scope(null, null); }
    

    }
    private static class ReturnSignal extends RuntimeException {
        private static final long serialVersionUID = 1L;
        final RuntimeValue value;
        ReturnSignal(RuntimeValue value) { super(null, null, false, false); this.value = value; }
    }

    /** Backward-compatible entry point for the UI and existing tests. */
    public String execute(String source) {
        ExecutionReport report = executeDetailed(source);
        StringBuilder text = new StringBuilder();
        for (Warning w : report.warnings()) text.append("[\uBCC0\uC218\uBA85 \uD655\uC778] ").append(w.line())
            .append("\uBC88\uC9F8 \uC904: ").append(w.message()).append('\n');
        if (!report.warnings().isEmpty()) text.append('\n');
        return text.append(report.output()).toString();
    }

    public ExecutionReport executeDetailed(String source) { return executeDetailed(source, ""); }

    /** Register library functions before evaluating the project source. */
    public ExecutionReport executeDetailed(String source, String library) {
        globals.clear(); objects.clear(); functions.clear(); domainFunctions.clear();
        warnings.clear(); charts.clear(); requestedModels.clear();
        output.setLength(0); steps = 0; depth = 0;
        if (library != null && !library.trim().isEmpty()) {
            for (Parser.Statement statement : new Parser(new Lexer(library).tokenize()).parse()) {
                if (statement instanceof Parser.DomainFunctionDef) registerDomainFunction(((Parser.DomainFunctionDef)statement));
                else if (statement instanceof Parser.FunctionDef) registerFunction(((Parser.FunctionDef)statement));
                else throw new DslException(1, "\uD568\uC218 \uB77C\uC774\uBE0C\uB7EC\uB9AC\uC5D0\uB294 function/domainfunction \uC815\uC758\uB9CC \uC791\uC131\uD558\uC138\uC694.");
            }
        }
        List<Parser.Statement> commands = new Parser(new Lexer(source).tokenize()).parse();
        try {
            executeStatements(commands, Scope.global());
        } catch (ReturnSignal ignored) {
            throw new DslException(1, "return\uC740 function \uBE14\uB85D \uB0B4\uBD80\uC5D0\uC11C\uB9CC \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
        }
        String text = output.length() == 0 ? "\uC2E4\uD589 \uC644\uB8CC: print() \uBA85\uB839\uC774 \uC5C6\uC5B4 \uCD9C\uB825\uD560 \uACB0\uACFC\uAC00 \uC5C6\uC2B5\uB2C8\uB2E4." : output.toString();
        if (output.length() == 0 && !charts.isEmpty()) text = "\uADF8\uB798\uD504 " + charts.size() + "\uAC1C\uB97C \uC0DD\uC131\uD588\uC2B5\uB2C8\uB2E4.";
        List<ModelData> models = new ArrayList<>();
        for (String name : requestedModels) {
            EngineeringObject obj = objects.get(name);
            models.add(new ModelData(obj.objectName(), obj.domainName(), obj.variableSnapshot()));
        }
        return new ExecutionReport(text, Compat.copyList(warnings), Compat.copyList(charts), Compat.copyList(models));
    }

    private void tick(int line) {
        if (++steps > MAX_STEPS) throw new DslException(line, "\uC2E4\uD589 \uBA85\uB839\uC774 \uB108\uBB34 \uB9CE\uC2B5\uB2C8\uB2E4 (\uCD5C\uB300 " + MAX_STEPS + "\uD68C). \uBC18\uBCF5\uBB38\uC744 \uD655\uC778\uD558\uC138\uC694.");
    }
    private void executeStatements(List<Parser.Statement> statements, Scope scope) {
        for (Parser.Statement statement : statements) executeStatement(statement, scope);
    }
    private void executeStatement(Parser.Statement statement, Scope scope) {
        int line = statementLine(statement);
        tick(line);
        if (statement instanceof Parser.Definition) {
            Parser.Definition definition = (Parser.Definition) statement;

            if (scope.engineering() != null || scope.locals() != null)
                throw new DslException(line, "ship/beam/wave \uC815\uC758\uB294 \uCD5C\uC0C1\uC704\uC5D0\uC11C\uB9CC \uAC00\uB2A5\uD569\uB2C8\uB2E4.");
            if (globals.containsKey(definition.name()) || objects.containsKey(definition.name()) || functions.containsKey(definition.name()))
                throw new DslException(line, "\uC911\uBCF5\uB41C \uC774\uB984: " + definition.name());
            EngineeringObject object;
            switch (definition.type()) {
                case "ship": object = new Ship(definition.name()); break;
                case "beam": object = new Beam(definition.name()); break;
                case "wave": object = new Wave(definition.name()); break;
                default: throw new DslException(line, "\uC54C \uC218 \uC5C6\uB294 \uACC4\uC0B0 \uB300\uC0C1: " + definition.type());
            }
            objects.put(definition.name(), object);
            executeStatements(definition.statements(), new Scope(object, null));
            return;
        }
        if (statement instanceof Parser.Assignment) {
            Parser.Assignment a = (Parser.Assignment) statement;

            RuntimeValue value = evaluate(a.value(), scope);
            if (scope.engineering() != null) {
                EngineeringObject object = scope.engineering();
                if (!(value instanceof Quantity))
                    throw new DslException(line, "\uC120\uBC15/\uBCF4/\uD30C\uB791 \uBE14\uB85D \uC548\uC5D0\uB294 \uC22B\uC790 \uAC12\uB9CC \uC800\uC7A5\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
                Quantity number = (Quantity) value;
                number = withOptionalUnit(number, a.unit(), line);
                ensureFinite(number, line);
                String unit = object.expectedUnit(a.name());
                if (unit == null) {
                    object.setCustomVariable(a.name(), number);
                    String suggestion = DomainCatalog.similarVariable(object.typeName(), a.name());
                    if (suggestion != null) warnings.add(new Warning(line,
                        "'" + a.name() + "'\uB294 \uC0AC\uC6A9\uC790 \uC815\uC758 \uBCC0\uC218\uB85C \uC800\uC7A5\uD588\uC2B5\uB2C8\uB2E4. \uAE30\uBCF8 \uBCC0\uC218 '" + suggestion + "'\uC758 \uC624\uD0C0\uC778\uC9C0 \uD655\uC778\uD558\uC138\uC694."));
                } else {
                    UnitDimension expected = UnitDimension.fromUnit(unit, line);
                    if (!number.dimension().isScalar() && !number.dimension().equals(expected))
                        throw new DslException(line, a.name() + "\uC758 \uB2E8\uC704\uAC00 \uC798\uBABB\uB418\uC5C8\uC2B5\uB2C8\uB2E4. \uC608\uC0C1 \uB2E8\uC704: " +
                                (unit.trim().isEmpty() ? "\uC5C6\uC74C" : unit));
                    object.setVariable(a.name(), number.number(), a.unit(), line);
                }
            } else {
                if (objects.containsKey(a.name()) || functions.containsKey(a.name()))
                    throw new DslException(line, "\uC774\uBBF8 \uC0AC\uC6A9 \uC911\uC778 \uC774\uB984\uC785\uB2C8\uB2E4: " + a.name());
                if (!a.unit().trim().isEmpty()) {
                    if (!(value instanceof Quantity)) throw new DslException(line, "\uBC30\uC5F4/\uD589\uB82C\uC5D0\uB294 \uB2E8\uC704\uB97C \uC9C1\uC811 \uBD99\uC77C \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
                    value = withOptionalUnit((Quantity)value, a.unit(), line);
                }
                if (scope.locals() != null) scope.locals().put(a.name(), value);
                else globals.put(a.name(), value);
            }
            return;
        }
        if (statement instanceof Parser.Print) {
            Parser.Print p = (Parser.Print) statement;

            RuntimeValue value = evaluate(p.value(), scope);
            output.append(p.label()).append(" = ").append(display(value)).append('\n');
            return;
        }
        if (statement instanceof Parser.ChartStatement) {
            Parser.ChartStatement chart = (Parser.ChartStatement) statement;

            addChart(chart, scope); return;
        }
        if (statement instanceof Parser.ModelStatement) {
            Parser.ModelStatement model = (Parser.ModelStatement) statement;

            EngineeringObject obj = objects.get(model.objectName());
            if (obj == null) throw new DslException(line, "\uBAA8\uB378\uB9C1\uD560 \uACC4\uC0B0 \uB300\uC0C1\uC774 \uC5C6\uC2B5\uB2C8\uB2E4: " + model.objectName());
            if (!requestedModels.contains(model.objectName())) requestedModels.add(model.objectName());
            return;
        }
        if (statement instanceof Parser.IfStatement) {
            Parser.IfStatement branch = (Parser.IfStatement) statement;

            RuntimeValue condition = evaluate(branch.condition(), scope);
            if (!(condition instanceof BooleanValue)) throw new DslException(line, "if \uC870\uAC74\uC5D0\uB294 \uBE44\uAD50 \uC5F0\uC0B0\uC758 \uCC38/\uAC70\uC9D3 \uACB0\uACFC\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
            BooleanValue b = (BooleanValue)condition;
            executeStatements(b.value() ? branch.thenStatements() : branch.elseStatements(), scope);
            return;
        }
        if (statement instanceof Parser.ForStatement) {
            Parser.ForStatement loop = (Parser.ForStatement) statement;

            int start = integer(evaluate(loop.start(), scope), line, "\uBC18\uBCF5 \uC2DC\uC791 \uAC12");
            int end = integer(evaluate(loop.end(), scope), line, "\uBC18\uBCF5 \uB05D \uAC12");
            int inc = loop.step() == null ? (start <= end ? 1 : -1)
                    : integer(evaluate(loop.step(), scope), line, "\uBC18\uBCF5 \uAC04\uACA9");
            if (inc == 0) throw new DslException(line, "for \uBC18\uBCF5 \uAC04\uACA9 step\uC740 0\uC77C \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
            long count = 0;
            for (long i = start; inc > 0 ? i <= end : i >= end; i += inc) {
                if (++count > MAX_LOOP) throw new DslException(line, "\uBC18\uBCF5\uC740 \uD55C \uBC88\uC5D0 \uCD5C\uB300 " + MAX_LOOP + "\uD68C\uAE4C\uC9C0 \uC9C0\uC6D0\uD569\uB2C8\uB2E4.");
                RuntimeValue value = new Quantity(i, UnitDimension.SCALAR);
                if (scope.locals() != null) scope.locals().put(loop.variable(), value);
                else if (scope.engineering() != null) scope.engineering().setCustomVariable(loop.variable(), (Quantity) value);
                else globals.put(loop.variable(), value);
                executeStatements(loop.statements(), scope);
            }
            return;
        }
        if (statement instanceof Parser.FunctionDef) {
            Parser.FunctionDef fn = (Parser.FunctionDef) statement;

            if (scope.locals() != null || scope.engineering() != null)
                throw new DslException(line, "function \uC815\uC758\uB294 \uCD5C\uC0C1\uC704\uC5D0\uC11C\uB9CC \uAC00\uB2A5\uD569\uB2C8\uB2E4.");
            registerFunction(fn);
            return;
        }
        if (statement instanceof Parser.DomainFunctionDef) {
            Parser.DomainFunctionDef fn = (Parser.DomainFunctionDef) statement;

            if (scope.locals() != null || scope.engineering() != null)
                throw new DslException(line, "domainfunction \uC815\uC758\uB294 \uCD5C\uC0C1\uC704\uC5D0\uC11C\uB9CC \uAC00\uB2A5\uD569\uB2C8\uB2E4.");
            registerDomainFunction(fn);
            return;
        }
        if (statement instanceof Parser.ReturnStatement) {
            Parser.ReturnStatement ret = (Parser.ReturnStatement) statement;

            if (scope.locals() == null) throw new DslException(line, "return\uC740 function \uBE14\uB85D \uB0B4\uBD80\uC5D0\uC11C\uB9CC \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
            throw new ReturnSignal(evaluate(ret.value(), scope));
        }
        throw new DslException(line, "\uC9C0\uC6D0\uD558\uC9C0 \uC54A\uB294 \uBA85\uB839\uC785\uB2C8\uB2E4.");
    }

    private void registerFunction(Parser.FunctionDef fn) {
        if (objects.containsKey(fn.name()) || globals.containsKey(fn.name()) || functions.containsKey(fn.name())
            || Compat.list("sqrt", "sin", "cos", "matmul", "transpose", "model", "plot", "bar", "print").contains(fn.name()))
            throw new DslException(fn.line(), "\uC774\uBBF8 \uC0AC\uC6A9 \uC911\uC778 \uD568\uC218 \uC774\uB984: " + fn.name());
        functions.put(fn.name(), fn);
    }

    private void registerDomainFunction(Parser.DomainFunctionDef fn) {
        String key = fn.domain() + "." + fn.name();
        if (domainFunctions.containsKey(key) || DomainCatalog.functions(fn.domain()).stream()
                .anyMatch(f -> f.name().equals(fn.name())))
            throw new DslException(fn.line(), "\uC774\uBBF8 \uB4F1\uB85D\uB41C \uB0B4\uC7A5 \uD568\uC218 \uC774\uB984: " + key);
        domainFunctions.put(key, fn);
    }

    private int statementLine(Parser.Statement s) {
        if (s instanceof Parser.Assignment) return ((Parser.Assignment)s).line();
        if (s instanceof Parser.Definition) return ((Parser.Definition)s).line();
        if (s instanceof Parser.Print) return ((Parser.Print)s).line();
        if (s instanceof Parser.ChartStatement) return ((Parser.ChartStatement)s).line();
        if (s instanceof Parser.IfStatement) return ((Parser.IfStatement)s).line();
        if (s instanceof Parser.ForStatement) return ((Parser.ForStatement)s).line();
        if (s instanceof Parser.FunctionDef) return ((Parser.FunctionDef)s).line();
        if (s instanceof Parser.ReturnStatement) return ((Parser.ReturnStatement)s).line();
        if (s instanceof Parser.DomainFunctionDef) return ((Parser.DomainFunctionDef)s).line();
        if (s instanceof Parser.ModelStatement) return ((Parser.ModelStatement)s).line();
        return 1;
    }

    private RuntimeValue evaluate(Parser.Expression expr, Scope scope) {
        if (expr instanceof Parser.NumberExpr) return new Quantity(((Parser.NumberExpr)expr).value(), UnitDimension.SCALAR);
        if (expr instanceof Parser.ArrayExpr) {
            Parser.ArrayExpr arr = (Parser.ArrayExpr) expr;

            if (arr.items().isEmpty()) throw new DslException(arr.line(), "\uBE48 \uBC30\uC5F4\uC740 \uC9C0\uC6D0\uD558\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4.");
            List<RuntimeValue> parts = arr.items().stream().map(e -> evaluate(e, scope)).collect(java.util.stream.Collectors.toList());
            boolean matrices = parts.stream().allMatch(v -> v instanceof VectorValue);
            if (matrices) {
                List<List<Double>> rows = parts.stream().map(v -> ((VectorValue) v).numbers()).collect(java.util.stream.Collectors.toList());
                int width = rows.get(0).size();
                if (rows.stream().anyMatch(r -> r.size() != width))
                    throw new DslException(arr.line(), "\uD589\uB82C\uC758 \uBAA8\uB4E0 \uD589\uC5D0\uB294 \uAC19\uC740 \uAC1C\uC218\uC758 \uC5F4\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
                return new MatrixValue(rows);
            }
            List<Double> vector = new ArrayList<>();
            for (RuntimeValue v : parts) {
                Quantity scalar = scalar(v, arr.line(), "\uBC30\uC5F4 \uC6D0\uC18C\uB294 \uC22B\uC790\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
                if (!scalar.dimension().isScalar()) throw new DslException(arr.line(), "\uBC30\uC5F4 \uC6D0\uC18C\uB294 \uD604\uC7AC \uBB34\uCC28\uC6D0 \uC22B\uC790\uB9CC \uC9C0\uC6D0\uD569\uB2C8\uB2E4.");
                vector.add(scalar.number());
            }
            return new VectorValue(vector);
        }
        if (expr instanceof Parser.VariableExpr) {
            Parser.VariableExpr var = (Parser.VariableExpr) expr;

            if (var.name().equals("true")) return new BooleanValue(true);
            if (var.name().equals("false")) return new BooleanValue(false);
            if (scope.locals() != null && scope.locals().containsKey(var.name())) return scope.locals().get(var.name());
            if (scope.engineering() != null) {
                EngineeringObject object = scope.engineering();
                if (object.expectedUnit(var.name()) != null) return toQuantity(object.getVariable(var.name(), var.line()), var.line());
                Quantity custom = object.getCustomVariable(var.name());
                if (custom != null) return custom;
            }
            RuntimeValue global = globals.get(var.name());
            if (global == null) throw new DslException(var.line(), "\uC815\uC758\uB418\uC9C0 \uC54A\uC740 \uBCC0\uC218: " + var.name());
            return global;
        }
        if (expr instanceof Parser.MemberExpr) {
            Parser.MemberExpr member = (Parser.MemberExpr) expr;

            EngineeringObject object = objects.get(member.objectName());
            if (object == null) throw new DslException(member.line(), "\uC815\uC758\uB418\uC9C0 \uC54A\uC740 \uACC4\uC0B0 \uB300\uC0C1: " + member.objectName());
            if (!member.functionCall() && object.expectedUnit(member.member()) == null) {
                Quantity custom = object.getCustomVariable(member.member());
                if (custom == null) throw new DslException(member.line(), "\uC815\uC758\uB418\uC9C0 \uC54A\uC740 \uBCC0\uC218: " + member.objectName() + "." + member.member());
                return custom;
            }
            if (!member.functionCall()) return toQuantity(object.getVariable(member.member(), member.line()), member.line());
            Parser.DomainFunctionDef custom = domainFunctions.get(object.domainName() + "." + member.member());
            if (custom != null) return callDomainFunction(custom, object, member, scope);
            if (!member.arguments().isEmpty())
                throw new DslException(member.line(), "\uAE30\uBCF8 \uB0B4\uC7A5 \uD568\uC218 " + member.member() + "()\uB294 \uC778\uC790\uB97C \uBC1B\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4.");
            return toQuantity(object.calculate(member.member(), member.line()), member.line());
        }
        if (expr instanceof Parser.UnaryExpr) {
            Parser.UnaryExpr un = (Parser.UnaryExpr) expr;

            RuntimeValue v = evaluate(un.value(), scope);
            return un.operator().equals("-") ? scalarScale(v, -1, un.line()) : v;
        }
        if (expr instanceof Parser.BinaryExpr) {
            Parser.BinaryExpr binary = (Parser.BinaryExpr) expr;

            RuntimeValue left = evaluate(binary.left(), scope);
            RuntimeValue right = evaluate(binary.right(), scope);
            return binary(binary.operator(), left, right, binary.line());
        }
        if (expr instanceof Parser.CallExpr) return callFunction((Parser.CallExpr)expr, scope);
        throw new IllegalStateException("\uC54C \uC218 \uC5C6\uB294 \uC218\uC2DD \uD615\uD0DC");
    }

    private RuntimeValue callDomainFunction(Parser.DomainFunctionDef fn, EngineeringObject object,
                                            Parser.MemberExpr call, Scope caller) {
        List<RuntimeValue> args = call.arguments().stream().map(e -> evaluate(e, caller)).collect(java.util.stream.Collectors.toList());
        if (fn.parameters().size() != args.size())
            throw new DslException(call.line(), fn.name() + "() \uC778\uC790\uB294 " + fn.parameters().size() + "\uAC1C\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        if (++depth > MAX_RECURSION) { depth--; throw new DslException(call.line(), "\uD568\uC218 \uD638\uCD9C \uAE4A\uC774 \uCD08\uACFC"); }
        Map<String, RuntimeValue> locals = new LinkedHashMap<>();
        for (int i = 0; i < args.size(); i++) locals.put(fn.parameters().get(i), args.get(i));
        try {
            executeStatements(fn.statements(), new Scope(object, locals));
            throw new DslException(call.line(), fn.name() + "() \uD568\uC218\uC5D0 return\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        } catch (ReturnSignal ret) {
            return ret.value;
        } finally { depth--; }
    }

    private RuntimeValue callFunction(Parser.CallExpr call, Scope scope) {
        List<RuntimeValue> args = call.arguments().stream().map(e -> evaluate(e, scope)).collect(java.util.stream.Collectors.toList());
        int line = call.line();
        switch (call.name()) {
            case "sqrt": case "sin": case "cos": {
                requireCount(call.name(), args, 1, line);
                Quantity q = scalar(args.get(0), line, "\uC218\uD559 \uD568\uC218\uC5D0\uB294 \uC22B\uC790 \uC778\uC790\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
                double value;
                UnitDimension dim = UnitDimension.SCALAR;
                switch (call.name()) {
                    case "sqrt": {
                        if (q.number() < 0) throw new DslException(line, "sqrt()\uC5D0\uB294 \uC74C\uC218\uAC00 \uB4E4\uC5B4\uAC08 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
                        if ((q.dimension().length() % 2 != 0) || (q.dimension().mass() % 2 != 0) || (q.dimension().time() % 2 != 0))
                            throw new DslException(line, "sqrt()\uC758 \uBB3C\uB9AC \uB2E8\uC704 \uC9C0\uC218\uAC00 \uC9DD\uC218\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
                        value = Math.sqrt(q.number());
                        dim = new UnitDimension(q.dimension().length() / 2, q.dimension().mass() / 2, q.dimension().time() / 2);
                        break;
                    }
                    case "sin": {
                        if (!q.dimension().isScalar()) throw new DslException(line, "sin()\uC758 \uC785\uB825\uC740 \uB77C\uB514\uC548 \uBB34\uCC28\uC6D0 \uC218\uCE58\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
                        value = Math.sin(q.number());
                        break;
                    }
                    default: {
                        if (!q.dimension().isScalar()) throw new DslException(line, "cos()\uC758 \uC785\uB825\uC740 \uB77C\uB514\uC548 \uBB34\uCC28\uC6D0 \uC218\uCE58\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
                        value = Math.cos(q.number());
                        break;
                    }
                }
                return finite(new Quantity(value, dim), line);
            }
            case "matmul": {
                requireCount(call.name(), args, 2, line);
                if (!(args.get(0) instanceof MatrixValue) || !(args.get(1) instanceof MatrixValue))
                    throw new DslException(line, "matmul(A, B)\uC740 \uB450 \uD589\uB82C\uC744 \uC785\uB825\uD574\uC57C \uD569\uB2C8\uB2E4.");
                return multiplyMatrices((MatrixValue)args.get(0), (MatrixValue)args.get(1), line);
            }
            case "transpose": {
                requireCount(call.name(), args, 1, line);
                if (!(args.get(0) instanceof MatrixValue)) throw new DslException(line, "transpose()\uC5D0\uB294 \uD589\uB82C\uC744 \uC785\uB825\uD558\uC138\uC694.");
                MatrixValue m = (MatrixValue)args.get(0);
                List<List<Double>> rows = new ArrayList<>();
                for (int c = 0; c < m.columnCount(); c++) {
                    List<Double> row = new ArrayList<>();
                    for (int r = 0; r < m.rowCount(); r++) row.add(m.rows().get(r).get(c));
                    rows.add(row);
                }
                return new MatrixValue(rows);
            }
            default: break;
        }
        Parser.FunctionDef fn = functions.get(call.name());
        if (fn == null) throw new DslException(line, "\uC9C0\uC6D0\uD558\uC9C0 \uC54A\uB294 \uD568\uC218: " + call.name() + "()");
        if (fn.parameters().size() != args.size())
            throw new DslException(line, fn.name() + "() \uC778\uC790\uB294 " + fn.parameters().size() + "\uAC1C\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
        if (++depth > MAX_RECURSION) { depth--; throw new DslException(line, "\uD568\uC218 \uD638\uCD9C \uAE4A\uC774\uAC00 " + MAX_RECURSION + "\uD68C\uB97C \uCD08\uACFC\uD588\uC2B5\uB2C8\uB2E4."); }
        Map<String, RuntimeValue> locals = new LinkedHashMap<>();
        for (int i = 0; i < args.size(); i++) locals.put(fn.parameters().get(i), args.get(i));
        try {
            executeStatements(fn.statements(), new Scope(null, locals));
            throw new DslException(line, fn.name() + "() \uD568\uC218\uC5D0 return\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
        } catch (ReturnSignal ret) {
            return ret.value;
        } finally { depth--; }
    }

    private void addChart(Parser.ChartStatement statement, Scope scope) {
        List<RuntimeValue> args = statement.arguments().stream().map(e -> evaluate(e, scope)).collect(java.util.stream.Collectors.toList());
        List<Double> xs, ys;
        if (args.size() == 1 && args.get(0) instanceof VectorValue) {
            VectorValue y = (VectorValue) args.get(0);

            ys = y.numbers(); xs = new ArrayList<>();
            for (int i = 0; i < ys.size(); i++) xs.add((double) i + 1);
        } else if (args.size() == 2 && args.get(0) instanceof VectorValue && args.get(1) instanceof VectorValue) {
            VectorValue x = (VectorValue) args.get(0);
            VectorValue y = (VectorValue) args.get(1);

            xs = x.numbers(); ys = y.numbers();
        } else if (statement.kind().equals("bar") && args.size() >= 1 && args.stream().allMatch(v -> v instanceof Quantity)) {
            xs = new ArrayList<>(); ys = new ArrayList<>();
            for (int i = 0; i < args.size(); i++) {
                xs.add((double) i + 1);
                ys.add(scalar(args.get(i), statement.line(), "\uB9C9\uB300\uADF8\uB798\uD504 \uAC12\uC774 \uC22B\uC790\uAC00 \uC544\uB2D9\uB2C8\uB2E4.").number());
            }
        } else {
            throw new DslException(statement.line(), statement.kind() + "(x, y)\uB294 \uAC19\uC740 \uAE38\uC774\uC758 \uC22B\uC790 \uBC30\uC5F4 2\uAC1C\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4. bar(\uAC121, \uAC122)\uB3C4 \uC9C0\uC6D0\uD569\uB2C8\uB2E4.");
        }
        if (xs.size() != ys.size() || xs.isEmpty()) throw new DslException(statement.line(), "\uADF8\uB798\uD504 X\uC640 Y\uC758 \uB370\uC774\uD130 \uAC1C\uC218\uAC00 \uAC19\uACE0 1\uAC1C \uC774\uC0C1\uC774\uC5B4\uC57C \uD569\uB2C8\uB2E4.");
        if (xs.size() > MAX_CHART_POINTS) throw new DslException(statement.line(), "\uADF8\uB798\uD504\uB294 \uCD5C\uB300 " + MAX_CHART_POINTS + "\uAC1C \uC810\uAE4C\uC9C0 \uC9C0\uC6D0\uD569\uB2C8\uB2E4.");
        charts.add(new ChartData(statement.kind(), Compat.copyList(xs), Compat.copyList(ys),
                (statement.kind().equals("plot") ? "\uC120\uADF8\uB798\uD504" : "\uB9C9\uB300\uADF8\uB798\uD504") + " " + (charts.size() + 1)));
    }

    private RuntimeValue binary(String op, RuntimeValue a, RuntimeValue b, int line) {
        if (Compat.list(">", "<", ">=", "<=", "==", "!=").contains(op)) {
            if (a instanceof BooleanValue && b instanceof BooleanValue) {
                BooleanValue left = (BooleanValue) a;
                BooleanValue right = (BooleanValue) b;

                if (!op.equals("==") && !op.equals("!=")) throw new DslException(line, "\uCC38/\uAC70\uC9D3 \uAC12\uC5D0\uB294 ==, !=\uB9CC \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
                return new BooleanValue(op.equals("==") == (left.value() == right.value()));
            }
            Quantity left = scalar(a, line, "\uBE44\uAD50 \uC5F0\uC0B0\uC5D0\uB294 \uC22B\uC790\uB9CC \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
            Quantity right = scalar(b, line, "\uBE44\uAD50 \uC5F0\uC0B0\uC5D0\uB294 \uC22B\uC790\uB9CC \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
            sameDimensions(left.dimension(), right.dimension(), line);
            boolean result;
            switch (op) {
                case ">": result = left.number() > right.number(); break;
                case "<": result = left.number() < right.number(); break;
                case ">=": result = left.number() >= right.number(); break;
                case "<=": result = left.number() <= right.number(); break;
                case "==": result = left.number() == right.number(); break;
                default: result = left.number() != right.number(); break;
            }
            return new BooleanValue(result);
        }
        if (a instanceof MatrixValue && b instanceof MatrixValue) {
            MatrixValue ma = (MatrixValue) a;
            MatrixValue mb = (MatrixValue) b;

            if (op.equals("*")) return multiplyMatrices(ma, mb, line);
            if (op.equals("+") || op.equals("-")) {
                if (ma.rowCount() != mb.rowCount() || ma.columnCount() != mb.columnCount())
                    throw new DslException(line, "\uD589\uB82C \uB367\uC148/\uBE84\uC148\uC740 \uD06C\uAE30\uAC00 \uAC19\uC544\uC57C \uD569\uB2C8\uB2E4.");
                List<List<Double>> rows = new ArrayList<>();
                for (int r = 0; r < ma.rowCount(); r++) {
                    List<Double> row = new ArrayList<>();
                    for (int c = 0; c < ma.columnCount(); c++)
                        row.add(checkNumber(op.equals("+") ? ma.rows().get(r).get(c) + mb.rows().get(r).get(c)
                                : ma.rows().get(r).get(c) - mb.rows().get(r).get(c), line));
                    rows.add(row);
                }
                return new MatrixValue(rows);
            }
        }
        if (a instanceof VectorValue && b instanceof VectorValue && (op.equals("+") || op.equals("-"))) {
            VectorValue va = (VectorValue) a;
            VectorValue vb = (VectorValue) b;

            if (va.numbers().size() != vb.numbers().size()) throw new DslException(line, "\uBC30\uC5F4 \uD06C\uAE30\uAC00 \uAC19\uC544\uC57C \uD569\uB2C8\uB2E4.");
            List<Double> nums = new ArrayList<>();
            for (int i = 0; i < va.numbers().size(); i++) nums.add(checkNumber(op.equals("+")
                    ? va.numbers().get(i) + vb.numbers().get(i) : va.numbers().get(i) - vb.numbers().get(i), line));
            return new VectorValue(nums);
        }
        if (op.equals("*")) {
            if (a instanceof MatrixValue || a instanceof VectorValue) {
                Quantity k = scalar(b, line, "\uD589\uB82C/\uBC30\uC5F4\uC5D0\uB294 \uC22B\uC790\uB97C \uACF1\uD574\uC57C \uD569\uB2C8\uB2E4.");
                if (!k.dimension().isScalar()) throw new DslException(line, "\uD589\uB82C\uC758 \uC2A4\uCE7C\uB77C \uACF1\uC5D0\uB294 \uBB34\uCC28\uC6D0 \uC22B\uC790\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
                return scalarScale(a, k.number(), line);
            }
            if (b instanceof MatrixValue || b instanceof VectorValue) {
                Quantity k = scalar(a, line, "\uD589\uB82C/\uBC30\uC5F4\uC5D0\uB294 \uC22B\uC790\uB97C \uACF1\uD574\uC57C \uD569\uB2C8\uB2E4.");
                if (!k.dimension().isScalar()) throw new DslException(line, "\uD589\uB82C\uC758 \uC2A4\uCE7C\uB77C \uACF1\uC5D0\uB294 \uBB34\uCC28\uC6D0 \uC22B\uC790\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
                return scalarScale(b, k.number(), line);
            }
        }
        Quantity left = scalar(a, line, "\uC774 \uC5F0\uC0B0\uC740 \uC22B\uC790\uB07C\uB9AC\uB9CC \uAC00\uB2A5\uD569\uB2C8\uB2E4.");
        Quantity right = scalar(b, line, "\uC774 \uC5F0\uC0B0\uC740 \uC22B\uC790\uB07C\uB9AC\uB9CC \uAC00\uB2A5\uD569\uB2C8\uB2E4.");
        switch (op) {
            case "+": case "-": {
                UnitDimension dim = sameDimensions(left.dimension(), right.dimension(), line);
                return finite(new Quantity(op.equals("+") ? left.number() + right.number() : left.number() - right.number(), dim), line);
            }
            case "*": return finite(new Quantity(left.number() * right.number(), left.dimension().multiply(right.dimension())), line);
            case "/": {
                if (right.number() == 0) throw new DslException(line, "0\uC73C\uB85C \uB098\uB20C \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
                return finite(new Quantity(left.number() / right.number(), left.dimension().divide(right.dimension())), line);
            }
            case "^": {
                if (!right.dimension().isScalar()) throw new DslException(line, "\uC9C0\uC218\uC5D0\uB294 \uB2E8\uC704 \uC5C6\uB294 \uC22B\uC790\uB9CC \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
                double p = right.number();
                if (!left.dimension().isScalar() && (p != Math.rint(p) || Math.abs(p) > 20))
                    throw new DslException(line, "\uBB3C\uB9AC \uB2E8\uC704\uAC00 \uC788\uB294 \uAC12\uC758 \uC9C0\uC218\uB294 -20\uBD80\uD130 20 \uC0AC\uC774\uC758 \uC815\uC218\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
                return finite(new Quantity(Math.pow(left.number(), p), new UnitDimension(
                    (int) (left.dimension().length() * p), (int) (left.dimension().mass() * p),
                    (int) (left.dimension().time() * p))), line);
            }
            default: throw new DslException(line, "\uC9C0\uC6D0\uD558\uC9C0 \uC54A\uB294 \uC5F0\uC0B0\uC790: " + op);
        }
    }

    private MatrixValue multiplyMatrices(MatrixValue a, MatrixValue b, int line) {
        if (a.columnCount() != b.rowCount())
            throw new DslException(line, "\uD589\uB82C \uACF1\uC148 \uD06C\uAE30 \uC624\uB958: \uC67C\uCABD \uC5F4(" + a.columnCount() + ")\uACFC \uC624\uB978\uCABD \uD589(" + b.rowCount() + ")\uC774 \uAC19\uC544\uC57C \uD569\uB2C8\uB2E4.");
        List<List<Double>> rows = new ArrayList<>();
        for (int r = 0; r < a.rowCount(); r++) {
            List<Double> row = new ArrayList<>();
            for (int c = 0; c < b.columnCount(); c++) {
                double sum = 0;
                for (int k = 0; k < a.columnCount(); k++) sum += a.rows().get(r).get(k) * b.rows().get(k).get(c);
                row.add(checkNumber(sum, line));
            }
            rows.add(row);
        }
        return new MatrixValue(rows);
    }

    private RuntimeValue scalarScale(RuntimeValue value, double factor, int line) {
        if (value instanceof Quantity) return finite(new Quantity(((Quantity)value).number() * factor, ((Quantity)value).dimension()), line);
        if (value instanceof VectorValue) return new VectorValue(((VectorValue)value).numbers().stream().map(n -> checkNumber(n * factor, line)).collect(java.util.stream.Collectors.toList()));
        if (value instanceof MatrixValue) return new MatrixValue(((MatrixValue)value).rows().stream()
            .map(r -> r.stream().map(n -> checkNumber(n * factor, line)).collect(java.util.stream.Collectors.toList())).collect(java.util.stream.Collectors.toList()));
        throw new DslException(line, "\uCC38/\uAC70\uC9D3 \uAC12\uC5D0\uB294 \uBD80\uD638\uB098 \uACF1\uC148\uC744 \uC801\uC6A9\uD560 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
    }

    private static Quantity scalar(RuntimeValue value, int line, String message) {
        if (!(value instanceof Quantity)) throw new DslException(line, message);
        return (Quantity)value;
    }
    private static int integer(RuntimeValue v, int line, String where) {
        Quantity q = scalar(v, line, where + "\uC740 \uC22B\uC790\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
        if (!q.dimension().isScalar() || q.number() != Math.rint(q.number()) || Math.abs(q.number()) > Integer.MAX_VALUE)
            throw new DslException(line, where + "\uC740 \uB2E8\uC704 \uC5C6\uB294 \uC815\uC218\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
        return (int) q.number();
    }
    private static UnitDimension sameDimensions(UnitDimension a, UnitDimension b, int line) {
        if (a.equals(b)) return a;
        // Compatibility: treat unitless literals using the SI dimension of the other operand.
        if (a.isScalar()) return b;
        if (b.isScalar()) return a;
        throw new DslException(line, "\uB2E8\uC704\uAC00 \uC11C\uB85C \uB9DE\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4: " + a.symbol() + " \uC640 " + b.symbol());
    }
    private static Quantity withOptionalUnit(Quantity q, String unit, int line) {
        if (unit == null || unit.trim().isEmpty()) return q;
        UnitDimension dim = UnitDimension.fromUnit(unit, line);
        if (!q.dimension().isScalar() && !q.dimension().equals(dim))
            throw new DslException(line, "\uC218\uC2DD \uACB0\uACFC\uC640 \uC9C0\uC815\uD55C \uB2E8\uC704\uAC00 \uB9DE\uC9C0 \uC54A\uC2B5\uB2C8\uB2E4: " + unit);
        return new Quantity(q.number(), dim);
    }
    private static Quantity toQuantity(CalculationResult result, int line) {
        return new Quantity(result.value(), UnitDimension.fromUnit(result.unit(), line));
    }
    private static Quantity finite(Quantity v, int line) { checkNumber(v.number(), line); return v; }
    private static double checkNumber(double n, int line) {
        if (!Double.isFinite(n)) throw new DslException(line, "\uACC4\uC0B0 \uACB0\uACFC\uAC00 \uC720\uD55C\uD55C \uC22B\uC790\uAC00 \uC544\uB2D9\uB2C8\uB2E4.");
        return n;
    }
    private static void ensureFinite(Quantity v, int line) { checkNumber(v.number(), line); }
    private static void requireCount(String name, List<RuntimeValue> args, int count, int line) {
        if (args.size() != count) throw new DslException(line, name + "()\uC5D0\uB294 \uC778\uC790 " + count + "\uAC1C\uAC00 \uD544\uC694\uD569\uB2C8\uB2E4.");
    }
    private String display(RuntimeValue value) {
        if (value instanceof Quantity) {
            Quantity q = (Quantity)value;
            return format.format(q.number()) + (q.dimension().symbol().trim().isEmpty() ? "" : " " + q.dimension().symbol());
        }
        if (value instanceof BooleanValue) return String.valueOf(((BooleanValue)value).value());
        if (value instanceof VectorValue) return "[" + ((VectorValue)value).numbers().stream().map(format::format).reduce((a,b)->a+", "+b).orElse("") + "]";
        if (value instanceof MatrixValue) {
            MatrixValue m = (MatrixValue) value;

            List<String> rows = new ArrayList<>();
            for (List<Double> row : m.rows()) rows.add("[" + row.stream().map(format::format).reduce((a,b)->a+", "+b).orElse("") + "]");
            return "[" + String.join(", ", rows) + "]";
        }
        return "?";
    }
}
/** Stores numerical values together with physical unit dimensions. */
final class Quantity implements RuntimeValue {
    private final double number;
    private final UnitDimension dimension;
    Quantity(double number,UnitDimension dimension) {
        this.number = number;
        this.dimension = dimension;
    }
    public double number() { return number; }
    public UnitDimension dimension() { return dimension; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Quantity)) return false; Quantity that=(Quantity)other; return java.util.Objects.equals(this.number, that.number) && java.util.Objects.equals(this.dimension, that.dimension); }
    @Override public int hashCode() { return java.util.Objects.hash(number, dimension); }
 
}

/** SI dimensions use exponents for length, mass, and time. */
final class UnitDimension {
    private final int length;
    private final int mass;
    private final int time;
    UnitDimension(int length,int mass,int time) {
        this.length = length;
        this.mass = mass;
        this.time = time;
    }
    public int length() { return length; }
    public int mass() { return mass; }
    public int time() { return time; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof UnitDimension)) return false; UnitDimension that=(UnitDimension)other; return java.util.Objects.equals(this.length, that.length) && java.util.Objects.equals(this.mass, that.mass) && java.util.Objects.equals(this.time, that.time); }
    @Override public int hashCode() { return java.util.Objects.hash(length, mass, time); }

    static final UnitDimension SCALAR = new UnitDimension(0, 0, 0);

    boolean isScalar() {
        return equals(SCALAR);
    }

    UnitDimension multiply(UnitDimension other) {
        return new UnitDimension(length + other.length, mass + other.mass, time + other.time);
    }

    UnitDimension divide(UnitDimension other) {
        return new UnitDimension(length - other.length, mass - other.mass, time - other.time);
    }

    static UnitDimension fromUnit(String unit, int line) {
        String normalized = unit.trim().replaceAll("\\s+", "")
                .replace("^", "").replace("\u00B3", "3").replace("\u00B2", "2")
                .replace("\u2074", "4").replace("\u00B7", "*");
        switch (normalized) {
            case "": case "1": return SCALAR;
            case "m": return new UnitDimension(1, 0, 0);
            case "m2": return new UnitDimension(2, 0, 0);
            case "m3": return new UnitDimension(3, 0, 0);
            case "m4": return new UnitDimension(4, 0, 0);
            case "kg": return new UnitDimension(0, 1, 0);
            case "kg/m3": return new UnitDimension(-3, 1, 0);
            case "s": return new UnitDimension(0, 0, 1);
            case "m/s": return new UnitDimension(1, 0, -1);
            case "N": return new UnitDimension(1, 1, -2);
            case "N*m": return new UnitDimension(2, 1, -2);
            case "W": return new UnitDimension(2, 1, -3);
            case "Pa": return new UnitDimension(-1, 1, -2);
            case "Hz": return new UnitDimension(0, 0, -1);
            default: throw new DslException(line,
                    "\uC9C0\uC6D0\uD558\uC9C0 \uC54A\uB294 \uB2E8\uC704: '" + unit + "' (SI \uB2E8\uC704\uB97C \uC0AC\uC6A9\uD558\uC138\uC694.)");
        }
    }

    String symbol() {
        if (isScalar()) return "";
        if (equals(new UnitDimension(1, 0, 0))) return "m";
        if (equals(new UnitDimension(2, 0, 0))) return "m\u00B2";
        if (equals(new UnitDimension(3, 0, 0))) return "m\u00B3";
        if (equals(new UnitDimension(4, 0, 0))) return "m\u2074";
        if (equals(new UnitDimension(0, 1, 0))) return "kg";
        if (equals(new UnitDimension(-3, 1, 0))) return "kg/m\u00B3";
        if (equals(new UnitDimension(0, 0, 1))) return "s";
        if (equals(new UnitDimension(1, 0, -1))) return "m/s";
        if (equals(new UnitDimension(1, 1, -2))) return "N";
        if (equals(new UnitDimension(2, 1, -2))) return "N*m";
        if (equals(new UnitDimension(2, 1, -3))) return "W";
        if (equals(new UnitDimension(-1, 1, -2))) return "Pa";
        if (equals(new UnitDimension(0, 0, -1))) return "Hz";
        return "m^" + length + "*kg^" + mass + "*s^" + time;
    }

}

/** Result value and display unit for built-in engineering functions. */
final class CalculationResult {
    private final double value;
    private final String unit;
    CalculationResult(double value,String unit) {
        this.value = value;
        this.unit = unit;
    }
    public double value() { return value; }
    public String unit() { return unit; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof CalculationResult)) return false; CalculationResult that=(CalculationResult)other; return java.util.Objects.equals(this.value, that.value) && java.util.Objects.equals(this.unit, that.unit); }
    @Override public int hashCode() { return java.util.Objects.hash(value, unit); }
 
}

/** Common variable storage and validation for Ship, Beam, and Wave. */
abstract class EngineeringObject {
    protected final String name;
    private final Map<String, Double> variables = new LinkedHashMap<>();
    private final Map<String, Quantity> customVariables = new LinkedHashMap<>();

    public final void setCustomVariable(String key, Quantity value) {
        customVariables.put(key, value);
    }

    public final Quantity getCustomVariable(String key) {
        return customVariables.get(key);
    }

    protected EngineeringObject(String name) {
        this.name = name;
    }

    public final void setVariable(String key, double value, String rawUnit, int line) {
        String expected = expectedUnit(key);
        if (expected == null) {
            throw new DslException(line, typeName() + "\uC5D0\uC11C \uC0AC\uC6A9\uD560 \uC218 \uC5C6\uB294 \uBCC0\uC218: " + key);
        }
        String unit = normalizeUnit(rawUnit);
        if (!unit.isEmpty() && !unit.equals(expected)) {
            String label = expected.isEmpty() ? "\uB2E8\uC704 \uC5C6\uC74C" : expected;
            throw new DslException(line, key + "\uC758 \uB2E8\uC704\uAC00 \uC798\uBABB\uB418\uC5C8\uC2B5\uB2C8\uB2E4. \uC608\uC0C1 \uB2E8\uC704: " + label);
        }
        validateVariable(key, value, line);
        variables.put(key, value);
    }

    /** Looks up stored engineering values such as A.LWL. */
    public final CalculationResult getVariable(String key, int line) {
        String expected = expectedUnit(key);
        if (expected == null) {
            throw new DslException(line, typeName() + "\uC5D0\uC11C \uC0AC\uC6A9\uD560 \uC218 \uC5C6\uB294 \uBCC0\uC218: " + key);
        }
        return new CalculationResult(required(key, line), expected);
    }

    public final String objectName() { return name; }
    public final String domainName() { return typeName(); }
    public final Map<String, Double> variableSnapshot() {
        return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(variables));
    }

    protected final double required(String key, int line) {
        Double value = variables.get(key);
        if (value == null) {
            throw new DslException(line, name + "\uC758 '" + key + "' \uAC12\uC774 \uC785\uB825\uB418\uC9C0 \uC54A\uC558\uC2B5\uB2C8\uB2E4.");
        }
        return value;
    }

    protected final DslException unsupportedFunction(String function, int line) {
        return new DslException(line,
                "'" + typeName() + "'\uC5D0\uC11C \uC9C0\uC6D0\uD558\uC9C0 \uC54A\uB294 \uD568\uC218: " + function + "()");
    }

    private static String normalizeUnit(String input) {
        return input.trim().replaceAll("\\s+", "").replace("^", "")
                .replace("\u00B3", "3").replace("\u00B2", "2")
                .replace("\u2074", "4").replace("\u00B7", "*");
    }

    protected static void requirePositive(String key, double value, int line) {
        if (value <= 0) throw new DslException(line, key + "\uC740(\uB294) 0\uBCF4\uB2E4 \uCEE4\uC57C \uD569\uB2C8\uB2E4.");
    }

    protected static void requireNonNegative(String key, double value, int line) {
        if (value < 0) throw new DslException(line, key + "\uC740(\uB294) \uC74C\uC218\uC77C \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
    }

    protected abstract String typeName();
    protected abstract String expectedUnit(String key);
    protected abstract void validateVariable(String key, double value, int line);
    public abstract CalculationResult calculate(String function, int line);
}

package navalide;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralizes variables, methods, and validity rules for naval engineering.
 * The IDE reference guide and runtime validation share these definitions.
 */
public final class DomainCatalog {
    private DomainCatalog() { }

    public enum RangeRule {
        POSITIVE, NON_NEGATIVE, BLOCK_COEFFICIENT, ANY
    }

    public static final class VariableInfo {
    private final String name;
    private final String description;
    private final String unit;
    private final String range;
    private final String help;
    private final RangeRule rule;
    VariableInfo(String name,String description,String unit,String range,String help,RangeRule rule) {
        this.name = name;
        this.description = description;
        this.unit = unit;
        this.range = range;
        this.help = help;
        this.rule = rule;
    }
    public String name() { return name; }
    public String description() { return description; }
    public String unit() { return unit; }
    public String range() { return range; }
    public String help() { return help; }
    public RangeRule rule() { return rule; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof VariableInfo)) return false; VariableInfo that=(VariableInfo)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.description, that.description) && java.util.Objects.equals(this.unit, that.unit) && java.util.Objects.equals(this.range, that.range) && java.util.Objects.equals(this.help, that.help) && java.util.Objects.equals(this.rule, that.rule); }
    @Override public int hashCode() { return java.util.Objects.hash(name, description, unit, range, help, rule); }

        public String displayText() {
            return name + "  \u2014  " + description + (unit.trim().isEmpty() ? "" : " (" + unit + ")");
        }
    

    }

    public static final class FunctionInfo {
    private final String name;
    private final String description;
    private final String formula;
    private final String requiredVariables;
    FunctionInfo(String name,String description,String formula,String requiredVariables) {
        this.name = name;
        this.description = description;
        this.formula = formula;
        this.requiredVariables = requiredVariables;
    }
    public String name() { return name; }
    public String description() { return description; }
    public String formula() { return formula; }
    public String requiredVariables() { return requiredVariables; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof FunctionInfo)) return false; FunctionInfo that=(FunctionInfo)other; return java.util.Objects.equals(this.name, that.name) && java.util.Objects.equals(this.description, that.description) && java.util.Objects.equals(this.formula, that.formula) && java.util.Objects.equals(this.requiredVariables, that.requiredVariables); }
    @Override public int hashCode() { return java.util.Objects.hash(name, description, formula, requiredVariables); }

        public String displayText() {
            return name + "()  \u2014  " + description;
        }
    

    }

    private static final Map<String, List<VariableInfo>> VARIABLES = new LinkedHashMap<>();
    private static final Map<String, List<FunctionInfo>> FUNCTIONS = new LinkedHashMap<>();

    static {
        VARIABLES.put("ship", Compat.list(
            v("LWL", "\uC218\uC120\uAE38\uC774", "m", "0\uBCF4\uB2E4 \uD07C", "\uC120\uBC15\uC758 \uC218\uC120\uBA74\uC5D0\uC11C \uCE21\uC815\uD55C \uAE38\uC774\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("B", "\uC120\uBC15 \uD3ED", "m", "0\uBCF4\uB2E4 \uD07C", "\uC120\uBC15\uC758 \uD3ED\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("T", "\uD758\uC218", "m", "0\uBCF4\uB2E4 \uD07C", "\uC218\uBA74\uC5D0\uC11C \uC120\uC800\uAE4C\uC9C0\uC758 \uC218\uC9C1 \uAC70\uB9AC\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("Cb", "\uBC29\uD615\uACC4\uC218", "", "0 < Cb \u2264 1", "\uBC30\uC218\uC6A9\uC801\uC744 LWL\u00D7B\u00D7T\uB85C \uB098\uB208 \uBB34\uCC28\uC6D0 \uBE44\uC728\uC785\uB2C8\uB2E4.", RangeRule.BLOCK_COEFFICIENT),
            v("rho", "\uC720\uCCB4 \uBC00\uB3C4", "kg/m3", "0\uBCF4\uB2E4 \uD07C", "\uBC30\uC218\uB7C9 \uACC4\uC0B0\uC5D0 \uC0AC\uC6A9\uD558\uB294 \uBC00\uB3C4\uC785\uB2C8\uB2E4. \uD574\uC218 \uC608\uC2DC\uAC12\uC740 1025 kg/m\u00B3\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("V", "\uC120\uBC15 \uC18D\uB3C4", "m/s", "0 \uC774\uC0C1", "\uD504\uB8E8\uB4DC \uC218\uC640 \uC720\uD6A8\uB3D9\uB825\uC5D0 \uC0AC\uC6A9\uD558\uB294 \uC18D\uB3C4\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE),
            v("RT", "\uC804\uC800\uD56D", "N", "0 \uC774\uC0C1", "\uC720\uD6A8\uB3D9\uB825 \uACC4\uC0B0\uC5D0 \uC0AC\uC6A9\uD558\uB294 \uC800\uD56D\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE)
        ));
        FUNCTIONS.put("ship", Compat.list(
            f("volume", "\uBC30\uC218\uC6A9\uC801", "LWL \u00D7 B \u00D7 T \u00D7 Cb", "LWL, B, T, Cb"),
            f("displacement", "\uBC30\uC218\uB7C9(\uC9C8\uB7C9)", "rho \u00D7 volume()", "LWL, B, T, Cb, rho"),
            f("froude", "\uD504\uB8E8\uB4DC \uC218", "V / \u221A(9.81 \u00D7 LWL)", "V, LWL"),
            f("effectivePower", "\uC720\uD6A8\uB3D9\uB825", "RT \u00D7 V", "RT, V")
        ));
        VARIABLES.put("beam", Compat.list(
            v("L", "\uBCF4 \uAE38\uC774", "m", "0\uBCF4\uB2E4 \uD07C", "\uBCF4 \uAD6C\uC870\uBB3C\uC758 \uC804\uCCB4 \uAE38\uC774\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("P", "\uC9D1\uC911\uD558\uC911", "N", "0 \uC774\uC0C1", "\uBCF4\uC5D0 \uC791\uC6A9\uD558\uB294 \uC218\uC9C1 \uC9D1\uC911\uD558\uC911\uC758 \uD06C\uAE30\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE),
            v("E", "\uD0C4\uC131\uACC4\uC218", "Pa", "0\uBCF4\uB2E4 \uD07C", "\uB2E8\uC21C \uBCF4 \uCC98\uC9D0 \uACC4\uC0B0\uC5D0 \uC4F0\uC774\uB294 \uD0C4\uC131\uACC4\uC218\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("loadPos", "\uD558\uC911 \uC704\uCE58", "m", "0 \uC774\uC0C1", "\uBCF4 \uC67C\uCABD \uB05D\uC5D0\uC11C \uCE21\uC815\uD55C \uD558\uC911 \uC704\uCE58\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE),
            v("supportA", "\uC67C\uCABD \uC9C0\uC9C0\uC810 \uC704\uCE58", "m", "0 \uC774\uC0C1", "\uBCF4 \uC67C\uCABD \uB05D\uC5D0\uC11C \uCE21\uC815\uD55C \uCCAB \uC9C0\uC9C0\uC810\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE),
            v("supportB", "\uC624\uB978\uCABD \uC9C0\uC9C0\uC810 \uC704\uCE58", "m", "0 \uC774\uC0C1", "\uBCF4 \uC67C\uCABD \uB05D\uC5D0\uC11C \uCE21\uC815\uD55C \uB450 \uBC88\uC9F8 \uC9C0\uC9C0\uC810\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE),
            v("I", "\uB2E8\uBA742\uCC28\uBAA8\uBA58\uD2B8", "m4", "0\uBCF4\uB2E4 \uD07C", "\uAD7D\uD798\uC5D0 \uB300\uD55C \uB2E8\uBA74\uC758 \uAE30\uD558\uD559\uC801 \uD2B9\uC131\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("c", "\uC911\uB9BD\uCD95~\uCD5C\uC678\uB2E8 \uAC70\uB9AC", "m", "0\uBCF4\uB2E4 \uD07C", "\uB2E8\uBA74\uACC4\uC218 \uACC4\uC0B0\uC5D0 \uC4F0\uC774\uB294 \uAC70\uB9AC\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("M", "\uAD7D\uD798\uBAA8\uBA58\uD2B8", "N*m", "\uC591\uC218\u00B7\uC74C\uC218 \uAC00\uB2A5", "\uBD80\uD638\uB97C \uD3EC\uD568\uD55C \uAD7D\uD798\uBAA8\uBA58\uD2B8\uC785\uB2C8\uB2E4.", RangeRule.ANY)
        ));
        FUNCTIONS.put("beam", Compat.list(
            f("sectionModulus", "\uB2E8\uBA74\uACC4\uC218", "I / c", "I, c"),
            f("bendingStress", "\uAD7D\uD798\uC751\uB825", "M / sectionModulus()", "I, c, M"),
            f("pointLoadMoment", "\uB2E8\uC21C\uC9C0\uC9C0\uBCF4 \uC9D1\uC911\uD558\uC911 \uBAA8\uBA58\uD2B8", "P \u00D7 a \u00D7 b / (a+b)", "L, P, loadPos, supportA, supportB"),
            f("pointLoadDeflection", "\uD558\uC911\uC810 \uCC98\uC9D0", "P \u00D7 a\u00B2 \u00D7 b\u00B2 / (3 \u00D7 (a+b) \u00D7 E \u00D7 I)", "L, P, E, I, loadPos, supportA, supportB"),
            f("pointLoadStress", "\uC9D1\uC911\uD558\uC911 \uCD5C\uB300 \uAD7D\uD798\uC751\uB825", "pointLoadMoment() / sectionModulus()", "L, P, I, c, loadPos, supportA, supportB")
        ));
        VARIABLES.put("wave", Compat.list(
            v("H", "\uD30C\uACE0", "m", "0 \uC774\uC0C1", "\uD30C\uB9C8\uB8E8\uC640 \uD30C\uACE8\uC758 \uC218\uC9C1 \uAC70\uB9AC\uC785\uB2C8\uB2E4.", RangeRule.NON_NEGATIVE),
            v("lambda", "\uD30C\uC7A5", "m", "0\uBCF4\uB2E4 \uD07C", "\uD55C \uC8FC\uAE30\uC758 \uD30C\uD615\uC774 \uACF5\uAC04\uC5D0\uC11C \uBC18\uBCF5\uB418\uB294 \uAE38\uC774\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE),
            v("Tw", "\uD30C\uC8FC\uAE30", "s", "0\uBCF4\uB2E4 \uD07C", "\uD30C\uAC00 \uD55C \uC8FC\uAE30 \uC9C4\uB3D9\uD558\uB294 \uB370 \uAC78\uB9AC\uB294 \uC2DC\uAC04\uC785\uB2C8\uB2E4.", RangeRule.POSITIVE)
        ));
        FUNCTIONS.put("wave", Compat.list(
            f("waveSpeed", "\uD30C\uC18D", "lambda / Tw", "lambda, Tw"),
            f("waveFrequency", "\uC8FC\uD30C\uC218", "1 / Tw", "Tw")
        ));
    }

    private static VariableInfo v(String name, String description, String unit,
                                  String range, String help, RangeRule rule) {
        return new VariableInfo(name, description, unit, range, help, rule);
    }

    private static FunctionInfo f(String name, String description, String formula, String required) {
        return new FunctionInfo(name, description, formula, required);
    }

    public static List<VariableInfo> variables(String type) {
        return VARIABLES.getOrDefault(type, Compat.list());
    }

    public static List<FunctionInfo> functions(String type) {
        return FUNCTIONS.getOrDefault(type, Compat.list());
    }

    public static VariableInfo findVariable(String type, String name) {
        for (VariableInfo info : variables(type)) {
            if (info.name().equals(name)) return info;
        }
        return null;
    }

    public static String expectedUnit(String type, String name) {
        VariableInfo info = findVariable(type, name);
        return info == null ? null : info.unit();
    }

    /** Validates built-in variable ranges; custom variables are exempt. */
    public static void validate(String type, String name, double value, int line) {
        VariableInfo info = findVariable(type, name);
        if (info == null) return;
        if (!Double.isFinite(value)) {
            throw new DslException(line, name + "\uC758 \uAC12\uC740 \uC720\uD55C\uD55C \uC22B\uC790\uC5EC\uC57C \uD569\uB2C8\uB2E4.");
        }
        boolean valid;
        switch (info.rule()) {
            case POSITIVE: valid = value > 0; break;
            case NON_NEGATIVE: valid = value >= 0; break;
            case BLOCK_COEFFICIENT: valid = value > 0 && value <= 1; break;
            default: valid = true;
        }
        if (!valid) {
            throw new DslException(line,
                "[\uC804\uACF5 \uBCC0\uC218 \uC624\uB958] " + type + "\uC758 '" + name + "' (" + info.description() + ") \uC785\uB825\uAC12 "
                + value + "\uC740(\uB294) \uD5C8\uC6A9 \uBC94\uC704\uB97C \uBC97\uC5B4\uB0AC\uC2B5\uB2C8\uB2E4.\n\uD5C8\uC6A9 \uBC94\uC704: " + info.range()
                + "\n\uC124\uBA85: " + info.help());
        }
    }

    /** Keeps custom variables but warns about names resembling built-in variables. */
    public static String similarVariable(String type, String entered) {
        VariableInfo exact = findVariable(type, entered);
        if (exact != null) return null;
        String best = null;
        int score = Integer.MAX_VALUE;
        for (VariableInfo info : variables(type)) {
            String known = info.name();
            int distance = editDistance(entered.toLowerCase(), known.toLowerCase());
            // Short variable names need stricter similarity checks.
            int threshold = Math.min(entered.length(), known.length()) <= 2 ? 1 : 2;
            if (distance <= threshold && distance < score) {
                score = distance;
                best = known;
            }
        }
        return best;
    }

    private static int editDistance(String a, String b) {
        int[] prev = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int[] next = new int[b.length() + 1];
            next[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int substitution = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                next[j] = Math.min(Math.min(next[j - 1] + 1, prev[j] + 1), prev[j - 1] + substitution);
            }
            prev = next;
        }
        return prev[b.length()];
    }
}

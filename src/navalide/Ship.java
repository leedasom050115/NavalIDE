package navalide;

/** Built-in ship calculations using SI inputs. */
public class Ship extends EngineeringObject {
    private static final double GRAVITY = 9.81; // m/s^2

    public Ship(String name) {
        super(name);
    }

    @Override
    protected String typeName() { return "ship"; }

    @Override
    protected String expectedUnit(String key) {
        return DomainCatalog.expectedUnit("ship", key);
    }

    @Override
    protected void validateVariable(String key, double value, int line) {
        DomainCatalog.validate("ship", key, value, line);
    }

    @Override
    public CalculationResult calculate(String function, int line) {
        switch (function) {
            case "volume": return new CalculationResult(
                    required("LWL", line) * required("B", line)
                            * required("T", line) * required("Cb", line), "m\u00B3");
            case "displacement": return new CalculationResult(
                    required("rho", line) * calculate("volume", line).value(), "kg");
            case "froude": return new CalculationResult(
                    required("V", line) / Math.sqrt(GRAVITY * required("LWL", line)), "");
            case "effectivePower": return new CalculationResult(
                    required("RT", line) * required("V", line), "W");
            default: throw unsupportedFunction(function, line);
        }
    }
}

package navalide;

/** Computes wave speed and frequency. */
public class Wave extends EngineeringObject {
    public Wave(String name) {
        super(name);
    }

    @Override
    protected String typeName() { return "wave"; }

    @Override
    protected String expectedUnit(String key) {
        return DomainCatalog.expectedUnit("wave", key);
    }

    @Override
    protected void validateVariable(String key, double value, int line) {
        DomainCatalog.validate("wave", key, value, line);
    }

    @Override
    public CalculationResult calculate(String function, int line) {
        switch (function) {
            case "waveSpeed": return new CalculationResult(
                    required("lambda", line) / required("Tw", line), "m/s");
            case "waveFrequency": return new CalculationResult(
                    1.0 / required("Tw", line), "Hz");
            default: throw unsupportedFunction(function, line);
        }
    }
}

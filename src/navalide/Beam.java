package navalide;

/** Calculates the section modulus and bending stress of a beam. */
public class Beam extends EngineeringObject {
    public Beam(String name) {
        super(name);
    }

    @Override
    protected String typeName() { return "beam"; }

    @Override
    protected String expectedUnit(String key) {
        return DomainCatalog.expectedUnit("beam", key);
    }

    @Override
    protected void validateVariable(String key, double value, int line) {
        DomainCatalog.validate("beam", key, value, line);
    }

    @Override
    public CalculationResult calculate(String function, int line) {
        switch (function) {
            case "sectionModulus": return new CalculationResult(
                    required("I", line) / required("c", line), "m\u00B3");
            case "bendingStress": return new CalculationResult(
                    required("M", line) / calculate("sectionModulus", line).value(), "Pa");
            case "pointLoadMoment": return new CalculationResult(pointLoadMoment(line), "N*m");
            case "pointLoadStress": return new CalculationResult(
                    pointLoadMoment(line) / calculate("sectionModulus",line).value(), "Pa");
            case "pointLoadDeflection": return new CalculationResult(pointLoadDeflection(line), "m");
            default: throw unsupportedFunction(function, line);
        }
    }

    /** Calculates the maximum moment for a single point load between supports. */
    private double pointLoadMoment(int line) {
        double[] p = pointLoadGeometry(line);
        return p[0] * p[1] * p[2] / p[3];
    }

    private double pointLoadDeflection(int line) {
        double[] p=pointLoadGeometry(line);
        double E=required("E",line), I=required("I",line);
        return p[0] * p[1] * p[1] * p[2] * p[2] / (3 * p[3] * E * I);
    }

    private double[] pointLoadGeometry(int line) {
        double length = required("L",line), a=required("supportA",line), b=required("supportB",line);
        double x=required("loadPos",line), load=required("P",line);
        if (!(0<=a && a<x && x<b && b<=length))
            throw new DslException(line,"\uC9D1\uC911\uD558\uC911 \uBCF4: 0 \u2264 supportA < loadPos < supportB \u2264 L \uC870\uAC74\uC744 \uD655\uC778\uD558\uC138\uC694.");
        return new double[]{load,x-a,b-x,b-a};
    }
}

package navalide;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Stores user-defined functions in a project-relative DSL file. */
public final class UserFunctionLibrary {
    private UserFunctionLibrary() { }
    public static final String TEMPLATE = "// \uC0AC\uC6A9\uC790 \uB4F1\uB85D \uD568\uC218 \uB77C\uC774\uBE0C\uB7EC\uB9AC. \uC800\uC7A5 \uD6C4 \uB2E4\uB978 .dsl \uD30C\uC77C\uC5D0\uC11C\uB3C4 \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.\n// ship/beam/wave\uC758 \uB0B4\uC7A5 \uBCC0\uC218\uB294 \uD568\uC218 \uC548\uC5D0\uC11C \uC774\uB984\uB9CC \uC801\uC5B4 \uC0AC\uC6A9\uD569\uB2C8\uB2E4.\ndomainfunction ship slenderness() {\n    return LWL / B\n}\n\ndomainfunction beam supportSpan() {\n    return supportB - supportA\n}\n\ndomainfunction wave steepness() {\n    return H / lambda\n}\n\ndomainfunction ship speedScale(k) {\n    return V * k\n}\n";

    public static Path location() {
        return java.nio.file.Paths.get("data", "user-functions.dsl");
    }

    public static String read() throws IOException {
        Path path = location();
        if (!Files.exists(path)) return "";
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    public static void validate(String content) {
        List<Parser.Statement> nodes = new Parser(new Lexer(content).tokenize()).parse();
        Set<String> names = new HashSet<>();
        for (Parser.Statement node : nodes) {
            if (node instanceof Parser.DomainFunctionDef) {
                Parser.DomainFunctionDef d = (Parser.DomainFunctionDef) node;

                String name = d.domain() + "." + d.name();
                if (!names.add(name)) throw new DslException(d.line(), "\uC911\uBCF5\uB41C \uC0AC\uC6A9\uC790 \uD568\uC218: " + name);
                if (DomainCatalog.functions(d.domain()).stream().anyMatch(f -> f.name().equals(d.name())))
                    throw new DslException(d.line(), "\uAE30\uC874 \uB0B4\uC7A5 \uD568\uC218\uC640 \uC774\uB984\uC774 \uACB9\uCE69\uB2C8\uB2E4: " + name);
                if (!hasReturn(d.statements())) throw new DslException(d.line(), d.name() + "() \uD568\uC218\uC5D0 return\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
            } else if (node instanceof Parser.FunctionDef) {
                Parser.FunctionDef f = (Parser.FunctionDef) node;

                if (!names.add("global." + f.name())) throw new DslException(f.line(), "\uC911\uBCF5\uB41C \uD568\uC218: " + f.name());
                if (!hasReturn(f.statements())) throw new DslException(f.line(), f.name() + "() \uD568\uC218\uC5D0 return\uC774 \uD544\uC694\uD569\uB2C8\uB2E4.");
            } else throw new DslException(1, "\uB77C\uC774\uBE0C\uB7EC\uB9AC\uC5D0\uB294 function/domainfunction \uC815\uC758\uB9CC \uB123\uC73C\uC138\uC694.");
        }
        new Interpreter().executeDetailed("", content); // Confirm that the interpreter can register the library.
    }

    private static boolean hasReturn(List<Parser.Statement> body) {
        for (Parser.Statement s : body) {
            if (s instanceof Parser.ReturnStatement) return true;
            if (s instanceof Parser.IfStatement && (hasReturn(((Parser.IfStatement)s).thenStatements()) || hasReturn(((Parser.IfStatement)s).elseStatements()))) return true;
            if (s instanceof Parser.ForStatement && hasReturn(((Parser.ForStatement)s).statements())) return true;
        }
        return false;
    }

    public static void write(String content) throws IOException {
        validate(content);
        Path path = location();
        Files.createDirectories(path.getParent());
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }
}

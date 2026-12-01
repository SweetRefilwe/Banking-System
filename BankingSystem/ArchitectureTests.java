import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Pattern;

/**
 * Checks the layering of the project by reading the source files:
 *   boundary (JavaFX)  ->  controllers  ->  entities (core model)  ->  persistence (JDBC)
 * Run it from the folder that holds the .java files (jGRASP does this automatically).
 */
public class ArchitectureTests {

    private static final String[] BOUNDARY = { "RegistrationForm", "OpenAccountForm", "DepositForm",
            "WithdrawForm", "BalanceView", "InterestForm", "AccountComboBox", "FormContext", "BankingApp" };
    private static final String[] CONTROLLERS = { "BankController", "InterestController" };
    private static final String[] ENTITIES = { "Customer", "Account", "SavingsAccount", "InvestmentAccount",
            "ChequeAccount", "Transaction", "InterestBearing", "Withdrawable" };
    private static final String[] PERSISTENCE = { "DatabaseManager", "CustomerDAO", "AccountDAO",
            "TransactionDAO", "BankRepository" };

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        runAll();
    }

    /** Runs every layering check, prints the results and returns the number of failures. */
    public static int runAll() throws Exception {
        passed = 0;
        failed = 0;
        System.out.println("ARCHITECTURE (LAYERING) CHECKS");
        System.out.println("==============================");

        String domainWords = words(ENTITIES) + "|" + words(PERSISTENCE);
        String upperWords = words(CONTROLLERS) + "|" + words(PERSISTENCE);

        check("AR01", "Boundary classes never use the domain classes or the persistence classes",
                noneMatch(BOUNDARY, "\\b(" + domainWords + ")\\b"));
        check("AR02", "Boundary classes contain no JDBC code (java.sql)",
                noneMatch(BOUNDARY, "java\\.sql"));
        check("AR03", "Controllers contain no JavaFX code",
                noneMatch(CONTROLLERS, "javafx"));
        check("AR04", "Controllers contain no JDBC code (java.sql)",
                noneMatch(CONTROLLERS, "java\\.sql"));
        check("AR05", "Core model (entities) contains no JavaFX code",
                noneMatch(ENTITIES, "javafx"));
        check("AR06", "Core model (entities) contains no JDBC code and does not know the controllers or DAOs",
                noneMatch(ENTITIES, "java\\.sql|\\b(" + upperWords + ")\\b"));
        check("AR07", "Persistence classes contain no JavaFX code",
                noneMatch(PERSISTENCE, "javafx"));

        System.out.println("==============================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        return failed;
    }

    private static String words(String[] names) {
        StringBuilder sb = new StringBuilder();
        for (String name : names) {
            if (sb.length() > 0) {
                sb.append("|");
            }
            sb.append(name);
        }
        return sb.toString();
    }

    /** True if none of the given classes' source code (comments and text strings removed) matches. */
    private static boolean noneMatch(String[] classes, String regex) throws Exception {
        Pattern pattern = Pattern.compile(regex);
        boolean clean = true;
        for (String name : classes) {
            File file = new File(name + ".java");
            if (!file.exists()) {
                System.out.println("      (source file not found: " + file.getAbsolutePath() + ")");
                clean = false;
                continue;
            }
            String code = strip(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            java.util.regex.Matcher m = pattern.matcher(code);
            if (m.find()) {
                System.out.println("      " + name + ".java uses \"" + m.group() + "\"");
                clean = false;
            }
        }
        return clean;
    }

    /** Removes comments and "text in quotes" so that only real code is checked. */
    private static String strip(String source) {
        String s = source.replaceAll("(?s)/\\*.*?\\*/", " ");
        s = s.replaceAll("//[^\\n]*", " ");
        s = s.replaceAll("\"(\\\\.|[^\"\\\\])*\"", "\"\"");
        return s;
    }

    private static void check(String id, String description, boolean ok) {
        if (ok) { passed++; } else { failed++; }
        System.out.println(id + "  " + (ok ? "PASS" : "FAIL") + "  " + description);
    }
}

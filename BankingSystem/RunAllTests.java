import org.junit.runner.Result;

/**
 * Runs ALL the tests that need no window, one after the other, and prints one summary:
 *   1. BankingTests       - business rules of the core model and the controller
 *   2. ArchitectureTests  - layering checks (no business logic / JDBC in the GUI, ...)
 *   3. AllDaoTests        - JUnit tests of CustomerDAO, AccountDAO, TransactionDAO and the repository
 * (IntegrationTest opens the real GUI window, so it is run separately.)
 *
 * Needs lib/h2.jar, lib/junit-4.13.2.jar and lib/hamcrest.jar on the CLASSPATH.
 */
public class RunAllTests {

    public static void main(String[] args) throws Exception {
        int failures = 0;

        System.out.println("##### 1. BUSINESS RULES #####");
        int business = BankingTests.runAll();
        failures += business;

        System.out.println();
        System.out.println("##### 2. ARCHITECTURE #####");
        int architecture = ArchitectureTests.runAll();
        failures += architecture;

        System.out.println();
        System.out.println("##### 3. DAO TESTS (JUnit) #####");
        Result dao = TestRunner.run(AllDaoTests.class);
        failures += dao.getFailureCount();

        System.out.println();
        System.out.println("=========================================");
        System.out.println("Business rules : " + (business == 0 ? "ALL PASSED" : business + " FAILED"));
        System.out.println("Architecture   : " + (architecture == 0 ? "ALL PASSED" : architecture + " FAILED"));
        System.out.println("DAO tests      : " + (dao.getFailureCount() == 0 ? "ALL PASSED (" + dao.getRunCount() + ")"
                : dao.getFailureCount() + " FAILED"));
        System.out.println("OVERALL        : " + (failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED"));
    }
}

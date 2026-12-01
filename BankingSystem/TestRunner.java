import java.util.HashSet;
import java.util.Set;
import org.junit.runner.Description;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;
import org.junit.runner.notification.RunListener;

/**
 * Small helper that runs a JUnit test class and prints PASS / FAIL for every test method.
 * It lets each test class have its own main method, so it can be started with "Run" in jGRASP.
 */
public class TestRunner {

    public static Result run(Class<?> testClass) {
        System.out.println("==========================================================");
        System.out.println("RUNNING " + testClass.getSimpleName());
        System.out.println("==========================================================");

        JUnitCore core = new JUnitCore();
        core.addListener(new RunListener() {
            private final Set<String> failedTests = new HashSet<String>();

            @Override
            public void testFailure(Failure failure) {
                failedTests.add(failure.getDescription().getDisplayName());
                System.out.println("      " + failure.getMessage());
            }

            @Override
            public void testFinished(Description description) {
                boolean failed = failedTests.remove(description.getDisplayName());
                System.out.println((failed ? "FAIL  " : "PASS  ") + description.getClassName() + "."
                        + description.getMethodName());
            }
        });
        Result result = core.run(testClass);

        System.out.println("----------------------------------------------------------");
        System.out.println("Tests run: " + result.getRunCount()
                + "   Passed: " + (result.getRunCount() - result.getFailureCount())
                + "   Failed: " + result.getFailureCount());
        System.out.println(result.wasSuccessful() ? "RESULT: ALL TESTS PASSED" : "RESULT: SOME TESTS FAILED");
        return result;
    }
}

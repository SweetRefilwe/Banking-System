import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/** JUnit test suite: runs all the data-access (DAO) tests together. */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    CustomerDAOTest.class,
    AccountDAOTest.class,
    TransactionDAOTest.class,
    BankRepositoryTest.class
})
public class AllDaoTests {

    /** Lets this test class be started on its own (Run in jGRASP). */
    public static void main(String[] args) {
        TestRunner.run(AllDaoTests.class);
    }
}

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.YearMonth;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit tests for the persistence flow: BankController -> BankRepository -> DAOs -> H2.
 * "Restart" is simulated by building a brand new BankController on the same database.
 */
public class BankRepositoryTest {

    private static final double DELTA = 0.001;

    private DatabaseManager db;

    @Before
    public void setUp() {
        db = DatabaseManager.inMemory();
    }

    private BankController newController() {
        return new BankController(new BankRepository(db));
    }

    @Test
    public void everythingSavedByOneController_isLoadedByANewOne() {
        BankController first = newController();
        Customer c = first.registerCustomer("Thabo", "Molefe", "Gaborone", "71234567", true);
        Account savings = first.openSavingsAccount(c.getCustomerId());
        Account investment = first.openInvestmentAccount(c.getCustomerId(), 1000.00);
        Account cheque = first.openChequeAccount(c.getCustomerId(), "ABC Ltd", "Plot 12, Gaborone");
        first.deposit(c.getCustomerId(), savings.getAccountNumber(), 1000.00, "Salary");
        first.deposit(c.getCustomerId(), cheque.getAccountNumber(), 300.00);
        first.withdraw(c.getCustomerId(), investment.getAccountNumber(), 200.00);
        new InterestController(first).runMonthlyInterest(YearMonth.of(2026, 11));

        BankController second = newController();           // "restart"
        Customer back = second.getCustomer(c.getCustomerId());
        Account s2 = back.findAccount(savings.getAccountNumber());
        Account i2 = back.findAccount(investment.getAccountNumber());
        Account c2 = back.findAccount(cheque.getAccountNumber());

        assertEquals("Thabo Molefe", back.getFullName());
        assertTrue(back.isEmployed());
        assertEquals(3, back.getAccounts().size());
        assertEquals(1000.50, s2.getBalance(), DELTA);
        assertEquals(840.00, i2.getBalance(), DELTA);
        assertEquals(300.00, c2.getBalance(), DELTA);
        assertEquals(2, s2.getTransactions().size());
        assertEquals(3, i2.getTransactions().size());
        assertEquals("Salary", s2.getTransactions().get(0).getDescription());
        assertEquals("ABC Ltd", ((ChequeAccount) c2).getEmployerName());
    }

    @Test
    public void interestIsStillPaidOnlyOncePerMonth_afterARestart() {
        BankController first = newController();
        Customer c = first.registerCustomer("Neo", "Kgosi", "Maun", "72222222", false);
        Account savings = first.openSavingsAccount(c.getCustomerId());
        first.deposit(c.getCustomerId(), savings.getAccountNumber(), 1000.00);
        new InterestController(first).runMonthlyInterest(YearMonth.of(2026, 11));

        BankController second = newController();
        Account again = second.getCustomer(c.getCustomerId()).findAccount(savings.getAccountNumber());

        assertEquals(0.00, ((InterestBearing) again).payInterest(YearMonth.of(2026, 11)), DELTA);
        assertEquals(1000.50, again.getBalance(), DELTA);
    }

    @Test
    public void aRejectedWithdrawal_changesNothingInTheDatabase() {
        BankController bank = newController();
        Customer c = bank.registerCustomer("Neo", "Kgosi", "Maun", "72222222", false);
        Account savings = bank.openSavingsAccount(c.getCustomerId());
        bank.deposit(c.getCustomerId(), savings.getAccountNumber(), 500.00);

        try {
            bank.withdraw(c.getCustomerId(), savings.getAccountNumber(), 10.00);
        } catch (WithdrawalNotAllowedException expected) {
            // savings accounts never allow withdrawals
        }

        Account reloaded = newController().getCustomer(c.getCustomerId()).findAccount(savings.getAccountNumber());
        assertEquals(500.00, reloaded.getBalance(), DELTA);
        assertEquals(1, reloaded.getTransactions().size());
    }

    @Test
    public void newIdsContinueAfterTheSavedOnes() {
        BankController first = newController();
        Customer a = first.registerCustomer("Thabo", "Molefe", "Gaborone", "71234567", false);

        BankController second = newController();
        Customer b = second.registerCustomer("Neo", "Kgosi", "Maun", "72222222", false);

        assertTrue(!a.getCustomerId().equals(b.getCustomerId()));
        assertEquals(2, newController().getCustomers().size());
    }

    /** Lets this test class be started on its own (Run in jGRASP). */
    public static void main(String[] args) {
        TestRunner.run(BankRepositoryTest.class);
    }
}

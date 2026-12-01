import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.YearMonth;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** JUnit tests for AccountDAO (Create, Read, Update, Delete). Uses a fresh in-memory H2 database for every test. */
public class AccountDAOTest {

    private static final double DELTA = 0.001;

    private AccountDAO dao;
    private Customer owner;

    @Before
    public void setUp() {
        DatabaseManager db = DatabaseManager.inMemory();
        db.initSchema();
        dao = new AccountDAO(db);
        owner = new Customer("Thabo", "Molefe", "Plot 1, Gaborone", "71234567");
        owner.setEmployed(true);
        new CustomerDAO(db).insert(owner);               // an account needs a customer in the database
    }

    @Test
    public void insertThenFindByCustomer_rebuildsAllThreeAccountTypes() {
        Account savings = owner.openAccount("savings");
        Account investment = owner.openAccount("investment", 750.50);
        Account cheque = owner.openAccount("cheque", "ABC Ltd", "Plot 12, Gaborone");
        dao.insert(savings);
        dao.insert(investment);
        dao.insert(cheque);

        List<Account> loaded = dao.findByCustomer(owner);

        assertEquals(3, loaded.size());
        int savingsCount = 0, investmentCount = 0, chequeCount = 0;
        for (Account a : loaded) {
            if (a instanceof SavingsAccount) {
                savingsCount++;
            } else if (a instanceof InvestmentAccount) {
                investmentCount++;
                assertEquals(750.50, a.getBalance(), DELTA);
                assertEquals(investment.getAccountNumber(), a.getAccountNumber());
            } else if (a instanceof ChequeAccount) {
                chequeCount++;
                assertEquals("ABC Ltd", ((ChequeAccount) a).getEmployerName());
                assertEquals("Plot 12, Gaborone", ((ChequeAccount) a).getEmployerAddress());
            }
        }
        assertEquals(1, savingsCount);
        assertEquals(1, investmentCount);
        assertEquals(1, chequeCount);
    }

    @Test
    public void findByNumber_returnsTheAccount_orNullIfUnknown() {
        Account savings = owner.openAccount("savings");
        dao.insert(savings);

        assertTrue(dao.findByNumber(savings.getAccountNumber(), owner) instanceof SavingsAccount);
        assertNull(dao.findByNumber("ACC000000", owner));
    }

    @Test
    public void update_savesTheBalanceAndTheLastInterestMonth() {
        Account savings = owner.openAccount("savings");
        dao.insert(savings);
        savings.deposit(1000.00);
        ((InterestBearing) savings).payInterest(YearMonth.of(2026, 11));

        assertTrue(dao.update(savings));

        Account loaded = dao.findByNumber(savings.getAccountNumber(), owner);
        assertEquals(1000.50, loaded.getBalance(), DELTA);
        assertEquals(YearMonth.of(2026, 11), loaded.getLastInterestMonth());
    }

    @Test
    public void delete_removesTheAccount() {
        Account savings = owner.openAccount("savings");
        dao.insert(savings);

        assertTrue(dao.delete(savings.getAccountNumber()));
        assertNull(dao.findByNumber(savings.getAccountNumber(), owner));
        assertFalse(dao.delete(savings.getAccountNumber()));
    }

    @Test(expected = DatabaseException.class)
    public void insert_forACustomerThatIsNotInTheDatabase_isRejectedByTheForeignKey() {
        Customer ghost = new Customer("Ghost", "Customer", "Nowhere");   // never inserted
        dao.insert(ghost.openAccount("savings"));
    }

    /** Lets this test class be started on its own (Run in jGRASP). */
    public static void main(String[] args) {
        TestRunner.run(AccountDAOTest.class);
    }
}

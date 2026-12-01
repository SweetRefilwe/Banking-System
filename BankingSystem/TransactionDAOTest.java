import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** JUnit tests for TransactionDAO (Create, Read, Update description, Delete). Fresh in-memory H2 database for every test. */
public class TransactionDAOTest {

    private static final double DELTA = 0.001;

    private TransactionDAO dao;
    private Account account;

    @Before
    public void setUp() {
        DatabaseManager db = DatabaseManager.inMemory();
        db.initSchema();
        dao = new TransactionDAO(db);
        Customer owner = new Customer("Thabo", "Molefe", "Plot 1, Gaborone", "71234567");
        new CustomerDAO(db).insert(owner);
        account = owner.openAccount("savings");
        new AccountDAO(db).insert(account);              // a transaction needs an account in the database
    }

    private void saveAllTransactions() {
        for (Transaction t : account.getTransactions()) {
            dao.insert(account.getAccountNumber(), t);
        }
    }

    @Test
    public void insertThenFindByAccount_returnsTheTransactionsInOrder() {
        account.deposit(100.00, "First");
        account.deposit(50.00, "Second");
        saveAllTransactions();

        List<Transaction> loaded = dao.findByAccount(account.getAccountNumber());

        assertEquals(2, loaded.size());
        assertEquals("First", loaded.get(0).getDescription());
        assertEquals(Transaction.Type.DEPOSIT, loaded.get(0).getType());
        assertEquals(150.00, loaded.get(1).getBalanceAfter(), DELTA);
    }

    @Test
    public void findByAccount_withNoTransactions_returnsAnEmptyList() {
        assertTrue(dao.findByAccount(account.getAccountNumber()).isEmpty());
    }

    @Test
    public void updateDescription_changesOnlyTheDescription() {
        account.deposit(100.00, "Typo");
        saveAllTransactions();
        int id = account.getTransactions().get(0).getTransactionId();

        assertTrue(dao.updateDescription(id, "Corrected"));

        Transaction loaded = dao.findByAccount(account.getAccountNumber()).get(0);
        assertEquals("Corrected", loaded.getDescription());
        assertEquals(100.00, loaded.getAmount(), DELTA);
    }

    @Test
    public void delete_removesTheTransaction() {
        account.deposit(100.00, "Keep");
        account.deposit(50.00, "Remove");
        saveAllTransactions();
        int removeId = account.getTransactions().get(1).getTransactionId();

        assertTrue(dao.delete(removeId));
        assertEquals(1, dao.findByAccount(account.getAccountNumber()).size());
        assertFalse(dao.delete(removeId));
    }

    /** Lets this test class be started on its own (Run in jGRASP). */
    public static void main(String[] args) {
        TestRunner.run(TransactionDAOTest.class);
    }
}

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/** JUnit tests for CustomerDAO (Create, Read, Update, Delete). Uses a fresh in-memory H2 database for every test. */
public class CustomerDAOTest {

    private DatabaseManager db;
    private CustomerDAO dao;

    @Before
    public void setUp() {
        db = DatabaseManager.inMemory();
        db.initSchema();
        dao = new CustomerDAO(db);
    }

    private Customer newCustomer(String first, String surname) {
        return new Customer(first, surname, "Plot 1, Gaborone", "71234567");
    }

    @Test
    public void insertThenFindById_returnsTheSameCustomer() {
        Customer c = newCustomer("Thabo", "Molefe");
        c.setEmployed(true);
        dao.insert(c);

        Customer loaded = dao.findById(c.getCustomerId());
        assertNotNull(loaded);
        assertEquals(c.getCustomerId(), loaded.getCustomerId());
        assertEquals("Thabo", loaded.getFirstName());
        assertEquals("Molefe", loaded.getSurname());
        assertEquals("71234567", loaded.getPhoneNumber());
        assertTrue(loaded.isEmployed());
    }

    @Test
    public void findById_unknownId_returnsNull() {
        assertNull(dao.findById("NOPE"));
    }

    @Test
    public void findAll_returnsEveryCustomer() {
        dao.insert(newCustomer("Thabo", "Molefe"));
        dao.insert(newCustomer("Neo", "Kgosi"));
        assertEquals(2, dao.findAll().size());
    }

    @Test
    public void update_savesTheChangedEmploymentStatus() {
        Customer c = newCustomer("Thabo", "Molefe");
        dao.insert(c);
        c.setEmployed(true);

        assertTrue(dao.update(c));
        assertTrue(dao.findById(c.getCustomerId()).isEmployed());
    }

    @Test
    public void update_unknownCustomer_changesNothing() {
        assertFalse(dao.update(newCustomer("Never", "Saved")));
    }

    @Test
    public void delete_removesTheCustomer() {
        Customer c = newCustomer("Thabo", "Molefe");
        dao.insert(c);

        assertTrue(dao.delete(c.getCustomerId()));
        assertNull(dao.findById(c.getCustomerId()));
        assertFalse(dao.delete(c.getCustomerId()));       // already gone
    }

    @Test
    public void delete_alsoRemovesTheCustomersAccountsAndTransactions() {
        AccountDAO accounts = new AccountDAO(db);
        TransactionDAO transactions = new TransactionDAO(db);
        Customer c = newCustomer("Thabo", "Molefe");
        dao.insert(c);
        Account a = c.openAccount("investment", 1000.00);
        accounts.insert(a);
        transactions.insert(a.getAccountNumber(), a.getTransactions().get(0));

        dao.delete(c.getCustomerId());

        assertTrue(accounts.findByCustomer(c).isEmpty());
        assertTrue(transactions.findByAccount(a.getAccountNumber()).isEmpty());
    }

    /** Lets this test class be started on its own (Run in jGRASP). */
    public static void main(String[] args) {
        TestRunner.run(CustomerDAOTest.class);
    }
}

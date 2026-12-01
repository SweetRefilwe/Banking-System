import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Sits between BankController and the DAOs. It loads everything when the program starts
 * and saves each change. An account and its new transactions are written in ONE database
 * transaction, so either both are saved or neither is.
 */
public class BankRepository {

    private final DatabaseManager db;
    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final Set<Integer> savedTransactionIds = new HashSet<Integer>();

    public BankRepository(DatabaseManager db) {
        this.db = db;
        this.customerDAO = new CustomerDAO(db);
        this.accountDAO = new AccountDAO(db);
        this.transactionDAO = new TransactionDAO(db);
        db.initSchema();
    }

    /** Loads all customers with their accounts and transactions. */
    public List<Customer> loadAll() {
        List<Customer> customers = customerDAO.findAll();
        for (Customer customer : customers) {
            for (Account account : accountDAO.findByCustomer(customer)) {
                List<Transaction> saved = transactionDAO.findByAccount(account.getAccountNumber());
                account.restoreTransactions(saved);
                for (Transaction t : saved) {
                    savedTransactionIds.add(t.getTransactionId());
                }
                customer.addRestoredAccount(account);
            }
        }
        return customers;
    }

    public void saveCustomer(Customer customer) {
        customerDAO.insert(customer);
    }

    /** Saves a newly opened account together with its first transaction (e.g. the initial deposit). */
    public void saveNewAccount(Account account) {
        write(account, true);
    }

    /** Saves the new balance and any new transactions of an existing account. */
    public void saveAccount(Account account) {
        write(account, false);
    }

    private void write(Account account, boolean isNew) {
        Connection con = null;
        List<Integer> newIds = new ArrayList<Integer>();
        try {
            con = db.getConnection();
            con.setAutoCommit(false);                       // start a database transaction
            if (isNew) {
                accountDAO.insert(con, account);
            } else {
                accountDAO.update(con, account);
            }
            for (Transaction t : account.getTransactions()) {
                if (!savedTransactionIds.contains(t.getTransactionId())) {
                    transactionDAO.insert(con, account.getAccountNumber(), t);
                    newIds.add(t.getTransactionId());
                }
            }
            con.commit();
            savedTransactionIds.addAll(newIds);
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new DatabaseException("Could not save account " + account.getAccountNumber(), e);
        } finally {
            closeQuietly(con);
        }
    }

    private void rollbackQuietly(Connection con) {
        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException ignored) {
            // nothing more can be done
        }
    }

    private void closeQuietly(Connection con) {
        try {
            if (con != null) {
                con.close();
            }
        } catch (SQLException ignored) {
            // nothing more can be done
        }
    }
}

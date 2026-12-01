import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens JDBC connections to the H2 database and creates the tables
 * (the same statements are in schema.sql).
 * Default: a file database stored in the "data" folder next to the program,
 * so customers and accounts are still there the next time the program runs.
 */
public class DatabaseManager {

    public static final String DEFAULT_URL = "jdbc:h2:./data/bankdb";

    private static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS customers ("
            + "customer_id VARCHAR(10) PRIMARY KEY, "
            + "first_name VARCHAR(60) NOT NULL, "
            + "surname VARCHAR(60) NOT NULL, "
            + "address VARCHAR(200) NOT NULL, "
            + "phone_number VARCHAR(30) NOT NULL, "
            + "employed BOOLEAN NOT NULL DEFAULT FALSE)",

        "CREATE TABLE IF NOT EXISTS accounts ("
            + "account_number VARCHAR(20) PRIMARY KEY, "
            + "customer_id VARCHAR(10) NOT NULL, "
            + "account_type VARCHAR(12) NOT NULL CHECK (account_type IN ('SAVINGS', 'INVESTMENT', 'CHEQUE')), "
            + "branch VARCHAR(80) NOT NULL, "
            + "balance DECIMAL(15,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0), "
            + "employer_name VARCHAR(100), "
            + "employer_address VARCHAR(200), "
            + "last_interest_month VARCHAR(7), "
            + "CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id) "
            + "REFERENCES customers (customer_id) ON DELETE CASCADE)",

        "CREATE TABLE IF NOT EXISTS transactions ("
            + "transaction_id INT PRIMARY KEY, "
            + "account_number VARCHAR(20) NOT NULL, "
            + "transaction_type VARCHAR(12) NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'INTEREST')), "
            + "amount DECIMAL(15,2) NOT NULL CHECK (amount > 0), "
            + "description VARCHAR(200), "
            + "transaction_date TIMESTAMP NOT NULL, "
            + "balance_after DECIMAL(15,2) NOT NULL, "
            + "CONSTRAINT fk_transactions_account FOREIGN KEY (account_number) "
            + "REFERENCES accounts (account_number) ON DELETE CASCADE)",

        "CREATE INDEX IF NOT EXISTS idx_accounts_customer ON accounts (customer_id)",
        "CREATE INDEX IF NOT EXISTS idx_transactions_account ON transactions (account_number)"
    };

    private final String url;
    private final String user = "sa";
    private final String password = "";

    /** Uses the file database in the "data" folder (or the URL in the system property bank.db.url). */
    public DatabaseManager() {
        this(System.getProperty("bank.db.url", DEFAULT_URL));
    }

    public DatabaseManager(String url) {
        this.url = url;
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("The H2 database driver was not found. "
                    + "Add lib/h2.jar to the jGRASP CLASSPATH (Settings > PATH/CLASSPATH > Workspace)");
        }
    }

    /** A temporary database that lives only while the program runs (used by the tests). */
    public static DatabaseManager inMemory() {
        return new DatabaseManager("jdbc:h2:mem:bank" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
    }

    /** Opens a new connection. The caller closes it (try-with-resources). */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Creates the tables if they do not exist yet. */
    public void initSchema() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : SCHEMA) {
                statement.execute(sql);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not create the database tables", e);
        }
    }
}

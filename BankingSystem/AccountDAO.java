import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the accounts table: Create, Read, Update, Delete.
 * The versions that take a Connection are used inside a database transaction
 * (see BankRepository), so an account and its new transactions are saved together.
 */
public class AccountDAO {

    private final DatabaseManager db;

    public AccountDAO(DatabaseManager db) {
        this.db = db;
    }

    // ---------- CREATE ----------

    public void insert(Account account) {
        try (Connection con = db.getConnection()) {
            insert(con, account);
        } catch (SQLException e) {
            throw new DatabaseException("Could not save account " + account.getAccountNumber(), e);
        }
    }

    public void insert(Connection con, Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, branch, balance, "
                   + "employer_name, employer_address, last_interest_month) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, account.getAccountNumber());
            ps.setString(2, account.getOwner().getCustomerId());
            ps.setString(3, account.getAccountType().toUpperCase());
            ps.setString(4, account.getBranch());
            ps.setBigDecimal(5, BigDecimal.valueOf(account.getBalance()));
            bindEmployerAndMonth(ps, 6, account);
            ps.executeUpdate();
        }
    }

    // ---------- READ ----------

    /** Loads one account of the given owner (without its transactions), or null if not found. */
    public Account findByNumber(String accountNumber, Customer owner) {
        String sql = "SELECT * FROM accounts WHERE account_number = ? AND customer_id = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, owner.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs, owner) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read account " + accountNumber, e);
        }
    }

    /** Loads all accounts of a customer (without their transactions). */
    public List<Account> findByCustomer(Customer owner) {
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number";
        List<Account> accounts = new ArrayList<Account>();
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, owner.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(map(rs, owner));
                }
            }
            return accounts;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the accounts of " + owner.getCustomerId(), e);
        }
    }

    // ---------- UPDATE ----------

    public boolean update(Account account) {
        try (Connection con = db.getConnection()) {
            return update(con, account);
        } catch (SQLException e) {
            throw new DatabaseException("Could not update account " + account.getAccountNumber(), e);
        }
    }

    public boolean update(Connection con, Account account) throws SQLException {
        String sql = "UPDATE accounts SET branch = ?, balance = ?, employer_name = ?, employer_address = ?, "
                   + "last_interest_month = ? WHERE account_number = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, account.getBranch());
            ps.setBigDecimal(2, BigDecimal.valueOf(account.getBalance()));
            bindEmployerAndMonth(ps, 3, account);
            ps.setString(6, account.getAccountNumber());
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- DELETE ----------

    /** Deletes the account; the database also deletes its transactions. */
    public boolean delete(String accountNumber) {
        String sql = "DELETE FROM accounts WHERE account_number = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete account " + accountNumber, e);
        }
    }

    // ---------- helpers ----------

    /** Binds employer name, employer address and last interest month (three parameters from "start"). */
    private void bindEmployerAndMonth(PreparedStatement ps, int start, Account account) throws SQLException {
        if (account instanceof ChequeAccount) {
            ChequeAccount cheque = (ChequeAccount) account;
            ps.setString(start, cheque.getEmployerName());
            ps.setString(start + 1, cheque.getEmployerAddress());
        } else {
            ps.setNull(start, java.sql.Types.VARCHAR);
            ps.setNull(start + 1, java.sql.Types.VARCHAR);
        }
        YearMonth month = account.getLastInterestMonth();
        if (month == null) {
            ps.setNull(start + 2, java.sql.Types.VARCHAR);
        } else {
            ps.setString(start + 2, month.toString());
        }
    }

    private Account map(ResultSet rs, Customer owner) throws SQLException {
        String type = rs.getString("account_type");
        String number = rs.getString("account_number");
        String branch = rs.getString("branch");
        double balance = rs.getBigDecimal("balance").doubleValue();
        String monthText = rs.getString("last_interest_month");
        YearMonth month = (monthText == null) ? null : YearMonth.parse(monthText);

        if (type.equals("SAVINGS")) {
            return new SavingsAccount(number, owner, branch, balance, month);
        }
        if (type.equals("INVESTMENT")) {
            return new InvestmentAccount(number, owner, branch, balance, month);
        }
        if (type.equals("CHEQUE")) {
            return new ChequeAccount(number, owner, branch, balance, month,
                    rs.getString("employer_name"), rs.getString("employer_address"));
        }
        throw new DatabaseException("Unknown account type in the database: " + type);
    }
}

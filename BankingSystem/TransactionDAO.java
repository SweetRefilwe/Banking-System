import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Data Access Object for the transactions table: Create, Read, Update (description), Delete. */
public class TransactionDAO {

    private final DatabaseManager db;

    public TransactionDAO(DatabaseManager db) {
        this.db = db;
    }

    // ---------- CREATE ----------

    public void insert(String accountNumber, Transaction transaction) {
        try (Connection con = db.getConnection()) {
            insert(con, accountNumber, transaction);
        } catch (SQLException e) {
            throw new DatabaseException("Could not save transaction " + transaction.getTransactionId(), e);
        }
    }

    public void insert(Connection con, String accountNumber, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, "
                   + "description, transaction_date, balance_after) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, transaction.getTransactionId());
            ps.setString(2, accountNumber);
            ps.setString(3, transaction.getType().name());
            ps.setBigDecimal(4, BigDecimal.valueOf(transaction.getAmount()));
            ps.setString(5, transaction.getDescription());
            ps.setTimestamp(6, Timestamp.valueOf(transaction.getDateTime()));
            ps.setBigDecimal(7, BigDecimal.valueOf(transaction.getBalanceAfter()));
            ps.executeUpdate();
        }
    }

    // ---------- READ ----------

    /** All transactions of an account, oldest first. */
    public List<Transaction> findByAccount(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_id";
        List<Transaction> list = new ArrayList<Transaction>();
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(Transaction.restore(rs.getInt("transaction_id"),
                            Transaction.Type.valueOf(rs.getString("transaction_type")),
                            rs.getBigDecimal("amount").doubleValue(),
                            rs.getString("description"),
                            rs.getTimestamp("transaction_date").toLocalDateTime(),
                            rs.getBigDecimal("balance_after").doubleValue()));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the transactions of " + accountNumber, e);
        }
    }

    // ---------- UPDATE ----------

    /** Only the description may be corrected; amounts and dates are a permanent record. */
    public boolean updateDescription(int transactionId, String description) {
        String sql = "UPDATE transactions SET description = ? WHERE transaction_id = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setInt(2, transactionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update transaction " + transactionId, e);
        }
    }

    // ---------- DELETE ----------

    public boolean delete(int transactionId) {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete transaction " + transactionId, e);
        }
    }
}

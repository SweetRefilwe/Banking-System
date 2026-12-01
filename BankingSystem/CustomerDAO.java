import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data Access Object for the customers table: Create, Read, Update, Delete. */
public class CustomerDAO {

    private final DatabaseManager db;

    public CustomerDAO(DatabaseManager db) {
        this.db = db;
    }

    // ---------- CREATE ----------

    public void insert(Customer customer) {
        String sql = "INSERT INTO customers (customer_id, first_name, surname, address, phone_number, employed) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer.getCustomerId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getSurname());
            ps.setString(4, customer.getAddress());
            ps.setString(5, customer.getPhoneNumber());
            ps.setBoolean(6, customer.isEmployed());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save customer " + customer.getCustomerId(), e);
        }
    }

    // ---------- READ ----------

    /** @return the customer (without accounts), or null if there is no such customer */
    public Customer findById(String customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read customer " + customerId, e);
        }
    }

    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers ORDER BY customer_id";
        List<Customer> customers = new ArrayList<Customer>();
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(map(rs));
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the customers", e);
        }
    }

    // ---------- UPDATE ----------

    /** @return true if a row was updated */
    public boolean update(Customer customer) {
        String sql = "UPDATE customers SET first_name = ?, surname = ?, address = ?, phone_number = ?, "
                   + "employed = ? WHERE customer_id = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getSurname());
            ps.setString(3, customer.getAddress());
            ps.setString(4, customer.getPhoneNumber());
            ps.setBoolean(5, customer.isEmployed());
            ps.setString(6, customer.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update customer " + customer.getCustomerId(), e);
        }
    }

    // ---------- DELETE ----------

    /** Deletes the customer; the database also deletes the customer's accounts and transactions. */
    public boolean delete(String customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete customer " + customerId, e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return Customer.restore(rs.getString("customer_id"), rs.getString("first_name"),
                rs.getString("surname"), rs.getString("address"), rs.getString("phone_number"),
                rs.getBoolean("employed"));
    }
}

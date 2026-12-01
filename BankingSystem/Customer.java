import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A bank customer. One customer can hold many accounts (all three types at once).
 */
public class Customer {

    private static int nextId = 1;

    private final String customerId;
    private final String firstName;
    private final String surname;
    private final String address;
    private final String phoneNumber;
    private boolean employed;
    private final List<Account> accounts = new ArrayList<Account>();

    public Customer(String firstName, String surname, String address) {
        this(null, firstName, surname, address, "Not provided");
    }

    public Customer(String firstName, String surname, String address, String phoneNumber) {
        this(null, firstName, surname, address, phoneNumber);
    }

    /** customerId == null means "generate a new id"; a value means "use the saved id". */
    private Customer(String customerId, String firstName, String surname, String address, String phoneNumber) {
        this.firstName = require(firstName, "First name");
        this.surname = require(surname, "Surname");
        this.address = require(address, "Address");
        this.phoneNumber = (phoneNumber == null || phoneNumber.trim().isEmpty())
                ? "Not provided" : phoneNumber.trim();
        this.customerId = (customerId != null) ? customerId : String.format("CUS%03d", nextId++);
    }

    /** Rebuilds a customer that was loaded from the database (keeps the saved id). */
    static Customer restore(String customerId, String firstName, String surname, String address,
                            String phoneNumber, boolean employed) {
        Customer customer = new Customer(customerId, firstName, surname, address, phoneNumber);
        customer.employed = employed;
        try {
            int number = Integer.parseInt(customerId.replaceAll("\\D", ""));
            if (number >= nextId) {
                nextId = number + 1;          // new customers never reuse a saved id
            }
        } catch (NumberFormatException e) {
            // id without digits: nothing to adjust
        }
        return customer;
    }

    private static String require(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new BankException(field + " is required.");
        }
        return value.trim();
    }

    // ---------- getters ----------

    public String getCustomerId()  { return customerId; }
    public String getFirstName()   { return firstName; }
    public String getSurname()     { return surname; }
    public String getAddress()     { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isEmployed()    { return employed; }
    public String getFullName()    { return firstName + " " + surname; }

    public void setEmployed(boolean employed) {
        this.employed = employed;
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    /** Finds one of this customer's accounts, or returns null if the customer does not hold it. */
    public Account findAccount(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }
        for (Account account : accounts) {
            if (account.getAccountNumber().equalsIgnoreCase(accountNumber.trim())) {
                return account;
            }
        }
        return null;
    }

    // ---------- openAccount (overloaded) ----------

    /** Opens an account that needs no extra details (Savings). */
    public Account openAccount(String type) {
        String t = normalise(type);
        if (t.equals("savings")) {
            return addAccount(new SavingsAccount(this, Account.DEFAULT_BRANCH));
        }
        if (t.equals("investment")) {
            throw new BankException("An investment account needs an initial deposit of at least BWP 500.00.");
        }
        if (t.equals("cheque")) {
            throw new BankException("A cheque account needs the employer name and employer address.");
        }
        throw new BankException("Unknown account type: " + type);
    }

    /** Opens an account with an initial deposit (Investment, or Savings with a first deposit). */
    public Account openAccount(String type, double initialDeposit) {
        String t = normalise(type);
        if (t.equals("investment")) {
            return addAccount(new InvestmentAccount(this, Account.DEFAULT_BRANCH, initialDeposit));
        }
        if (t.equals("savings")) {
            if (initialDeposit < 0) {
                throw new BankException("The initial deposit cannot be negative.");
            }
            Account savings = new SavingsAccount(this, Account.DEFAULT_BRANCH);
            if (initialDeposit > 0) {
                savings.deposit(initialDeposit, "Initial deposit");
            }
            return addAccount(savings);
        }
        if (t.equals("cheque")) {
            throw new BankException("A cheque account needs the employer name and employer address.");
        }
        throw new BankException("Unknown account type: " + type);
    }

    /** Opens a cheque account with the employer details. */
    public Account openAccount(String type, String employerName, String employerAddress) {
        if (!normalise(type).equals("cheque")) {
            throw new BankException("Employer details are only used for a cheque account.");
        }
        return addAccount(new ChequeAccount(this, Account.DEFAULT_BRANCH, employerName, employerAddress));
    }

    private Account addAccount(Account account) {
        accounts.add(account);
        return account;
    }

    /** Used by the persistence layer to attach an account loaded from the database. */
    void addRestoredAccount(Account account) {
        accounts.add(account);
    }

    /** Used by the controller to undo an account that could not be saved. */
    void removeAccount(Account account) {
        accounts.remove(account);
    }

    private String normalise(String type) {
        return type == null ? "" : type.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | Phone: %s | Employed: %s | Accounts: %d",
                customerId, getFullName(), address, phoneNumber, employed ? "Yes" : "No", accounts.size());
    }
}

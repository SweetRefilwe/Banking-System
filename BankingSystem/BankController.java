import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controller: registers customers, opens accounts and routes deposits and
 * withdrawals to the correct account. Every account action needs the customer ID,
 * so a customer can only reach their own accounts (NFR1).
 */
public class BankController {

    private final List<Customer> customers = new ArrayList<Customer>();
    private final BankRepository repository;      // null = memory only (no database)

    /** Bank that is backed by the default H2 database (throws BankException if it cannot be opened). */
    public static BankController openWithDatabase() {
        return new BankController(new BankRepository(new DatabaseManager()));
    }

    /** Memory-only bank (used by the unit tests). */
    public BankController() {
        this(null);
    }

    /** Bank that loads its data from the database now and saves every change to it. */
    public BankController(BankRepository repository) {
        this.repository = repository;
        if (repository != null) {
            customers.addAll(repository.loadAll());
        }
    }

    // ---------- customers ----------

    public Customer registerCustomer(String firstName, String surname, String address,
                                     String phoneNumber, boolean employed) {
        Customer customer = new Customer(firstName, surname, address, phoneNumber);
        customer.setEmployed(employed);
        if (repository != null) {
            repository.saveCustomer(customer);
        }
        customers.add(customer);
        return customer;
    }

    public Customer getCustomer(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new BankException("Please enter a customer ID.");
        }
        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(customerId.trim())) {
                return customer;
            }
        }
        throw new BankException("No customer found with ID " + customerId.trim() + ".");
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    // ---------- opening accounts ----------

    public Account openSavingsAccount(String customerId) {
        Customer customer = getCustomer(customerId);
        return saveNew(customer, customer.openAccount("savings"));
    }

    public Account openInvestmentAccount(String customerId, double initialDeposit) {
        Customer customer = getCustomer(customerId);
        return saveNew(customer, customer.openAccount("investment", initialDeposit));
    }

    public Account openChequeAccount(String customerId, String employerName, String employerAddress) {
        Customer customer = getCustomer(customerId);
        return saveNew(customer, customer.openAccount("cheque", employerName, employerAddress));
    }

    // ---------- transactions ----------

    public void deposit(String customerId, String accountNumber, double amount) {
        Account account = findOwnedAccount(customerId, accountNumber);
        account.deposit(amount);
        saveAccount(account);
    }

    public void deposit(String customerId, String accountNumber, double amount, String description) {
        Account account = findOwnedAccount(customerId, accountNumber);
        account.deposit(amount, description);
        saveAccount(account);
    }

    /** Polymorphism: the Account reference runs the withdraw() of the real account type. */
    public void withdraw(String customerId, String accountNumber, double amount) {
        Account account = findOwnedAccount(customerId, accountNumber);
        account.withdraw(amount);
        saveAccount(account);
    }

    // ---------- viewing ----------

    public double getBalance(String customerId, String accountNumber) {
        return findOwnedAccount(customerId, accountNumber).getBalance();
    }

    public List<Account> getAccounts(String customerId) {
        return getCustomer(customerId).getAccounts();
    }

    public List<Transaction> getTransactions(String customerId, String accountNumber) {
        return findOwnedAccount(customerId, accountNumber).getTransactions();
    }

    /** All accounts in the bank (used by the monthly interest run). */
    public List<Account> getAllAccounts() {
        List<Account> all = new ArrayList<Account>();
        for (Customer customer : customers) {
            all.addAll(customer.getAccounts());
        }
        return all;
    }


    // =====================================================================
    //  View-facing API: the boundary (JavaFX) classes use ONLY these methods.
    //  Text comes in, plain data objects go out, so the GUI never touches the
    //  domain classes and never contains business logic.
    // =====================================================================

    public CustomerInfo register(String firstName, String surname, String address, String phone,
                                 boolean employed) {
        return toInfo(registerCustomer(firstName, surname, address, phone, employed));
    }

    /** Checks that the customer exists (used by the log-in box). */
    public CustomerInfo login(String customerId) {
        return toInfo(getCustomer(customerId));
    }

    public CustomerInfo customerInfo(String customerId) {
        return toInfo(getCustomer(customerId));
    }

    /**
     * Opens a Savings, Investment or Cheque account. The controller decides what extra
     * information each type needs and validates it.
     */
    public AccountInfo openAccount(String customerId, String type, String depositText,
                                   String employerName, String employerAddress) {
        String t = (type == null) ? "" : type.trim().toLowerCase();
        Account account;
        if (t.equals("savings")) {
            account = openSavingsAccount(customerId);
        } else if (t.equals("investment")) {
            account = openInvestmentAccount(customerId, parseAmount(depositText));
        } else if (t.equals("cheque")) {
            account = openChequeAccount(customerId, employerName, employerAddress);
        } else {
            throw new BankException("Please choose an account type.");
        }
        return toInfo(account);
    }

    public AccountInfo depositFunds(String customerId, String accountNumber, String amountText,
                                    String description) {
        double amount = parseAmount(amountText);
        if (description == null || description.trim().isEmpty()) {
            deposit(customerId, accountNumber, amount);
        } else {
            deposit(customerId, accountNumber, amount, description);
        }
        return toInfo(findOwnedAccount(customerId, accountNumber));
    }

    public AccountInfo withdrawFunds(String customerId, String accountNumber, String amountText) {
        withdraw(customerId, accountNumber, parseAmount(amountText));
        return toInfo(findOwnedAccount(customerId, accountNumber));
    }

    public List<AccountInfo> accountsOf(String customerId) {
        List<AccountInfo> list = new ArrayList<AccountInfo>();
        for (Account account : getCustomer(customerId).getAccounts()) {
            list.add(toInfo(account));
        }
        return list;
    }

    public List<TransactionInfo> transactionsOf(String customerId, String accountNumber) {
        List<TransactionInfo> list = new ArrayList<TransactionInfo>();
        for (Transaction t : findOwnedAccount(customerId, accountNumber).getTransactions()) {
            list.add(new TransactionInfo(t.getTransactionId(), t.getDateTime(), t.getType().toString(),
                    t.getAmount(), t.getBalanceAfter(), t.getDescription()));
        }
        return list;
    }

    /** Sum of the balances of all the customer's accounts. */
    public double totalBalance(String customerId) {
        double total = 0;
        for (Account account : getCustomer(customerId).getAccounts()) {
            total += account.getBalance();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /** One-line description of the rules of an account type (built from the real constants). */
    public String rulesFor(String type) {
        String t = (type == null) ? "" : type.trim().toLowerCase();
        if (t.equals("investment")) {
            return String.format("Pays %.0f%% monthly interest. Minimum opening deposit is BWP %.2f.",
                    InvestmentAccount.MONTHLY_INTEREST_RATE * 100, InvestmentAccount.MINIMUM_OPENING_DEPOSIT);
        }
        if (t.equals("cheque")) {
            return "For working customers only. No interest. Deposits and withdrawals of any amount.";
        }
        return String.format("Pays %.2f%% monthly interest. Withdrawals are not allowed.",
                SavingsAccount.MONTHLY_INTEREST_RATE * 100);
    }

    /** Validates and converts the text typed into an amount field. */
    public double parseAmount(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception e) {
            throw new BankException("Please enter a valid amount, for example 250.00");
        }
    }

    private CustomerInfo toInfo(Customer c) {
        return new CustomerInfo(c.getCustomerId(), c.getFullName(), c.getAddress(), c.getPhoneNumber(),
                c.isEmployed(), c.getAccounts().size());
    }

    private AccountInfo toInfo(Account a) {
        String details = "";
        if (a instanceof ChequeAccount) {
            ChequeAccount cheque = (ChequeAccount) a;
            details = "Employer: " + cheque.getEmployerName() + ", " + cheque.getEmployerAddress();
        } else if (a instanceof InterestBearing) {
            details = String.format("Interest %.2f%% per month", ((InterestBearing) a).getInterestRate() * 100);
        }
        return new AccountInfo(a.getAccountNumber(), a.getAccountType(), a.getBranch(), a.getBalance(), details);
    }

    /** Saves the account's balance and new transactions (does nothing when there is no database). */
    public void saveAccount(Account account) {
        if (repository != null) {
            repository.saveAccount(account);
        }
    }

    /** Saves a new account; if the database refuses it, the account is removed again. */
    private Account saveNew(Customer owner, Account account) {
        if (repository != null) {
            try {
                repository.saveNewAccount(account);
            } catch (BankException e) {
                owner.removeAccount(account);
                throw e;
            }
        }
        return account;
    }

    private Account findOwnedAccount(String customerId, String accountNumber) {
        Account account = getCustomer(customerId).findAccount(accountNumber);
        if (account == null) {
            throw new BankException("Account " + accountNumber + " was not found for this customer.");
        }
        return account;
    }
}

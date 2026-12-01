import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract parent of all accounts. Holds what every account shares and declares
 * withdraw() without a body so that each account type decides its own rule
 * (abstraction, inheritance, polymorphism).
 */
public abstract class Account {

    public static final String DEFAULT_BRANCH = "Gaborone Main Branch";

    private static long nextNumber = 100001;

    private final String accountNumber;      // unique (FR4)
    private double balance;                  // private: changed only through checked methods (encapsulation)
    private final String branch;
    private final Customer owner;            // an account cannot exist without a customer (FR2)
    private final List<Transaction> transactions = new ArrayList<Transaction>();
    private YearMonth lastInterestMonth;     // makes sure interest runs once per month (NFR3)

    protected Account(Customer owner, String branch) {
        if (owner == null) {
            throw new BankException("An account cannot be created without a customer.");
        }
        this.owner = owner;
        this.branch = (branch == null || branch.trim().isEmpty()) ? DEFAULT_BRANCH : branch.trim();
        this.accountNumber = "ACC" + (nextNumber++);
        this.balance = 0.00;
    }

    /** Used when an account is loaded back from the database (keeps its saved number and balance). */
    protected Account(String accountNumber, Customer owner, String branch, double balance,
                      YearMonth lastInterestMonth) {
        if (owner == null) {
            throw new BankException("An account cannot be created without a customer.");
        }
        this.owner = owner;
        this.branch = (branch == null || branch.trim().isEmpty()) ? DEFAULT_BRANCH : branch.trim();
        this.accountNumber = accountNumber;
        this.balance = round2(balance);
        this.lastInterestMonth = lastInterestMonth;
        try {
            long number = Long.parseLong(accountNumber.replaceAll("\\D", ""));
            if (number >= nextNumber) {
                nextNumber = number + 1;      // new accounts never reuse a saved number
            }
        } catch (NumberFormatException e) {
            // account number without digits: nothing to adjust
        }
    }

    // ---------- getters ----------

    public String getAccountNumber() { return accountNumber; }
    public double getBalance()       { return balance; }
    public String getBranch()        { return branch; }
    public Customer getOwner()       { return owner; }

    public YearMonth getLastInterestMonth() { return lastInterestMonth; }

    /** Puts the saved transactions back after loading the account from the database. */
    void restoreTransactions(List<Transaction> saved) {
        transactions.clear();
        transactions.addAll(saved);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Name of the account type, e.g. "Savings". */
    public abstract String getAccountType();

    // ---------- deposit (overloaded) ----------

    /** Deposit without a description. */
    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    /** Deposit with a description (overloaded version). */
    public void deposit(double amount, String description) {
        double valid = validateAmount(amount);
        balance = round2(balance + valid);
        record(Transaction.Type.DEPOSIT, valid, cleanDescription(description, "Deposit"));
    }

    // ---------- withdraw (abstract, each type decides) ----------

    public abstract void withdraw(double amount);

    // ---------- helpers for the subclasses ----------

    /** Takes money out of the account after checking the amount and the balance. */
    protected void debit(double amount, String description) {
        double valid = validateAmount(amount);
        if (valid > balance) {
            throw new InsufficientFundsException(String.format(
                    "Insufficient funds. Available balance is BWP %.2f.", balance));
        }
        balance = round2(balance - valid);
        record(Transaction.Type.WITHDRAWAL, valid, cleanDescription(description, "Withdrawal"));
    }

    /**
     * Credits interest for a month at the given rate, once per month only.
     * @return the interest credited, or 0.00 if the month was already paid or the interest is zero
     */
    protected double creditInterest(YearMonth month, double rate) {
        if (month == null) {
            throw new BankException("The month for the interest run is required.");
        }
        if (lastInterestMonth != null && !month.isAfter(lastInterestMonth)) {
            return 0.00;   // interest already paid for this month
        }
        double interest = round2(balance * rate);
        lastInterestMonth = month;
        if (interest > 0) {
            balance = round2(balance + interest);
            record(Transaction.Type.INTEREST, interest, "Monthly interest " + month);
        }
        return interest;
    }

    private void record(Transaction.Type type, double amount, String description) {
        transactions.add(new Transaction(type, amount, description, balance));
    }

    private String cleanDescription(String description, String fallback) {
        return (description == null || description.trim().isEmpty()) ? fallback : description.trim();
    }

    /** Rejects zero, negative and invalid amounts (FR12) and rounds to 2 decimals (NFR2). */
    private double validateAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new BankException("The amount is not a valid number.");
        }
        double rounded = round2(amount);
        if (rounded <= 0) {
            throw new BankException("The amount must be greater than zero.");
        }
        return rounded;
    }

    /** Rounds to two decimal places (Pula and thebe). */
    protected static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    @Override
    public String toString() {
        return String.format("%-10s | Account: %s | Branch: %s | Holder: %s | Balance: BWP %,.2f",
                getAccountType(), accountNumber, branch, owner.getFullName(), balance);
    }
}

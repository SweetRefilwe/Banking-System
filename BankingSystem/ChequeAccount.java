import java.time.YearMonth;

/**
 * Cheque account: only for an employed customer. Stores the employer name and
 * address, allows deposits and withdrawals of any amount and pays no interest.
 */
public class ChequeAccount extends Account implements Withdrawable {

    private final String employerName;
    private final String employerAddress;

    public ChequeAccount(Customer owner, String branch, String employerName, String employerAddress) {
        super(owner, branch);
        if (!owner.isEmployed()) {
            throw new BankException("A cheque account can only be opened for a customer who is working.");
        }
        if (employerName == null || employerName.trim().isEmpty()
                || employerAddress == null || employerAddress.trim().isEmpty()) {
            throw new BankException("The employer name and employer address are required for a cheque account.");
        }
        this.employerName = employerName.trim();
        this.employerAddress = employerAddress.trim();
    }

    /** Used when the account is loaded back from the database. */
    ChequeAccount(String accountNumber, Customer owner, String branch, double balance,
                  YearMonth lastInterestMonth, String employerName, String employerAddress) {
        super(accountNumber, owner, branch, balance, lastInterestMonth);
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    public String getEmployerName()    { return employerName; }
    public String getEmployerAddress() { return employerAddress; }

    @Override
    public String getAccountType() {
        return "Cheque";
    }

    @Override
    public void withdraw(double amount) {
        debit(amount, "Withdrawal");
    }

    /** Credits a salary payment into the account. */
    public void receiveSalary(double amount) {
        deposit(amount, "Salary credit from " + employerName);
    }

    @Override
    public String toString() {
        return super.toString() + " | Employer: " + employerName + ", " + employerAddress;
    }
}

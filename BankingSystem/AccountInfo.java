/** Plain data about an account, handed from the controller to the boundary classes (no logic). */
public class AccountInfo {

    private final String accountNumber;
    private final String accountType;
    private final String branch;
    private final double balance;
    private final String details;      // e.g. "Interest 5.00% per month" or the employer of a cheque account

    public AccountInfo(String accountNumber, String accountType, String branch, double balance, String details) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.branch = branch;
        this.balance = balance;
        this.details = details;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountType()   { return accountType; }
    public String getBranch()        { return branch; }
    public double getBalance()       { return balance; }
    public String getDetails()       { return details; }
}

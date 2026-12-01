import java.time.YearMonth;

/**
 * Savings account: accepts deposits, pays 0.05% monthly interest
 * and rejects every withdrawal.
 */
public class SavingsAccount extends Account implements InterestBearing {

    public static final double MONTHLY_INTEREST_RATE = 0.0005;   // 0.05%

    public SavingsAccount(Customer owner, String branch) {
        super(owner, branch);
    }

    /** Used when the account is loaded back from the database. */
    SavingsAccount(String accountNumber, Customer owner, String branch, double balance, YearMonth lastInterestMonth) {
        super(accountNumber, owner, branch, balance, lastInterestMonth);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    /** Overrides the abstract withdraw(): a savings account never allows withdrawals. */
    @Override
    public void withdraw(double amount) {
        throw new WithdrawalNotAllowedException("Savings accounts do not allow withdrawals.");
    }

    @Override
    public double getInterestRate() {
        return MONTHLY_INTEREST_RATE;
    }

    @Override
    public double calculateInterest() {
        return round2(getBalance() * MONTHLY_INTEREST_RATE);
    }

    @Override
    public double payInterest(YearMonth month) {
        return creditInterest(month, MONTHLY_INTEREST_RATE);
    }

    @Override
    public double payInterest() {
        return payInterest(YearMonth.now());
    }
}

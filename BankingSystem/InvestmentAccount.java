import java.time.YearMonth;

/**
 * Investment account: opened with at least BWP500.00, allows deposits and
 * withdrawals, and pays 5% monthly interest.
 */
public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {

    public static final double MINIMUM_OPENING_DEPOSIT = 500.00;
    public static final double MONTHLY_INTEREST_RATE = 0.05;     // 5%

    public InvestmentAccount(Customer owner, String branch, double initialDeposit) {
        super(owner, branch);
        if (round2(initialDeposit) < MINIMUM_OPENING_DEPOSIT) {
            throw new BankException(String.format(
                    "An investment account needs an initial deposit of at least BWP %.2f.",
                    MINIMUM_OPENING_DEPOSIT));
        }
        deposit(initialDeposit, "Initial deposit");
    }

    /** Used when the account is loaded back from the database. */
    InvestmentAccount(String accountNumber, Customer owner, String branch, double balance, YearMonth lastInterestMonth) {
        super(accountNumber, owner, branch, balance, lastInterestMonth);
    }

    @Override
    public String getAccountType() {
        return "Investment";
    }

    @Override
    public void withdraw(double amount) {
        debit(amount, "Withdrawal");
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

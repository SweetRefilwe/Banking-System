import java.time.YearMonth;

/**
 * Implemented by the accounts that earn monthly interest
 * (SavingsAccount and InvestmentAccount).
 */
public interface InterestBearing {

    /** Monthly interest rate as a fraction, e.g. 0.05 means 5%. */
    double getInterestRate();

    /** Interest the account would earn on its current balance (does not change the balance). */
    double calculateInterest();

    /**
     * Credits interest for the given month. Interest is paid only once per month (NFR3).
     * @return the interest credited (0.00 if none was paid)
     */
    double payInterest(YearMonth month);

    /** Credits interest for the current month. */
    double payInterest();
}

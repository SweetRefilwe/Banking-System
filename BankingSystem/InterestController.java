import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * Controller for the "Pay monthly interest" use case (actor: Timer).
 * Polymorphism: only accounts that implement InterestBearing are paid, so cheque
 * accounts are skipped without any type checks on the account types.
 */
public class InterestController {

    private final BankController bank;

    public InterestController(BankController bank) {
        this.bank = bank;
    }

    /** Runs interest for the given month. @return how many accounts received interest */
    public int runMonthlyInterest(YearMonth month) {
        int paidCount = 0;
        for (Account account : bank.getAllAccounts()) {
            if (account instanceof InterestBearing) {
                double paid = ((InterestBearing) account).payInterest(month);
                bank.saveAccount(account);          // keep the database in step
                if (paid > 0) {
                    paidCount++;
                }
            }
        }
        return paidCount;
    }

    /**
     * Used by the interest screen: takes the month as typed text ("2026-11", empty = this month),
     * runs the interest and returns a sentence for the user.
     */
    public String runMonthlyInterestFor(String monthText) {
        YearMonth month;
        try {
            month = (monthText == null || monthText.trim().isEmpty())
                    ? YearMonth.now() : YearMonth.parse(monthText.trim());
        } catch (DateTimeParseException e) {
            throw new BankException("Please use the format yyyy-MM, for example " + YearMonth.now() + ".");
        }
        int paid = runMonthlyInterest(month);
        return "Interest for " + month + " was credited to " + paid + " account(s).\n"
                + "Running the same month again pays nothing.";
    }

    /** Runs interest for the current month. */
    public int runMonthlyInterest() {
        return runMonthlyInterest(YearMonth.now());
    }
}

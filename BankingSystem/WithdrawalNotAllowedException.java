/**
 * Thrown when a withdrawal is attempted on an account type that does not allow it
 * (the Savings account).
 */
public class WithdrawalNotAllowedException extends BankException {
    private static final long serialVersionUID = 1L;

    public WithdrawalNotAllowedException(String message) {
        super(message);
    }
}

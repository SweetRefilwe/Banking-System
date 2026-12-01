/**
 * General exception thrown when a banking rule is broken
 * (for example a negative deposit or an invalid account request).
 */
public class BankException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BankException(String message) {
        super(message);
    }
}

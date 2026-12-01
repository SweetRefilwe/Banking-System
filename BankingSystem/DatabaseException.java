/**
 * Thrown when a database (JDBC) operation fails. It extends BankException,
 * so the GUI shows the message in the normal error dialog.
 */
public class DatabaseException extends BankException {
    private static final long serialVersionUID = 1L;

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message + ": " + cause.getMessage());
        initCause(cause);
    }
}

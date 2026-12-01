import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One recorded transaction on an account: type, amount and date (NFR7).
 */
public class Transaction {

    public enum Type { DEPOSIT, WITHDRAWAL, INTEREST }

    private static int nextId = 1;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int transactionId;
    private final Type type;
    private final double amount;
    private final String description;
    private final LocalDateTime dateTime;
    private final double balanceAfter;

    public Transaction(Type type, double amount, String description, double balanceAfter) {
        this(nextId++, type, amount, description, LocalDateTime.now(), balanceAfter);
    }

    private Transaction(int transactionId, Type type, double amount, String description,
                        LocalDateTime dateTime, double balanceAfter) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.dateTime = dateTime;
        this.balanceAfter = balanceAfter;
    }

    /** Rebuilds a transaction that was loaded from the database (keeps its saved id and date). */
    static Transaction restore(int transactionId, Type type, double amount, String description,
                               LocalDateTime dateTime, double balanceAfter) {
        if (transactionId >= nextId) {
            nextId = transactionId + 1;
        }
        return new Transaction(transactionId, type, amount, description, dateTime, balanceAfter);
    }

    public int getTransactionId()      { return transactionId; }
    public Type getType()              { return type; }
    public double getAmount()          { return amount; }
    public String getDescription()     { return description; }
    public LocalDateTime getDateTime() { return dateTime; }
    public double getBalanceAfter()    { return balanceAfter; }

    @Override
    public String toString() {
        return String.format("#%-3d %s  %-10s BWP %,12.2f  Balance: BWP %,12.2f  %s",
                transactionId, dateTime.format(FORMAT), type, amount, balanceAfter, description);
    }
}

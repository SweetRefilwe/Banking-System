import java.time.LocalDateTime;

/** Plain data about a transaction, handed from the controller to the boundary classes (no logic). */
public class TransactionInfo {

    private final int transactionId;
    private final LocalDateTime dateTime;
    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String description;

    public TransactionInfo(int transactionId, LocalDateTime dateTime, String type, double amount,
                           double balanceAfter, String description) {
        this.transactionId = transactionId;
        this.dateTime = dateTime;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
    }

    public int getTransactionId()      { return transactionId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getType()            { return type; }
    public double getAmount()          { return amount; }
    public double getBalanceAfter()    { return balanceAfter; }
    public String getDescription()     { return description; }
}

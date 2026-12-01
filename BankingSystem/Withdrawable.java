/**
 * Implemented by the accounts that allow withdrawals
 * (InvestmentAccount and ChequeAccount).
 */
public interface Withdrawable {
    void withdraw(double amount);
}

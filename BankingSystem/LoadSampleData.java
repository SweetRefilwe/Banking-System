import java.time.YearMonth;

/**
 * Loads 10 sample customers (with accounts and transactions) into the database, for the
 * presentation. Run it once, BEFORE BankingApp. It does nothing if the bank already
 * holds 10 or more customers. It goes through BankController, so every business rule applies.
 */
public class LoadSampleData {

    public static void main(String[] args) {
        BankController bank = BankController.openWithDatabase();
        if (bank.getCustomers().size() >= 10) {
            System.out.println("The database already holds " + bank.getCustomers().size()
                    + " customers. Nothing was added.");
            return;
        }

        // 1
        Customer c = add(bank, "Thabo", "Molefe", "Plot 1021, Gaborone", "71234501", true);
        savings(bank, c, 2500.00);
        invest(bank, c, 5000.00);
        cheque(bank, c, "Debswana Diamond Company", "Orapa House, Gaborone", 18000.00, 1200.00);
        // 2
        c = add(bank, "Neo", "Kgosi", "Plot 77, Maun", "72234502", false);
        savings(bank, c, 800.00);
        // 3
        c = add(bank, "Lorato", "Mokgosi", "Plot 310, Francistown", "73234503", true);
        cheque(bank, c, "Choppies Enterprises", "Plot 2, Francistown", 9500.00, 600.00);
        savings(bank, c, 1500.00);
        // 4
        c = add(bank, "Kagiso", "Seretse", "Ward 4, Palapye", "74234504", false);
        invest(bank, c, 1500.00);
        // 5
        c = add(bank, "Boitumelo", "Dube", "Plot 55, Serowe", "75234505", true);
        cheque(bank, c, "Botswana Power Corporation", "Plot 9, Serowe", 12000.00, 2500.00);
        // 6
        c = add(bank, "Tebogo", "Ramotswe", "Plot 18, Lobatse", "76234506", false);
        savings(bank, c, 300.00);
        invest(bank, c, 750.00);
        // 7
        c = add(bank, "Mpho", "Mogapi", "Plot 6, Kasane", "77234507", true);
        cheque(bank, c, "Chobe Safari Lodge", "Kazungula Road, Kasane", 7800.00, 300.00);
        invest(bank, c, 2000.00);
        // 8
        c = add(bank, "Onkabetse", "Motsumi", "Ward 7, Molepolole", "71234508", false);
        savings(bank, c, 1200.00);
        // 9
        c = add(bank, "Naledi", "Tau", "Plot 140, Selebi-Phikwe", "72234509", true);
        cheque(bank, c, "Kalahari Mining (Pty) Ltd", "Industrial Area, Selebi-Phikwe", 15000.00, 4000.00);
        savings(bank, c, 600.00);
        // 10
        c = add(bank, "Refilwe", "Sebego", "Plot 33, Mochudi", "73234510", false);
        invest(bank, c, 10000.00);
        savings(bank, c, 450.00);

        // interest for last month, so the history also shows INTEREST transactions
        int paid = new InterestController(bank).runMonthlyInterest(YearMonth.now().minusMonths(1));

        int accounts = 0;
        int transactions = 0;
        for (Customer customer : bank.getCustomers()) {
            for (Account account : customer.getAccounts()) {
                accounts++;
                transactions += account.getTransactions().size();
            }
        }
        System.out.println("Sample data loaded: " + bank.getCustomers().size() + " customers, "
                + accounts + " accounts, " + transactions + " transactions "
                + "(interest credited to " + paid + " accounts).");
        System.out.println("Customer IDs: " + bank.getCustomers().get(0).getCustomerId() + " to "
                + bank.getCustomers().get(bank.getCustomers().size() - 1).getCustomerId());
    }

    private static Customer add(BankController bank, String first, String surname, String address,
                                String phone, boolean employed) {
        return bank.registerCustomer(first, surname, address, phone, employed);
    }

    private static void savings(BankController bank, Customer c, double deposit) {
        Account a = bank.openSavingsAccount(c.getCustomerId());
        bank.deposit(c.getCustomerId(), a.getAccountNumber(), deposit, "Opening deposit");
    }

    private static void invest(BankController bank, Customer c, double deposit) {
        bank.openInvestmentAccount(c.getCustomerId(), deposit);
    }

    private static void cheque(BankController bank, Customer c, String employer, String employerAddress,
                               double salary, double withdrawal) {
        Account a = bank.openChequeAccount(c.getCustomerId(), employer, employerAddress);
        bank.deposit(c.getCustomerId(), a.getAccountNumber(), salary, "Salary credit");
        bank.withdraw(c.getCustomerId(), a.getAccountNumber(), withdrawal);
    }
}

import java.time.YearMonth;

/**
 * Plain Java test runner for the unit test cases UT01 - UT17 in the documentation
 * (plus two extra checks). It needs no JUnit library, so it runs straight in jGRASP.
 * Run this class and copy the PASS / FAIL results into the Status column.
 */
public class BankingTests {

    private static int passed = 0;
    private static int failed = 0;

    private interface Action { void run(); }

    public static void main(String[] args) {
        runAll();
    }

    /** Runs every business-rule test, prints the results and returns the number of failures. */
    public static int runAll() {
        passed = 0;
        failed = 0;
        System.out.println("BANKING SYSTEM - UNIT TEST RESULTS");
        System.out.println("==================================");

        ut01(); ut02(); ut03(); ut04(); ut05(); ut06();
        ut07(); ut08(); ut09(); ut10(); ut11(); ut12();
        ut13(); ut14(); ut15(); ut16(); ut17();
        extra18(); extra19(); extra20(); extra21(); extra22();

        System.out.println("==================================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        return failed;
    }

    // ---------- helpers ----------

    private static void check(String id, String description, boolean ok) {
        if (ok) { passed++; } else { failed++; }
        System.out.println(id + "  " + (ok ? "PASS" : "FAIL") + "  " + description);
    }

    private static boolean same(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static boolean throwsException(Class<? extends Exception> type, Action action) {
        try {
            action.run();
            return false;
        } catch (Exception e) {
            return type.isInstance(e);
        }
    }

    private static Customer newCustomer() {
        return new Customer("Thabo", "Molefe", "Gaborone");
    }

    // ---------- UT01 - UT17 ----------

    private static void ut01() {
        Customer a = newCustomer();
        Customer b = new Customer("Neo", "Kgosi", "Francistown");
        check("UT01", "Register a customer (unique customerId)",
                a.getCustomerId() != null && !a.getCustomerId().equals(b.getCustomerId())
                        && a.getFirstName().equals("Thabo") && a.getSurname().equals("Molefe"));
    }

    private static void ut02() {
        Customer c = newCustomer();
        Account s = c.openAccount("savings");
        check("UT02", "Open a savings account (balance 0.00, linked to customer)",
                s instanceof SavingsAccount && same(s.getBalance(), 0.00)
                        && s.getOwner() == c && c.getAccounts().contains(s));
    }

    private static void ut03() {
        Customer c = newCustomer();
        Account a = c.openAccount("investment", 500.00);
        check("UT03", "Open investment account with BWP500.00",
                a instanceof InvestmentAccount && same(a.getBalance(), 500.00));
    }

    private static void ut04() {
        final Customer c = newCustomer();
        boolean rejected = throwsException(BankException.class, new Action() {
            public void run() { c.openAccount("investment", 499.99); }
        });
        check("UT04", "Investment below BWP500.00 rejected, no account created",
                rejected && c.getAccounts().isEmpty());
    }

    private static void ut05() {
        Customer c = newCustomer();
        c.setEmployed(true);
        Account a = c.openAccount("cheque", "ABC Ltd", "Plot 12, Gaborone");
        check("UT05", "Open cheque account for employed customer",
                a instanceof ChequeAccount
                        && ((ChequeAccount) a).getEmployerName().equals("ABC Ltd")
                        && ((ChequeAccount) a).getEmployerAddress().equals("Plot 12, Gaborone"));
    }

    private static void ut06() {
        final Customer c = newCustomer();          // not employed
        boolean rejected = throwsException(BankException.class, new Action() {
            public void run() { c.openAccount("cheque", "ABC Ltd", "Plot 12, Gaborone"); }
        });
        check("UT06", "Cheque account for unemployed customer rejected",
                rejected && c.getAccounts().isEmpty());
    }

    private static void ut07() {
        Account s = newCustomer().openAccount("savings");
        s.deposit(1000.00);
        check("UT07", "Deposit 1000.00 into savings", same(s.getBalance(), 1000.00));
    }

    private static void ut08() {
        final Account s = newCustomer().openAccount("savings");
        s.deposit(100.00);
        boolean zero = throwsException(BankException.class, new Action() {
            public void run() { s.deposit(0.00); }
        });
        boolean negative = throwsException(BankException.class, new Action() {
            public void run() { s.deposit(-50.00); }
        });
        check("UT08", "Zero and negative deposits rejected, balance unchanged",
                zero && negative && same(s.getBalance(), 100.00));
    }

    private static void ut09() {
        Account s = newCustomer().openAccount("savings");
        s.deposit(250.00, "Gift");
        Transaction last = s.getTransactions().get(s.getTransactions().size() - 1);
        check("UT09", "Overloaded deposit(250.00, \"Gift\") saves the description",
                same(s.getBalance(), 250.00) && last.getDescription().equals("Gift"));
    }

    private static void ut10() {
        final Account s = newCustomer().openAccount("savings");
        s.deposit(1000.00);
        boolean rejected = throwsException(WithdrawalNotAllowedException.class, new Action() {
            public void run() { s.withdraw(100.00); }
        });
        check("UT10", "Withdraw from savings rejected, balance stays 1000.00",
                rejected && same(s.getBalance(), 1000.00));
    }

    private static void ut11() {
        Account a = newCustomer().openAccount("investment", 1000.00);
        a.withdraw(200.00);
        check("UT11", "Withdraw 200.00 from investment (balance 800.00)", same(a.getBalance(), 800.00));
    }

    private static void ut12() {
        Customer c = newCustomer();
        c.setEmployed(true);
        final Account cheque = c.openAccount("cheque", "ABC Ltd", "Plot 12, Gaborone");
        cheque.deposit(300.00);
        boolean rejected = throwsException(InsufficientFundsException.class, new Action() {
            public void run() { cheque.withdraw(500.00); }
        });
        check("UT12", "Withdraw more than balance rejected, balance stays 300.00",
                rejected && same(cheque.getBalance(), 300.00));
    }

    private static void ut13() {
        Account s = newCustomer().openAccount("savings");
        s.deposit(1000.00);
        double interest = ((InterestBearing) s).payInterest();
        check("UT13", "Savings interest 0.50, balance 1000.50",
                same(interest, 0.50) && same(s.getBalance(), 1000.50));
    }

    private static void ut14() {
        Account a = newCustomer().openAccount("investment", 1000.00);
        double interest = ((InterestBearing) a).payInterest();
        check("UT14", "Investment interest 50.00, balance 1050.00",
                same(interest, 50.00) && same(a.getBalance(), 1050.00));
    }

    private static void ut15() {
        Customer c = newCustomer();
        c.setEmployed(true);
        Account cheque = c.openAccount("cheque", "ABC Ltd", "Plot 12, Gaborone");
        cheque.deposit(1000.00);
        BankController bank = new BankController();
        Customer registered = bank.registerCustomer("Neo", "Kgosi", "Maun", "71234567", true);
        Account bankCheque = bank.openChequeAccount(registered.getCustomerId(), "XYZ Ltd", "Plot 5, Maun");
        bankCheque.deposit(1000.00);
        new InterestController(bank).runMonthlyInterest();
        check("UT15", "No interest on a cheque account (balance stays 1000.00)",
                !(cheque instanceof InterestBearing) && same(bankCheque.getBalance(), 1000.00));
    }

    private static void ut16() {
        Customer c = newCustomer();
        c.setEmployed(true);
        c.openAccount("savings");
        c.openAccount("investment", 500.00);
        c.openAccount("cheque", "ABC Ltd", "Plot 12, Gaborone");
        boolean allLinked = true;
        for (Account a : c.getAccounts()) {
            if (a.getOwner() != c) { allLinked = false; }
        }
        check("UT16", "Customer holds savings, investment and cheque accounts",
                c.getAccounts().size() == 3 && allLinked);
    }

    private static void ut17() {
        final Account a = newCustomer().openAccount("savings");   // Account reference, SavingsAccount object
        boolean rejected = throwsException(WithdrawalNotAllowedException.class, new Action() {
            public void run() { a.withdraw(10.00); }
        });
        check("UT17", "Polymorphic withdraw runs the SavingsAccount version and rejects", rejected);
    }

    // ---------- extra checks ----------

    private static void extra18() {
        Account s = newCustomer().openAccount("savings");
        s.deposit(1000.00);
        InterestBearing ib = (InterestBearing) s;
        YearMonth month = YearMonth.of(2026, 11);
        ib.payInterest(month);
        double second = ib.payInterest(month);
        check("EX18", "Interest is paid only once per month (NFR3)",
                same(second, 0.00) && same(s.getBalance(), 1000.50));
    }

    private static void extra19() {
        final BankController bank = new BankController();
        Customer a = bank.registerCustomer("Thabo", "Molefe", "Gaborone", "71111111", false);
        final Customer b = bank.registerCustomer("Neo", "Kgosi", "Maun", "72222222", false);
        final Account accountOfA = bank.openSavingsAccount(a.getCustomerId());
        boolean blocked = throwsException(BankException.class, new Action() {
            public void run() { bank.deposit(b.getCustomerId(), accountOfA.getAccountNumber(), 100.00); }
        });
        check("EX19", "A customer cannot use another customer's account (NFR1)",
                blocked && same(accountOfA.getBalance(), 0.00));
    }

    private static void extra20() {
        BankController bank = new BankController();
        CustomerInfo c = bank.register("Neo", "Kgosi", "Maun", "72222222", true);
        AccountInfo inv = bank.openAccount(c.getCustomerId(), "Investment", "1000", "", "");
        AccountInfo cheque = bank.openAccount(c.getCustomerId(), "Cheque", "", "ABC Ltd", "Plot 12, Maun");
        AccountInfo after = bank.depositFunds(c.getCustomerId(), cheque.getAccountNumber(), "300.00", "Salary");
        AccountInfo reduced = bank.withdrawFunds(c.getCustomerId(), inv.getAccountNumber(), "200");
        check("EX20", "Controller (text in, data objects out): register, open, deposit, withdraw",
                inv.getAccountType().equals("Investment") && cheque.getDetails().contains("ABC Ltd")
                        && same(after.getBalance(), 300.00) && same(reduced.getBalance(), 800.00)
                        && bank.accountsOf(c.getCustomerId()).size() == 2);
    }

    private static void extra21() {
        final BankController bank = new BankController();
        final CustomerInfo c = bank.register("Neo", "Kgosi", "Maun", "72222222", false);
        bank.openAccount(c.getCustomerId(), "Savings", "", "", "");
        AccountInfo inv = bank.openAccount(c.getCustomerId(), "Investment", "500", "", "");
        boolean total = same(bank.totalBalance(c.getCustomerId()), 500.00);
        final String number = inv.getAccountNumber();
        boolean badAmount = throwsException(BankException.class, new Action() {
            public void run() { bank.depositFunds(c.getCustomerId(), number, "abc", ""); }
        });
        boolean unemployedCheque = throwsException(BankException.class, new Action() {
            public void run() { bank.openAccount(c.getCustomerId(), "Cheque", "", "ABC", "Plot 1"); }
        });
        check("EX21", "Controller validates input: total balance, bad amount text, cheque for unemployed",
                total && badAmount && unemployedCheque && bank.rulesFor("Investment").contains("500.00"));
    }

    private static void extra22() {
        BankController bank = new BankController();
        CustomerInfo c = bank.register("Neo", "Kgosi", "Maun", "72222222", false);
        AccountInfo s = bank.openAccount(c.getCustomerId(), "Savings", "", "", "");
        bank.depositFunds(c.getCustomerId(), s.getAccountNumber(), "1000", "");
        String message = new InterestController(bank).runMonthlyInterestFor("2026-11");
        boolean credited = same(bank.accountsOf(c.getCustomerId()).get(0).getBalance(), 1000.50);
        boolean again = message.contains("1 account");
        boolean badMonth = false;
        try {
            new InterestController(bank).runMonthlyInterestFor("November");
        } catch (BankException e) {
            badMonth = true;
        }
        check("EX22", "Interest screen text input: month parsed by the controller, bad month rejected",
                credited && again && badMonth);
    }
}

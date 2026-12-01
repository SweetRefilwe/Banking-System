import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * INTEGRATION TEST - the whole system as one: it starts the real JavaFX application, then
 * "clicks" through the screens (boundary classes -> BankController -> core model -> JDBC DAOs)
 * and, after every step, reads the H2 database directly with plain SQL to prove the change was saved.
 *
 * Needs JavaFX (same setup as BankingApp) and lib/h2.jar. It uses a temporary in-memory
 * database, so your real data in the "data" folder is not touched. A window opens while it runs.
 * The results are printed and saved in integration_test_results.txt.
 */
public class IntegrationTest {

    private static Stage main;
    private static DatabaseManager db;
    private static final List<String> dialogs = Collections.synchronizedList(new ArrayList<String>());
    private static final List<String> report = new ArrayList<String>();
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.setProperty("bank.db.url", "jdbc:h2:mem:integration;DB_CLOSE_DELAY=-1");
        db = new DatabaseManager();

        startDialogCloser();
        Thread fx = new Thread(new Runnable() {
            public void run() { Application.launch(BankingApp.class); }
        });
        fx.setDaemon(true);
        fx.start();
        waitForWindow();

        log("INTEGRATION TEST - GUI -> Controller -> Core model -> JDBC -> H2 database");
        log("Started: " + LocalDateTime.now().withNano(0));
        log("==========================================================================");

        try {
            run();
        } catch (Throwable t) {
            failed++;
            log("ABORTED  " + t);
            t.printStackTrace();
        }

        log("==========================================================================");
        log("Passed: " + passed + "   Failed: " + failed);
        try (PrintWriter out = new PrintWriter("integration_test_results.txt")) {
            for (String line : report) {
                out.println(line);
            }
        }
        Platform.exit();
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ the test flow

    private static void run() throws Exception {
        // IT01 - start state
        check("IT01", "Start-up: only the Register screen is open",
                states().equals("open,locked,locked,locked,locked,locked"));

        // IT02 - register through the GUI
        onFx(() -> {
            List<TextField> f = fields();
            f.get(0).setText("Thabo");
            f.get(1).setText("Molefe");
            f.get(2).setText("Plot 1021, Gaborone");
            f.get(3).setText("71234567");
            ((CheckBox) form().lookup(".check-box")).setSelected(true);
            primary().fire();
        });
        String customerId = sql("SELECT customer_id FROM customers WHERE surname = 'Molefe'");
        check("IT02", "Register (GUI) -> customer row saved in the database (employed = TRUE)",
                customerId != null && lastDialog().contains("Registration successful")
                        && sql("SELECT employed FROM customers WHERE customer_id = ?", customerId).equals("TRUE"));

        // IT03 - gating after registration
        check("IT03", "After registration: Open account is unlocked, Deposit/Withdraw/Balances are locked",
                states().equals("open,open,locked,locked,locked,locked"));

        // IT04 - first account (investment) through the GUI
        onFx(() -> {
            openAccountType("Investment");
            fields().get(0).setText("1000");
            primary().fire();
        });
        String investment = sql("SELECT account_number FROM accounts WHERE customer_id = ? AND account_type = 'INVESTMENT'", customerId);
        check("IT04", "Open Investment BWP1000 (GUI) -> account row + initial deposit transaction saved",
                investment != null && money(sql("SELECT balance FROM accounts WHERE account_number = ?", investment), "1000.00")
                        && sql("SELECT COUNT(*) FROM transactions WHERE account_number = ? AND transaction_type = 'DEPOSIT'", investment).equals("1"));
        check("IT05", "First account opened: the GUI jumps to Balances and unlocks every screen",
                pageTitle().equals("Balances and transactions") && states().equals("open,open,open,open,open,open"));

        // IT06 - rejected investment below the minimum
        onFx(() -> { navigate(1); openAccountType("Investment"); fields().get(0).setText("400"); primary().fire(); });
        check("IT06", "Investment below BWP500 is rejected and nothing is saved",
                lastDialog().contains("at least BWP 500.00")
                        && sql("SELECT COUNT(*) FROM accounts WHERE customer_id = ? AND account_type = 'INVESTMENT'", customerId).equals("1"));

        // IT07 - savings and cheque
        onFx(() -> { openAccountType("Savings"); primary().fire(); });
        onFx(() -> {
            openAccountType("Cheque");
            fields().get(1).setText("ABC Ltd");
            fields().get(2).setText("Plot 12, Gaborone");
            primary().fire();
        });
        String savings = sql("SELECT account_number FROM accounts WHERE customer_id = ? AND account_type = 'SAVINGS'", customerId);
        String cheque = sql("SELECT account_number FROM accounts WHERE customer_id = ? AND account_type = 'CHEQUE'", customerId);
        check("IT07", "Open Savings and Cheque (GUI) -> customer holds 3 accounts; employer saved",
                savings != null && cheque != null
                        && sql("SELECT employer_name FROM accounts WHERE account_number = ?", cheque).equals("ABC Ltd"));

        // IT08 - deposit
        onFx(() -> {
            navigate(2);
            selectAccount("Savings");
            fields().get(0).setText("250");
            fields().get(1).setText("Gift");
            primary().fire();
        });
        check("IT08", "Deposit BWP250 into Savings (GUI) -> balance 250.00 and DEPOSIT row 'Gift' saved",
                money(sql("SELECT balance FROM accounts WHERE account_number = ?", savings), "250.00")
                        && sql("SELECT COUNT(*) FROM transactions WHERE account_number = ? AND description = 'Gift'", savings).equals("1"));

        // IT09 - withdraw
        onFx(() -> {
            navigate(3);
            selectAccount("Investment");
            fields().get(0).setText("200");
            primary().fire();
        });
        check("IT09", "Withdraw BWP200 from Investment (GUI) -> balance 800.00 and WITHDRAWAL row saved",
                money(sql("SELECT balance FROM accounts WHERE account_number = ?", investment), "800.00")
                        && sql("SELECT COUNT(*) FROM transactions WHERE account_number = ? AND transaction_type = 'WITHDRAWAL'", investment).equals("1"));

        // IT10 / IT11 - rules enforced
        onFx(() -> { selectAccount("Savings"); fields().get(0).setText("10"); primary().fire(); });
        check("IT10", "Withdraw from Savings is rejected; database unchanged",
                lastDialog().contains("do not allow withdrawals")
                        && money(sql("SELECT balance FROM accounts WHERE account_number = ?", savings), "250.00")
                        && sql("SELECT COUNT(*) FROM transactions WHERE account_number = ?", savings).equals("1"));
        onFx(() -> { selectAccount("Cheque"); fields().get(0).setText("50"); primary().fire(); });
        check("IT11", "Withdraw more than the balance (Cheque, balance 0) is rejected; database unchanged",
                lastDialog().contains("Insufficient funds")
                        && money(sql("SELECT balance FROM accounts WHERE account_number = ?", cheque), "0.00"));

        // IT12 - invalid input
        onFx(() -> { selectAccount("Investment"); fields().get(0).setText("abc"); primary().fire(); });
        check("IT12", "Invalid amount text is rejected by the controller; database unchanged",
                lastDialog().contains("valid amount")
                        && money(sql("SELECT balance FROM accounts WHERE account_number = ?", investment), "800.00"));

        // IT13 - month-end interest, twice
        onFx(() -> { navigate(5); fields().get(0).setText("2026-11"); primary().fire(); });
        boolean firstRun = money(sql("SELECT balance FROM accounts WHERE account_number = ?", investment), "840.00")
                && money(sql("SELECT balance FROM accounts WHERE account_number = ?", savings), "250.13")
                && money(sql("SELECT balance FROM accounts WHERE account_number = ?", cheque), "0.00");
        onFx(() -> primary().fire());           // same month again
        boolean secondRun = money(sql("SELECT balance FROM accounts WHERE account_number = ?", investment), "840.00")
                && sql("SELECT COUNT(*) FROM transactions WHERE transaction_type = 'INTEREST'").equals("2");
        check("IT13", "Month-end interest (GUI): Investment 5% = 840.00, Savings 0.05% = 250.13, Cheque none; second run pays nothing",
                firstRun && secondRun);

        // IT14 - balances screen
        onFx(() -> navigate(4));
        String total = ((Label) main.getScene().getRoot().lookup(".stat-value")).getText();
        check("IT14", "Balances screen shows the total of all accounts (BWP 1,090.13)", total.equals("BWP 1,090.13"));

        // IT15 - restart: a brand new controller loads everything back from the database
        BankController restarted = BankController.openWithDatabase();
        Customer back = restarted.getCustomer(customerId);
        check("IT15", "Restart: a new controller loads the 3 accounts, balances and history from the database",
                back.getAccounts().size() == 3
                        && Math.abs(back.findAccount(investment).getBalance() - 840.00) < 0.001
                        && back.findAccount(investment).getTransactions().size() == 3);

        // IT16 - log out
        onFx(() -> ((Button) main.getScene().getRoot().lookup(".secondary")).fire());
        check("IT16", "Log out: every screen except Register is locked again",
                states().equals("open,locked,locked,locked,locked,locked"));
    }

    // ------------------------------------------------------------------ GUI helpers

    private static javafx.scene.Parent root()       { return main.getScene().getRoot(); }
    private static Node form()                      { return root().lookup(".form-grid"); }
    private static Button primary()                 { return (Button) form().lookup(".primary"); }
    private static String pageTitle()               { return ((Label) root().lookup(".page-title")).getText(); }

    private static List<TextField> fields() {
        List<TextField> list = new ArrayList<TextField>();
        for (Node n : form().lookupAll(".text-field")) {
            list.add((TextField) n);
        }
        return list;
    }

    private static List<Button> navButtons() {
        List<Button> list = new ArrayList<Button>();
        for (Node n : root().lookupAll(".nav-button")) {
            list.add((Button) n);
        }
        return list;
    }

    private static void navigate(int index) {
        navButtons().get(index).fire();
    }

    @SuppressWarnings("unchecked")
    private static void openAccountType(String type) {
        ((ComboBox<String>) form().lookup(".combo-box")).setValue(type);
    }

    @SuppressWarnings("unchecked")
    private static void selectAccount(String type) {
        ComboBox<AccountInfo> box = (ComboBox<AccountInfo>) form().lookup(".combo-box");
        for (AccountInfo a : box.getItems()) {
            if (a.getAccountType().equals(type)) {
                box.setValue(a);
            }
        }
    }

    /** "open,locked,..." for the six navigation buttons. */
    private static String states() throws Exception {
        final StringBuilder sb = new StringBuilder();
        onFx(() -> {
            for (Button b : navButtons()) {
                if (sb.length() > 0) {
                    sb.append(",");
                }
                sb.append(b.isDisabled() ? "locked" : "open");
            }
        });
        return sb.toString();
    }

    /** Runs code on the JavaFX thread and waits until it is finished (dialogs are closed automatically). */
    private static void onFx(final Runnable task) throws Exception {
        final CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(new Runnable() {
            public void run() {
                try {
                    task.run();
                } catch (Throwable t) {
                    t.printStackTrace();
                } finally {
                    done.countDown();
                }
            }
        });
        if (!done.await(20, TimeUnit.SECONDS)) {
            throw new IllegalStateException("The GUI did not respond");
        }
        Thread.sleep(150);
    }

    /** Closes every pop-up dialog by itself and remembers its text. */
    private static void startDialogCloser() {
        Thread closer = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(150);
                    } catch (InterruptedException e) {
                        return;
                    }
                    try {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                for (Window w : new ArrayList<Window>(Window.getWindows())) {
                                    if (w.isShowing() && w.getScene() != null
                                            && w.getScene().getRoot() instanceof DialogPane) {
                                        dialogs.add(((DialogPane) w.getScene().getRoot()).getContentText());
                                        w.hide();
                                    }
                                }
                            }
                        });
                    } catch (IllegalStateException toolkitNotStartedYet) {
                        // try again on the next round
                    }
                }
            }
        });
        closer.setDaemon(true);
        closer.start();
    }

    private static void waitForWindow() throws Exception {
        for (int i = 0; i < 80 && main == null; i++) {
            Thread.sleep(250);
            try {
                final CountDownLatch latch = new CountDownLatch(1);
                Platform.runLater(new Runnable() {
                    public void run() {
                        for (Window w : Window.getWindows()) {
                            if (w instanceof Stage && w.isShowing() && !(w.getScene().getRoot() instanceof DialogPane)) {
                                main = (Stage) w;
                            }
                        }
                        latch.countDown();
                    }
                });
                latch.await(2, TimeUnit.SECONDS);
            } catch (IllegalStateException toolkitNotStartedYet) {
                // try again
            }
        }
        if (main == null) {
            throw new IllegalStateException("The application window did not open");
        }
    }

    private static String lastDialog() {
        synchronized (dialogs) {
            return dialogs.isEmpty() ? "" : dialogs.get(dialogs.size() - 1);
        }
    }

    // ------------------------------------------------------------------ database helpers (plain JDBC)

    /** Runs a query directly on the database and returns the first value as text (null if no row). */
    private static String sql(String query, Object... params) throws Exception {
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private static boolean money(String actual, String expected) {
        return actual != null && new BigDecimal(actual).compareTo(new BigDecimal(expected)) == 0;
    }

    // ------------------------------------------------------------------ reporting

    private static void check(String id, String description, boolean ok) {
        if (ok) { passed++; } else { failed++; }
        log(id + "  " + (ok ? "PASS" : "FAIL") + "  " + description);
    }

    private static void log(String line) {
        System.out.println(line);
        report.add(line);
    }
}

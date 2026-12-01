import java.util.LinkedHashMap;
import java.util.Map;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main class of the Banking System (JavaFX GUI).
 * Run this class in jGRASP to start the program.
 *
 * Screen access rules:
 *   - nobody logged in          : only "Register" is open
 *   - logged in, no account yet : "Register" and "Open account" are open
 *   - logged in with an account : every screen is open
 */
public class BankingApp extends Application {

    private FormContext ctx;

    private final Map<String, Button> navButtons = new LinkedHashMap<String, Button>();
    private final Map<String, Node> pages = new LinkedHashMap<String, Node>();
    private final Map<String, String[]> pageText = new LinkedHashMap<String, String[]>();
    private final StackPane pageArea = new StackPane();
    private final Label pageTitle = new Label();
    private final Label pageSubtitle = new Label();
    private final Label hint = new Label();

    private final Label sessionTitle = new Label();
    private final Label sessionName = new Label();
    private final Label sessionId = new Label();
    private final TextField idField = new TextField();
    private final Button loginButton = new Button("Log in");
    private final Button logoutButton = new Button("Log out");

    private DepositForm depositForm;
    private WithdrawForm withdrawForm;
    private BalanceView balanceView;
    private String currentPage = "register";

    @Override
    public void start(Stage stage) {
        BankController bank = createBank();
        ctx = new FormContext(bank, new InterestController(bank));

        depositForm = new DepositForm(ctx);
        withdrawForm = new WithdrawForm(ctx);
        balanceView = new BalanceView(ctx);

        addPage("register", "Register", "Register a customer",
                "Create a customer profile to start banking with us.", card(new RegistrationForm(ctx)));
        addPage("open", "Open account", "Open an account",
                "Choose a Savings, Investment or Cheque account.", card(new OpenAccountForm(ctx)));
        addPage("deposit", "Deposit", "Deposit funds",
                "Add money to any account you hold.", card(depositForm));
        addPage("withdraw", "Withdraw", "Withdraw funds",
                "Take money out of an Investment or Cheque account.", card(withdrawForm));
        addPage("balances", "Balances", "Balances and transactions",
                "Every account you hold and its transaction history.", balanceView);
        addPage("interest", "Month-end interest", "Month-end interest",
                "Credit the monthly interest to Savings and Investment accounts.", card(new InterestForm(ctx)));

        ctx.setNavigator(key -> showPage(key));
        ctx.setRefreshAction(new Runnable() {
            public void run() {
                refreshForms();
                updateAccess();
                updateSession();
            }
        });

        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildMain());

        Scene scene = new Scene(root, 1120, 740);
        Theme.apply(scene);
        stage.setTitle("Banking System");
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.setScene(scene);

        showPage("register");
        updateAccess();
        updateSession();
        stage.show();
    }

    /** Opens the H2 database; if that fails the program still runs, but nothing is saved. */
    private BankController createBank() {
        try {
            return BankController.openWithDatabase();
        } catch (BankException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Database not available");
            alert.setHeaderText(null);
            alert.setContentText("The database could not be opened, so this session will NOT be saved.\n\n"
                    + e.getMessage());
            String css = Theme.stylesheet();
            if (!css.isEmpty()) {
                alert.getDialogPane().getStylesheets().add(css);
            }
            alert.showAndWait();
            return new BankController();
        }
    }

    // ---------- building the window ----------

    private void addPage(String key, String navText, String title, String subtitle, Node page) {
        pages.put(key, page);
        pageText.put(key, new String[] { title, subtitle });

        Button button = new Button(navText);
        button.getStyleClass().add("nav-button");
        button.setOnAction(e -> showPage(key));
        navButtons.put(key, button);
    }

    /** Puts a form inside a white card. */
    private Node card(Node form) {
        VBox card = new VBox(form);
        card.getStyleClass().add("card");
        card.setMaxWidth(720);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane.setAlignment(card, Pos.TOP_LEFT);
        return card;
    }

    private VBox buildSidebar() {
        Label brand = new Label("Banking System");
        brand.getStyleClass().add("brand");
        brand.setWrapText(true);
        Label brandSub = new Label("Amounts in Botswana Pula (BWP)");
        brandSub.getStyleClass().add("brand-sub");
        brandSub.setWrapText(true);
        VBox brandBox = new VBox(2, brand, brandSub);
        brandBox.setPadding(new Insets(0, 0, 18, 6));

        VBox nav = new VBox(6);
        nav.getChildren().addAll(navButtons.values());

        hint.getStyleClass().add("sidebar-hint");
        hint.setWrapText(true);
        hint.setPadding(new Insets(10, 6, 0, 6));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox sidebar = new VBox(0, brandBox, nav, hint, spacer, buildSessionCard());
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(24, 20, 20, 20));
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        return sidebar;
    }

    private VBox buildSessionCard() {
        sessionTitle.getStyleClass().add("session-title");
        sessionName.getStyleClass().add("session-name");
        sessionId.getStyleClass().add("session-id");

        idField.setPromptText("Customer ID, e.g. CUS001");
        loginButton.getStyleClass().add("primary");
        logoutButton.getStyleClass().add("secondary");
        loginButton.setOnAction(e -> login());
        idField.setOnAction(e -> login());
        logoutButton.setOnAction(e -> {
            ctx.currentCustomerIdProperty().set("");
            ctx.refreshAll();
        });

        VBox card = new VBox(8, sessionTitle, sessionName, sessionId, idField, loginButton, logoutButton);
        card.getStyleClass().add("session-card");
        return card;
    }

    private VBox buildMain() {
        pageTitle.getStyleClass().add("page-title");
        pageSubtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(2, pageTitle, pageSubtitle);

        VBox.setVgrow(pageArea, Priority.ALWAYS);
        VBox main = new VBox(20, header, pageArea);
        main.setPadding(new Insets(28, 32, 28, 32));
        return main;
    }

    // ---------- behaviour ----------

    private void showPage(String key) {
        Button button = navButtons.get(key);
        if (button == null || button.isDisabled()) {
            return;
        }
        currentPage = key;
        pageArea.getChildren().setAll(pages.get(key));
        pageTitle.setText(pageText.get(key)[0]);
        pageSubtitle.setText(pageText.get(key)[1]);
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("active");
            if (entry.getKey().equals(key)) {
                entry.getValue().getStyleClass().add("active");
            }
        }
        refreshForms();
    }

    private void refreshForms() {
        depositForm.refresh();
        withdrawForm.refresh();
        balanceView.refresh();
    }

    /** Decides which screens are open (see the rules at the top of this class). */
    private void updateAccess() {
        String id = ctx.getCustomerId();
        boolean loggedIn = !id.isEmpty();
        boolean hasAccount = false;
        if (loggedIn) {
            try {
                hasAccount = !ctx.bank().accountsOf(id).isEmpty();
            } catch (BankException e) {
                loggedIn = false;
            }
        }

        navButtons.get("register").setDisable(false);
        navButtons.get("open").setDisable(!loggedIn);
        navButtons.get("deposit").setDisable(!hasAccount);
        navButtons.get("withdraw").setDisable(!hasAccount);
        navButtons.get("balances").setDisable(!hasAccount);
        navButtons.get("interest").setDisable(!hasAccount);

        if (!loggedIn) {
            hint.setText("Register or log in to start.");
        } else if (!hasAccount) {
            hint.setText("Open an account to unlock the other screens.");
        } else {
            hint.setText("");
        }

        if (navButtons.get(currentPage).isDisabled()) {
            showPage(loggedIn ? "open" : "register");
        }
    }

    private void updateSession() {
        String id = ctx.getCustomerId();
        boolean loggedIn = false;
        String name = "";
        if (!id.isEmpty()) {
            try {
                name = ctx.bank().customerInfo(id).getFullName();
                loggedIn = true;
            } catch (BankException e) {
                loggedIn = false;
            }
        }
        sessionTitle.setText(loggedIn ? "LOGGED IN" : "RETURNING CUSTOMER?");
        sessionName.setText(name);
        sessionId.setText(id);
        setShown(loggedIn, sessionName, sessionId, logoutButton);
        setShown(!loggedIn, idField, loginButton);
        if (loggedIn) {
            idField.clear();
        }
    }

    private void setShown(boolean shown, Node... nodes) {
        for (Node node : nodes) {
            node.setVisible(shown);
            node.setManaged(shown);
        }
    }

    private void login() {
        try {
            CustomerInfo customer = ctx.bank().login(idField.getText());
            ctx.currentCustomerIdProperty().set(customer.getCustomerId());
            ctx.refreshAll();
            showPage(customer.getAccountCount() == 0 ? "open" : "balances");
        } catch (BankException e) {
            ctx.showError(e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

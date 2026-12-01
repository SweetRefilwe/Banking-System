import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Boundary class (JavaFX) for the "View balance" use case, with the transaction history. */
public class BalanceView extends VBox {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FormContext ctx;
    private final Label totalValue = new Label("BWP 0.00");
    private final Label countValue = new Label("0");
    private final Label customerValue = new Label("-");
    private final Label customerSub = new Label("");
    private final TableView<AccountInfo> accountTable = new TableView<AccountInfo>();
    private final TableView<TransactionInfo> transactionTable = new TableView<TransactionInfo>();

    public BalanceView(FormContext ctx) {
        this.ctx = ctx;
        setSpacing(16);

        buildAccountTable();
        buildTransactionTable();

        HBox stats = new HBox(16,
                statCard("TOTAL BALANCE", totalValue, null),
                statCard("ACCOUNTS HELD", countValue, null),
                statCard("CUSTOMER", customerValue, customerSub));

        VBox accountsSection = section("Accounts", accountTable);
        VBox transactionsSection = section("Transactions of the selected account", transactionTable);
        VBox.setVgrow(accountsSection, Priority.ALWAYS);
        VBox.setVgrow(transactionsSection, Priority.ALWAYS);

        getChildren().addAll(stats, accountsSection, transactionsSection);

        accountTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> showTransactions(newValue));
    }

    private VBox statCard(String caption, Label value, Label sub) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-label");
        value.getStyleClass().add("stat-value");
        VBox card = new VBox(4, captionLabel, value);
        if (sub != null) {
            sub.getStyleClass().add("stat-sub");
            card.getChildren().add(sub);
        }
        card.getStyleClass().add("stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox section(String title, TableView<?> table) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        VBox box = new VBox(10, label, table);
        box.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    private void buildAccountTable() {
        TableColumn<AccountInfo, String> type = new TableColumn<AccountInfo, String>("Type");
        type.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountType()));
        TableColumn<AccountInfo, String> number = new TableColumn<AccountInfo, String>("Account number");
        number.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountNumber()));
        TableColumn<AccountInfo, String> branch = new TableColumn<AccountInfo, String>("Branch");
        branch.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBranch()));
        TableColumn<AccountInfo, String> balance = new TableColumn<AccountInfo, String>("Balance (BWP)");
        balance.setCellValueFactory(d -> new SimpleStringProperty(String.format("%,.2f", d.getValue().getBalance())));
        balance.setStyle("-fx-alignment: CENTER-RIGHT;");
        TableColumn<AccountInfo, String> extra = new TableColumn<AccountInfo, String>("Details");
        extra.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetails()));
        accountTable.getColumns().add(type);
        accountTable.getColumns().add(number);
        accountTable.getColumns().add(branch);
        accountTable.getColumns().add(balance);
        accountTable.getColumns().add(extra);
        accountTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        accountTable.setPlaceholder(new Label("No accounts to show"));
    }

    private void buildTransactionTable() {
        TableColumn<TransactionInfo, String> id = new TableColumn<TransactionInfo, String>("#");
        id.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTransactionId())));
        TableColumn<TransactionInfo, String> date = new TableColumn<TransactionInfo, String>("Date");
        date.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateTime().format(DATE_FORMAT)));
        TableColumn<TransactionInfo, String> type = new TableColumn<TransactionInfo, String>("Type");
        type.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType()));
        TableColumn<TransactionInfo, String> amount = new TableColumn<TransactionInfo, String>("Amount (BWP)");
        amount.setCellValueFactory(d -> new SimpleStringProperty(String.format("%,.2f", d.getValue().getAmount())));
        amount.setStyle("-fx-alignment: CENTER-RIGHT;");
        TableColumn<TransactionInfo, String> after = new TableColumn<TransactionInfo, String>("Balance after");
        after.setCellValueFactory(d -> new SimpleStringProperty(String.format("%,.2f", d.getValue().getBalanceAfter())));
        after.setStyle("-fx-alignment: CENTER-RIGHT;");
        TableColumn<TransactionInfo, String> description = new TableColumn<TransactionInfo, String>("Description");
        description.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        transactionTable.getColumns().add(id);
        transactionTable.getColumns().add(date);
        transactionTable.getColumns().add(type);
        transactionTable.getColumns().add(amount);
        transactionTable.getColumns().add(after);
        transactionTable.getColumns().add(description);
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        transactionTable.setPlaceholder(new Label("Select an account above to see its transactions"));
    }

    public void refresh() {
        AccountInfo selected = accountTable.getSelectionModel().getSelectedItem();
        String selectedNumber = selected == null ? null : selected.getAccountNumber();

        accountTable.getItems().clear();
        transactionTable.getItems().clear();
        String id = ctx.getCustomerId();
        if (id.isEmpty()) {
            totalValue.setText("BWP 0.00");
            countValue.setText("0");
            customerValue.setText("-");
            customerSub.setText("");
            return;
        }
        try {
            CustomerInfo customer = ctx.bank().customerInfo(id);
            List<AccountInfo> accounts = ctx.bank().accountsOf(id);
            totalValue.setText(String.format("BWP %,.2f", ctx.bank().totalBalance(id)));
            countValue.setText(String.valueOf(accounts.size()));
            customerValue.setText(customer.getFullName());
            customerSub.setText(customer.getCustomerId() + "  |  " + customer.getPhoneNumber()
                    + "  |  Employed: " + (customer.isEmployed() ? "Yes" : "No"));
            accountTable.setItems(FXCollections.observableArrayList(accounts));
            for (AccountInfo a : accountTable.getItems()) {
                if (a.getAccountNumber().equals(selectedNumber)) {
                    accountTable.getSelectionModel().select(a);
                }
            }
        } catch (BankException e) {
            customerValue.setText(e.getMessage());
        }
    }

    private void showTransactions(AccountInfo account) {
        transactionTable.getItems().clear();
        if (account != null) {
            transactionTable.setItems(FXCollections.observableArrayList(
                    ctx.bank().transactionsOf(ctx.getCustomerId(), account.getAccountNumber())));
        }
    }
}

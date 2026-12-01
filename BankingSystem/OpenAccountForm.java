import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Boundary class (JavaFX) for the "Open account" use case. */
public class OpenAccountForm extends GridPane {

    private final Label depositLabel = new Label("Initial deposit (BWP):");
    private final TextField deposit = new TextField();
    private final Label employerLabel = new Label("Employer name:");
    private final TextField employerName = new TextField();
    private final Label employerAddressLabel = new Label("Employer address:");
    private final TextField employerAddress = new TextField();
    private final Label rules = new Label();
    private final FormContext ctx;

    public OpenAccountForm(final FormContext ctx) {
        this.ctx = ctx;
        setHgap(12);
        setVgap(14);
        getStyleClass().add("form-grid");
        setPadding(new Insets(24));

        final ComboBox<String> type = new ComboBox<String>();
        type.getItems().addAll("Savings", "Investment", "Cheque");
        type.setValue("Savings");
        type.setPrefWidth(300);
        Button open = new Button("Open account");
        open.getStyleClass().add("primary");
        rules.setWrapText(true);
        rules.setPrefWidth(420);
        rules.getStyleClass().add("hint");

        add(new Label("Account type:"), 0, 0); add(type, 1, 0);
        add(rules, 1, 1);
        add(depositLabel, 0, 2);               add(deposit, 1, 2);
        add(employerLabel, 0, 3);              add(employerName, 1, 3);
        add(employerAddressLabel, 0, 4);       add(employerAddress, 1, 4);
        add(open, 1, 5);

        updateVisibleFields(type.getValue());
        type.valueProperty().addListener((obs, oldValue, newValue) -> updateVisibleFields(newValue));

        open.setOnAction(e -> {
            try {
                String customerId = ctx.requireCustomerId();
                AccountInfo account = ctx.bank().openAccount(customerId, type.getValue(), deposit.getText(),
                        employerName.getText(), employerAddress.getText());
                deposit.clear(); employerName.clear(); employerAddress.clear();
                ctx.refreshAll();
                ctx.showInfo("Account opened successfully.\n\n" + account.getAccountType()
                        + " account number: " + account.getAccountNumber());
                if (ctx.bank().accountsOf(customerId).size() == 1) {
                    ctx.goTo("balances");   // first account: the other screens are now unlocked
                }
            } catch (BankException ex) {
                ctx.showError(ex.getMessage());
            }
        });
    }

    private void updateVisibleFields(String type) {
        boolean investment = "Investment".equals(type);
        boolean cheque = "Cheque".equals(type);
        setShown(investment, depositLabel, deposit);
        setShown(cheque, employerLabel, employerName, employerAddressLabel, employerAddress);
        rules.setText(ctx.bank().rulesFor(type));
    }

    private void setShown(boolean shown, Node... nodes) {
        for (Node node : nodes) {
            node.setVisible(shown);
            node.setManaged(shown);
        }
    }
}

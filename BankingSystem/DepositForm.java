import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Boundary class (JavaFX) for the "Deposit funds" use case. */
public class DepositForm extends GridPane {

    private final AccountComboBox accounts = new AccountComboBox();
    private final FormContext ctx;

    public DepositForm(final FormContext ctx) {
        this.ctx = ctx;
        setHgap(12);
        setVgap(14);
        getStyleClass().add("form-grid");
        setPadding(new Insets(24));

        final TextField amount = new TextField();
        final TextField description = new TextField();
        description.setPromptText("optional");
        Button deposit = new Button("Deposit");
        deposit.getStyleClass().add("primary");

        add(new Label("Account:"), 0, 0);          add(accounts, 1, 0);
        add(new Label("Amount (BWP):"), 0, 1);     add(amount, 1, 1);
        add(new Label("Description:"), 0, 2);      add(description, 1, 2);
        add(deposit, 1, 3);

        deposit.setOnAction(e -> {
            try {
                String customerId = ctx.requireCustomerId();
                AccountInfo account = accounts.requireSelected();
                AccountInfo updated = ctx.bank().depositFunds(customerId, account.getAccountNumber(),
                        amount.getText(), description.getText());
                amount.clear();
                description.clear();
                ctx.refreshAll();
                ctx.showInfo(String.format("Deposit successful.\nNew balance: BWP %,.2f", updated.getBalance()));
            } catch (BankException ex) {
                ctx.showError(ex.getMessage());
            }
        });
    }

    public void refresh() {
        accounts.reload(ctx);
    }
}

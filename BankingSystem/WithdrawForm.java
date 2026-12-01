import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Boundary class (JavaFX) for the "Withdraw funds" use case. */
public class WithdrawForm extends GridPane {

    private final AccountComboBox accounts = new AccountComboBox();
    private final FormContext ctx;

    public WithdrawForm(final FormContext ctx) {
        this.ctx = ctx;
        setHgap(12);
        setVgap(14);
        getStyleClass().add("form-grid");
        setPadding(new Insets(24));

        final TextField amount = new TextField();
        Button withdraw = new Button("Withdraw");
        withdraw.getStyleClass().add("primary");

        add(new Label("Account:"), 0, 0);          add(accounts, 1, 0);
        add(new Label("Amount (BWP):"), 0, 1);     add(amount, 1, 1);
        add(withdraw, 1, 2);

        withdraw.setOnAction(e -> {
            try {
                String customerId = ctx.requireCustomerId();
                AccountInfo account = accounts.requireSelected();
                // the controller and the real account type decide whether the withdrawal is allowed
                AccountInfo updated = ctx.bank().withdrawFunds(customerId, account.getAccountNumber(),
                        amount.getText());
                amount.clear();
                ctx.refreshAll();
                ctx.showInfo(String.format("Withdrawal successful.\nNew balance: BWP %,.2f", updated.getBalance()));
            } catch (BankException ex) {
                ctx.showError(ex.getMessage());
            }
        });
    }

    public void refresh() {
        accounts.reload(ctx);
    }
}

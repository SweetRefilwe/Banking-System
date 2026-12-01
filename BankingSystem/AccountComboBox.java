import java.util.List;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;

/** Drop-down list of the logged-in customer's accounts (shows AccountInfo objects from the controller). */
public class AccountComboBox extends ComboBox<AccountInfo> {

    public AccountComboBox() {
        setPromptText("Select an account");
        setPrefWidth(430);
        setConverter(new StringConverter<AccountInfo>() {
            @Override
            public String toString(AccountInfo a) {
                return a == null ? "" : String.format("%s   %s   (BWP %,.2f)",
                        a.getAccountType(), a.getAccountNumber(), a.getBalance());
            }
            @Override
            public AccountInfo fromString(String text) {
                return null;
            }
        });
    }

    /** Reloads the accounts of the logged-in customer and keeps the selection if possible. */
    public void reload(FormContext ctx) {
        String selected = getValue() == null ? null : getValue().getAccountNumber();
        setValue(null);
        getItems().clear();
        String id = ctx.getCustomerId();
        if (id.isEmpty()) {
            return;
        }
        try {
            List<AccountInfo> accounts = ctx.bank().accountsOf(id);
            getItems().addAll(accounts);
            for (AccountInfo a : accounts) {
                if (a.getAccountNumber().equals(selected)) {
                    setValue(a);
                }
            }
        } catch (BankException e) {
            // unknown customer: leave the list empty
        }
    }

    /** The selected account, or an error message for the user if none is selected. */
    public AccountInfo requireSelected() {
        AccountInfo account = getValue();
        if (account == null) {
            throw new BankException("Please select an account.");
        }
        return account;
    }
}

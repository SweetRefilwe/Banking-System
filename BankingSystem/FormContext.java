import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Shared by all the JavaFX screens: gives them the controllers, the customer who is
 * logged in, a way to refresh or change screen, and message dialogs.
 */
public class FormContext {

    /** Lets a screen ask the main window to show another screen. */
    public interface Navigator {
        void goTo(String page);
    }

    private final BankController bank;
    private final InterestController interest;
    private final StringProperty currentCustomerId = new SimpleStringProperty("");
    private Runnable refreshAction = new Runnable() { public void run() { } };
    private Navigator navigator;

    public FormContext(BankController bank, InterestController interest) {
        this.bank = bank;
        this.interest = interest;
    }

    public BankController bank()                         { return bank; }
    public InterestController interest()                 { return interest; }
    public StringProperty currentCustomerIdProperty()    { return currentCustomerId; }

    public void setRefreshAction(Runnable action)        { this.refreshAction = action; }
    public void refreshAll()                             { refreshAction.run(); }

    public void setNavigator(Navigator navigator)        { this.navigator = navigator; }
    public void goTo(String page) {
        if (navigator != null) {
            navigator.goTo(page);
        }
    }

    /** The logged-in customer ID, or "" when nobody is logged in. */
    public String getCustomerId() {
        String id = currentCustomerId.get();
        return id == null ? "" : id.trim();
    }

    /** Use before any account action: a customer can only work on their own accounts (NFR1). */
    public String requireCustomerId() {
        String id = getCustomerId();
        if (id.isEmpty()) {
            throw new BankException("Please register or log in with your customer ID first.");
        }
        return id;
    }

    public void showError(String message) {
        show(AlertType.ERROR, "Error", message);
    }

    public void showInfo(String message) {
        show(AlertType.INFORMATION, "Banking System", message);
    }

    private void show(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        String css = Theme.stylesheet();
        if (!css.isEmpty()) {
            alert.getDialogPane().getStylesheets().add(css);
        }
        alert.showAndWait();
    }
}

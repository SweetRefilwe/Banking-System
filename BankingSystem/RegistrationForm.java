import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Boundary class (JavaFX) for the "Register customer" use case. */
public class RegistrationForm extends GridPane {

    public RegistrationForm(final FormContext ctx) {
        setHgap(12);
        setVgap(14);
        getStyleClass().add("form-grid");
        setPadding(new Insets(24));

        final TextField firstName = new TextField();
        final TextField surname = new TextField();
        final TextField address = new TextField();
        final TextField phone = new TextField();
        final CheckBox employed = new CheckBox("I am currently employed");
        Button register = new Button("Register");
        register.getStyleClass().add("primary");
        register.setDefaultButton(false);

        firstName.setPrefWidth(300);
        add(new Label("First name:"), 0, 0);   add(firstName, 1, 0);
        add(new Label("Surname:"), 0, 1);      add(surname, 1, 1);
        add(new Label("Address:"), 0, 2);      add(address, 1, 2);
        add(new Label("Phone number:"), 0, 3); add(phone, 1, 3);
        add(employed, 1, 4);
        add(register, 1, 5);

        register.setOnAction(e -> {
            try {
                CustomerInfo customer = ctx.bank().register(firstName.getText(), surname.getText(),
                        address.getText(), phone.getText(), employed.isSelected());
                firstName.clear(); surname.clear(); address.clear(); phone.clear();
                employed.setSelected(false);
                ctx.currentCustomerIdProperty().set(customer.getCustomerId());   // log the new customer in
                ctx.refreshAll();
                ctx.showInfo("Registration successful.\nYour customer ID is " + customer.getCustomerId()
                        + "\n\nYou are now logged in. Next, open an account.");
                ctx.goTo("open");
            } catch (BankException ex) {
                ctx.showError(ex.getMessage());
            }
        });
    }
}

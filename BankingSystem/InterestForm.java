import java.time.YearMonth;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Screen for the "Pay monthly interest" use case. In the real bank the Timer actor
 * starts this at month end; here the button plays the role of the Timer.
 */
public class InterestForm extends GridPane {

    public InterestForm(final FormContext ctx) {
        setHgap(12);
        setVgap(14);
        getStyleClass().add("form-grid");
        setPadding(new Insets(24));

        final TextField month = new TextField(YearMonth.now().toString());
        Button run = new Button("Run month-end interest");
        run.getStyleClass().add("primary");
        Label note = new Label("Savings accounts earn 0.05% and Investment accounts earn 5% of their balance.\n"
                + "Cheque accounts are skipped. Interest is paid once per month for each account.");
        note.setWrapText(true);
        note.setPrefWidth(520);

        add(note, 0, 0, 2, 1);
        add(new Label("Month (yyyy-MM):"), 0, 1);  add(month, 1, 1);
        add(run, 1, 2);

        run.setOnAction(e -> {
            try {
                String message = ctx.interest().runMonthlyInterestFor(month.getText());
                ctx.refreshAll();
                ctx.showInfo(message);
            } catch (BankException ex) {
                ctx.showError(ex.getMessage());
            }
        });
    }
}

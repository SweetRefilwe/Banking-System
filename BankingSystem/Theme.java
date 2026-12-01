import java.io.File;
import java.nio.file.Files;
import javafx.scene.Scene;

/**
 * Look and feel of the application (JavaFX CSS). The style sheet is written to a
 * temporary file at start-up, so no extra .css file has to sit next to the classes.
 */
public class Theme {

    private static String url;

    private static final String CSS =
        ".root { -fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif; -fx-font-size: 14px;"
      + "  -fx-background-color: #f3f6fb; }"

      // ----- sidebar -----
      + ".sidebar { -fx-background-color: #0f2a47; }"
      + ".brand { -fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; }"
      + ".brand-sub { -fx-text-fill: #8fa8c4; -fx-font-size: 12px; }"
      + ".nav-button { -fx-background-color: transparent; -fx-text-fill: #cfdcec; -fx-alignment: CENTER-LEFT;"
      + "  -fx-padding: 12 16; -fx-background-radius: 8; -fx-cursor: hand; -fx-pref-width: 206; }"
      + ".nav-button:hover { -fx-background-color: #1b3d63; }"
      + ".nav-button.active { -fx-background-color: #2f80ed; -fx-text-fill: white; -fx-font-weight: bold; }"
      + ".nav-button:disabled { -fx-opacity: 0.35; -fx-cursor: default; }"
      + ".sidebar-hint { -fx-text-fill: #f2c94c; -fx-font-size: 12px; }"
      + ".session-card { -fx-background-color: #16385e; -fx-background-radius: 10; -fx-padding: 14; }"
      + ".session-title { -fx-text-fill: #8fa8c4; -fx-font-size: 12px; }"
      + ".session-name { -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; }"
      + ".session-id { -fx-text-fill: #cfdcec; }"

      // ----- page header and cards -----
      + ".page-title { -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1f2d3d; }"
      + ".page-subtitle { -fx-text-fill: #6b7a90; -fx-font-size: 14px; }"
      + ".card { -fx-background-color: white; -fx-background-radius: 14; -fx-padding: 10;"
      + "  -fx-effect: dropshadow(gaussian, rgba(15,42,71,0.10), 18, 0, 0, 4); }"
      + ".section-title { -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1f2d3d; }"
      + ".stat-card { -fx-background-color: white; -fx-background-radius: 14; -fx-padding: 16 20;"
      + "  -fx-effect: dropshadow(gaussian, rgba(15,42,71,0.10), 18, 0, 0, 4); }"
      + ".stat-label { -fx-text-fill: #6b7a90; -fx-font-size: 12px; }"
      + ".stat-value { -fx-text-fill: #0f2a47; -fx-font-size: 24px; -fx-font-weight: bold; }"
      + ".stat-sub { -fx-text-fill: #6b7a90; -fx-font-size: 12px; }"

      // ----- forms -----
      + ".form-grid .label { -fx-text-fill: #44546a; -fx-font-weight: bold; }"
      + ".form-grid .hint { -fx-text-fill: #2f80ed; -fx-font-weight: normal; }"
      + ".form-grid .text-field { -fx-pref-width: 320px; }"
      + ".text-field { -fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8;"
      + "  -fx-border-color: #cdd7e4; -fx-padding: 8 10; }"
      + ".text-field:focused { -fx-border-color: #2f80ed; }"
      + ".combo-box { -fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8;"
      + "  -fx-border-color: #cdd7e4; -fx-padding: 2 2; }"
      + ".combo-box:focused { -fx-border-color: #2f80ed; }"
      + ".check-box { -fx-text-fill: #44546a; }"
      + ".primary { -fx-background-color: #2f80ed; -fx-text-fill: white; -fx-font-weight: bold;"
      + "  -fx-background-radius: 8; -fx-padding: 10 26; -fx-cursor: hand; }"
      + ".primary:hover { -fx-background-color: #1c6ad6; }"
      + ".secondary { -fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: #8fa8c4;"
      + "  -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 20; -fx-cursor: hand; }"
      + ".secondary:hover { -fx-background-color: #1b3d63; }"

      // ----- tables -----
      + ".table-view { -fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #e2e8f1;"
      + "  -fx-border-radius: 10; }"
      + ".table-view .column-header-background { -fx-background-color: #eef2f8; -fx-background-radius: 10 10 0 0; }"
      + ".table-view .column-header, .table-view .filler { -fx-background-color: transparent; -fx-size: 38px; }"
      + ".table-view .column-header .label { -fx-text-fill: #44546a; -fx-font-weight: bold; }"
      + ".table-row-cell { -fx-cell-size: 36px; }"
      + ".table-row-cell:selected { -fx-background-color: #dbeafe; }"
      + ".table-row-cell:selected .table-cell { -fx-text-fill: #0f2a47; }"

      // ----- dialogs -----
      + ".dialog-pane { -fx-background-color: white; -fx-font-size: 14px; }"
      + ".dialog-pane .button { -fx-background-color: #2f80ed; -fx-text-fill: white; -fx-background-radius: 8;"
      + "  -fx-padding: 8 24; }";

    public static synchronized String stylesheet() {
        if (url == null) {
            try {
                File file = File.createTempFile("banking-theme", ".css");
                file.deleteOnExit();
                Files.write(file.toPath(), CSS.getBytes("UTF-8"));
                url = file.toURI().toString();
            } catch (Exception e) {
                url = "";
            }
        }
        return url;
    }

    public static void apply(Scene scene) {
        String css = stylesheet();
        if (!css.isEmpty()) {
            scene.getStylesheets().add(css);
        }
    }
}

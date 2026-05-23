package com.sims.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Sidebar navigation panel with animated buttons and branding.
 */
public class Sidebar extends VBox {

    private Button activeButton;
    private final Consumer<String> onNavigate;

    public Sidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        getStyleClass().add("sidebar");
        setPrefWidth(260);
        setMinWidth(260);
        setMaxWidth(260);
        setPadding(new Insets(0));
        setSpacing(0);

        // --- Brand header ---
        VBox brandBox = new VBox(4);
        brandBox.getStyleClass().add("sidebar-brand");
        brandBox.setPadding(new Insets(32, 24, 24, 24));
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("\uD83C\uDF93");  // 🎓
        logo.setStyle("-fx-font-size: 36px;");

        Label title = new Label("SIMS");
        title.getStyleClass().add("sidebar-title");

        Label subtitle = new Label("Student Information\nManagement System");
        subtitle.getStyleClass().add("sidebar-subtitle");

        brandBox.getChildren().addAll(logo, title, subtitle);

        // --- Separator ---
        Separator sep = new Separator();
        sep.getStyleClass().add("sidebar-separator");

        // --- Nav section label ---
        Label navLabel = new Label("MAIN MENU");
        navLabel.getStyleClass().add("sidebar-section-label");
        VBox.setMargin(navLabel, new Insets(16, 24, 8, 24));

        // --- Nav buttons ---
        Button dashBtn = createNavButton("\u2302  Dashboard", "dashboard");   // ⌂
        Button studentsBtn = createNavButton("\uD83D\uDC65  Students", "students"); // 👥

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // --- Footer ---
        VBox footer = new VBox(4);
        footer.getStyleClass().add("sidebar-footer");
        footer.setPadding(new Insets(16, 24, 24, 24));
        footer.setAlignment(Pos.CENTER_LEFT);

        Label version = new Label("v1.0.0");
        version.getStyleClass().add("sidebar-version");
        Label copyright = new Label("© 2026 SIMS Project");
        copyright.getStyleClass().add("sidebar-copyright");
        footer.getChildren().addAll(version, copyright);

        getChildren().addAll(brandBox, sep, navLabel, dashBtn, studentsBtn, spacer, footer);

        // Select dashboard by default
        setActiveButton(dashBtn);
    }

    private Button createNavButton(String text, String viewName) {
        Button btn = new Button(text);
        btn.getStyleClass().add("sidebar-nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(12, 24, 12, 24));
        VBox.setMargin(btn, new Insets(2, 12, 2, 12));

        btn.setOnAction(e -> {
            setActiveButton(btn);
            onNavigate.accept(viewName);
        });
        return btn;
    }

    private void setActiveButton(Button btn) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("active");
        }
        btn.getStyleClass().add("active");
        activeButton = btn;
    }
}

package com.sims;

import com.sims.database.DatabaseManager;
import com.sims.view.DashboardView;
import com.sims.view.Sidebar;
import com.sims.view.StudentTableView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Main entry point for the Student Information Management System.
 * Sets up the primary stage with sidebar navigation and a content area.
 */
public class App extends Application {

    private StackPane contentArea;
    private DashboardView dashboardView;
    private StudentTableView studentTableView;

    @Override
    public void start(Stage primaryStage) {
        // Initialize SQLite database
        DatabaseManager.getInstance().initialize();

        // Root layout
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        // Sidebar
        Sidebar sidebar = new Sidebar(this::switchView);
        root.setLeft(sidebar);

        // Content area
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");

        // Views
        dashboardView = new DashboardView();
        studentTableView = new StudentTableView();

        // Default view
        contentArea.getChildren().add(dashboardView);
        root.setCenter(contentArea);

        // Scene
        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(
            getClass().getResource("/styles/application.css").toExternalForm()
        );

        primaryStage.setTitle("Student Information Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    /** Switches the content area to the requested view. */
    private void switchView(String viewName) {
        contentArea.getChildren().clear();
        switch (viewName) {
            case "dashboard" -> {
                dashboardView.refresh();
                contentArea.getChildren().add(dashboardView);
            }
            case "students" -> {
                studentTableView.refresh();
                contentArea.getChildren().add(studentTableView);
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package com.sims.view;

import com.sims.database.DatabaseManager;
import com.sims.model.Student;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.Map;

/**
 * Dashboard view showing statistics cards, department breakdown, and recent students.
 */
public class DashboardView extends VBox {

    private Label totalStudentsLabel;
    private Label departmentsLabel;
    private Label maleLabel;
    private Label femaleLabel;
    private VBox departmentBreakdown;
    private TableView<Student> recentTable;

    private static final String[] DEPARTMENTS = {
        "Computer Science", "Electronics", "Mechanical", "Civil",
        "Electrical", "Information Technology", "Chemical",
        "Biotechnology", "Mathematics", "Physics"
    };

    public DashboardView() {
        getStyleClass().add("content-view");
        setPadding(new Insets(32));
        setSpacing(28);

        // --- Page header ---
        Label header = new Label("Dashboard");
        header.getStyleClass().add("page-header");

        Label subHeader = new Label("Overview of student information at a glance");
        subHeader.getStyleClass().add("page-subheader");

        VBox headerBox = new VBox(4, header, subHeader);

        // --- Stats cards row ---
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        totalStudentsLabel = new Label("0");
        VBox card1 = createStatCard("\uD83D\uDC65", "Total Students", totalStudentsLabel, "stat-card-purple");

        departmentsLabel = new Label("0");
        VBox card2 = createStatCard("\uD83C\uDFDB", "Departments", departmentsLabel, "stat-card-blue");

        maleLabel = new Label("0");
        VBox card3 = createStatCard("\u2642", "Male Students", maleLabel, "stat-card-green");

        femaleLabel = new Label("0");
        VBox card4 = createStatCard("\u2640", "Female Students", femaleLabel, "stat-card-pink");

        statsRow.getChildren().addAll(card1, card2, card3, card4);
        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);

        // --- Bottom section: department breakdown + recent students ---
        HBox bottomRow = new HBox(20);
        VBox.setVgrow(bottomRow, Priority.ALWAYS);

        // Department breakdown card
        VBox deptCard = new VBox(12);
        deptCard.getStyleClass().add("dashboard-card");
        deptCard.setPadding(new Insets(20));
        Label deptTitle = new Label("Students by Department");
        deptTitle.getStyleClass().add("card-title");
        departmentBreakdown = new VBox(8);
        deptCard.getChildren().addAll(deptTitle, departmentBreakdown);
        HBox.setHgrow(deptCard, Priority.ALWAYS);

        // Recent students card
        VBox recentCard = new VBox(12);
        recentCard.getStyleClass().add("dashboard-card");
        recentCard.setPadding(new Insets(20));
        Label recentTitle = new Label("Recently Added Students");
        recentTitle.getStyleClass().add("card-title");

        recentTable = new TableView<>();
        recentTable.getStyleClass().add("mini-table");
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        recentTable.setPlaceholder(new Label("No students yet"));
        recentTable.setPrefHeight(250);

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> rollCol = new TableColumn<>("Roll No");
        rollCol.setCellValueFactory(new PropertyValueFactory<>("rollNumber"));

        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));

        recentTable.getColumns().addAll(nameCol, rollCol, deptCol);

        recentCard.getChildren().addAll(recentTitle, recentTable);
        VBox.setVgrow(recentTable, Priority.ALWAYS);
        HBox.setHgrow(recentCard, Priority.ALWAYS);

        bottomRow.getChildren().addAll(deptCard, recentCard);

        getChildren().addAll(headerBox, statsRow, bottomRow);
        refresh();
    }

    private VBox createStatCard(String icon, String title, Label valueLabel, String styleClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("stat-card", styleClass);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinWidth(160);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 28px;");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-card-title");

        valueLabel.getStyleClass().add("stat-card-value");

        card.getChildren().addAll(iconLabel, valueLabel, titleLabel);
        return card;
    }

    /** Refreshes all dashboard data from the database. */
    public void refresh() {
        DatabaseManager db = DatabaseManager.getInstance();

        totalStudentsLabel.setText(String.valueOf(db.getTotalStudents()));
        // Show total available departments in the system (not just ones with students)
        departmentsLabel.setText(String.valueOf(DEPARTMENTS.length));

        // Count genders
        ObservableList<Student> all = db.getAllStudents();
        long males = all.stream().filter(s -> "Male".equalsIgnoreCase(s.getGender())).count();
        long females = all.stream().filter(s -> "Female".equalsIgnoreCase(s.getGender())).count();
        maleLabel.setText(String.valueOf(males));
        femaleLabel.setText(String.valueOf(females));

        // Department breakdown bars
        departmentBreakdown.getChildren().clear();
        Map<String, Integer> deptMap = db.getStudentsPerDepartment();
        int maxCount = deptMap.values().stream().mapToInt(Integer::intValue).max().orElse(1);

        for (Map.Entry<String, Integer> entry : deptMap.entrySet()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);

            Label name = new Label(entry.getKey());
            name.getStyleClass().add("dept-name");
            name.setMinWidth(120);
            name.setPrefWidth(120);

            double pct = (double) entry.getValue() / maxCount;
            Region bar = new Region();
            bar.getStyleClass().add("dept-bar");
            bar.setPrefHeight(22);
            bar.setMinWidth(20);
            bar.setPrefWidth(pct * 200);
            bar.setMaxWidth(pct * 200);

            Label count = new Label(String.valueOf(entry.getValue()));
            count.getStyleClass().add("dept-count");

            row.getChildren().addAll(name, bar, count);
            departmentBreakdown.getChildren().add(row);
        }

        if (deptMap.isEmpty()) {
            Label empty = new Label("No data available");
            empty.getStyleClass().add("empty-text");
            departmentBreakdown.getChildren().add(empty);
        }

        // Recent students
        recentTable.setItems(db.getRecentStudents(5));
    }
}

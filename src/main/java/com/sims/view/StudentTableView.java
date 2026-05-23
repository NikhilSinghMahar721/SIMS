package com.sims.view;

import com.sims.database.DatabaseManager;
import com.sims.model.Student;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.Optional;

/**
 * Student list view with search, table, and CRUD action buttons.
 */
public class StudentTableView extends VBox {

    private TableView<Student> table;
    private TextField searchField;
    private ComboBox<String> deptFilter;
    private Label statusLabel;

    private static final String[] DEPARTMENTS = {
        "All Departments", "Computer Science", "Electronics", "Mechanical",
        "Civil", "Electrical", "Information Technology", "Chemical",
        "Biotechnology", "Mathematics", "Physics"
    };

    public StudentTableView() {
        getStyleClass().add("content-view");
        setPadding(new Insets(32));
        setSpacing(20);

        // --- Header ---
        Label header = new Label("Student Records");
        header.getStyleClass().add("page-header");
        Label subHeader = new Label("Manage all student information");
        subHeader.getStyleClass().add("page-subheader");
        VBox headerBox = new VBox(4, header, subHeader);

        // --- Toolbar ---
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");

        searchField = new TextField();
        searchField.setPromptText("\uD83D\uDD0D  Search by name, roll no, email...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(320);
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        deptFilter = new ComboBox<>();
        deptFilter.getItems().addAll(DEPARTMENTS);
        deptFilter.setValue("All Departments");
        deptFilter.getStyleClass().add("dept-filter");
        deptFilter.setOnAction(e -> applyFilters());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Student");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showAddDialog());

        Button refreshBtn = new Button("\u21BB Refresh");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refresh());

        toolbar.getChildren().addAll(searchField, deptFilter, spacer, addBtn, refreshBtn);

        // --- Table ---
        table = new TableView<>();
        table.getStyleClass().add("student-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No students found. Click '+ Add Student' to begin."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setMinWidth(120);

        TableColumn<Student, String> rollCol = new TableColumn<>("Roll No");
        rollCol.setCellValueFactory(new PropertyValueFactory<>("rollNumber"));
        rollCol.setMinWidth(110);

        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setMinWidth(150);

        TableColumn<Student, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setMinWidth(100);

        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        deptCol.setMinWidth(110);

        TableColumn<Student, Integer> semCol = new TableColumn<>("Sem");
        semCol.setCellValueFactory(new PropertyValueFactory<>("semester"));
        semCol.setMinWidth(65);
        semCol.setMaxWidth(75);
        semCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Student, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));
        genderCol.setMinWidth(75);
        genderCol.setMaxWidth(90);

        TableColumn<Student, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(150);
        actionsCol.setMaxWidth(170);
        actionsCol.setSortable(false);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button delBtn = new Button("Delete");
            private final HBox box = new HBox(8, editBtn, delBtn);
            {
                editBtn.getStyleClass().add("btn-table-edit");
                delBtn.getStyleClass().add("btn-table-delete");
                box.setAlignment(Pos.CENTER);
                editBtn.setOnAction(e -> showEditDialog(getTableView().getItems().get(getIndex())));
                delBtn.setOnAction(e -> confirmDelete(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(nameCol, rollCol, emailCol, phoneCol, deptCol, semCol, genderCol, actionsCol);

        // --- Status bar ---
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-bar");

        getChildren().addAll(headerBox, toolbar, table, statusLabel);
        refresh();
    }

    public void refresh() {
        table.setItems(DatabaseManager.getInstance().getAllStudents());
        searchField.clear();
        deptFilter.setValue("All Departments");
        updateStatus();
    }

    private void applyFilters() {
        String keyword = searchField.getText().trim();
        String dept = deptFilter.getValue();

        ObservableList<Student> results;
        if (keyword.isEmpty()) {
            results = DatabaseManager.getInstance().getAllStudents();
        } else {
            results = DatabaseManager.getInstance().searchStudents(keyword);
        }

        if (dept != null && !"All Departments".equals(dept)) {
            results = results.filtered(s -> dept.equalsIgnoreCase(s.getDepartment()));
        }

        table.setItems(results);
        updateStatus();
    }

    private void updateStatus() {
        int count = table.getItems().size();
        statusLabel.setText("Showing " + count + " student" + (count != 1 ? "s" : ""));
    }

    private void showAddDialog() {
        StudentFormDialog dialog = new StudentFormDialog(null);
        Optional<Student> result = dialog.showAndWait();
        result.ifPresent(student -> {
            if (DatabaseManager.getInstance().addStudent(student)) {
                refresh();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Student added successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add student. Roll number may already exist.");
            }
        });
    }

    private void showEditDialog(Student student) {
        StudentFormDialog dialog = new StudentFormDialog(student);
        Optional<Student> result = dialog.showAndWait();
        result.ifPresent(updated -> {
            updated.setId(student.getId());
            if (DatabaseManager.getInstance().updateStudent(updated)) {
                refresh();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Student updated successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update student.");
            }
        });
    }

    private void confirmDelete(Student student) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete student: " + student.getName() + "?");
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (DatabaseManager.getInstance().deleteStudent(student.getId())) {
                    refresh();
                    showAlert(Alert.AlertType.INFORMATION, "Deleted", "Student record removed.");
                }
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

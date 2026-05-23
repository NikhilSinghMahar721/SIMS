package com.sims.view;

import com.sims.model.Student;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * Modal dialog for adding or editing a student record.
 * Returns a Student object when the user clicks Save.
 */
public class StudentFormDialog extends Dialog<Student> {

    private static final String[] DEPARTMENTS = {
        "Computer Science", "Electronics", "Mechanical", "Civil",
        "Electrical", "Information Technology", "Chemical",
        "Biotechnology", "Mathematics", "Physics"
    };

    private final TextField nameField = new TextField();
    private final TextField rollField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final ComboBox<String> deptBox = new ComboBox<>();
    private final Spinner<Integer> semSpinner = new Spinner<>(1, 8, 1);
    private final ToggleGroup genderGroup = new ToggleGroup();
    private final RadioButton maleRadio = new RadioButton("Male");
    private final RadioButton femaleRadio = new RadioButton("Female");
    private final RadioButton otherRadio = new RadioButton("Other");
    private final DatePicker dobPicker = new DatePicker();
    private final DatePicker enrollPicker = new DatePicker();
    private final TextArea addressArea = new TextArea();

    private final Label errorLabel = new Label();

    public StudentFormDialog(Student existing) {
        boolean isEdit = existing != null;
        setTitle(isEdit ? "Edit Student" : "Add New Student");
        setHeaderText(isEdit ? "Update student information" : "Enter student details");

        // Dialog buttons
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        // Build form
        GridPane grid = buildForm();

        // Pre-fill if editing
        if (isEdit) {
            nameField.setText(existing.getName());
            rollField.setText(existing.getRollNumber());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            deptBox.setValue(existing.getDepartment());
            semSpinner.getValueFactory().setValue(existing.getSemester());
            switch (existing.getGender() != null ? existing.getGender() : "") {
                case "Male" -> maleRadio.setSelected(true);
                case "Female" -> femaleRadio.setSelected(true);
                case "Other" -> otherRadio.setSelected(true);
            }
            dobPicker.setValue(existing.getDateOfBirth());
            enrollPicker.setValue(existing.getEnrollmentDate());
            addressArea.setText(existing.getAddress());
        } else {
            maleRadio.setSelected(true);
            enrollPicker.setValue(LocalDate.now());
        }

        // Error label styling
        errorLabel.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);

        VBox content = new VBox(12, grid, errorLabel);
        content.setPadding(new Insets(8));
        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(520);

        // Validation on save
        Button saveButton = (Button) getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (!validate()) {
                event.consume(); // prevent dialog from closing
            }
        });

        // Result converter
        setResultConverter(dialogButton -> {
            if (dialogButton == saveType) {
                return buildStudentFromForm();
            }
            return null;
        });
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        grid.setPadding(new Insets(8, 0, 0, 0));

        int row = 0;

        // Name
        grid.add(createLabel("Full Name *"), 0, row);
        nameField.setPromptText("e.g. Rahul Sharma");
        nameField.setPrefWidth(300);
        grid.add(nameField, 1, row++);

        // Roll Number
        grid.add(createLabel("Roll Number *"), 0, row);
        rollField.setPromptText("e.g. CS2024001");
        grid.add(rollField, 1, row++);

        // Email
        grid.add(createLabel("Email *"), 0, row);
        emailField.setPromptText("e.g. rahul@example.com");
        grid.add(emailField, 1, row++);

        // Phone
        grid.add(createLabel("Phone *"), 0, row);
        phoneField.setPromptText("e.g. 9876543210");
        grid.add(phoneField, 1, row++);

        // Department
        grid.add(createLabel("Department *"), 0, row);
        deptBox.getItems().addAll(DEPARTMENTS);
        deptBox.setPromptText("Select Department");
        deptBox.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(deptBox, Priority.ALWAYS);
        grid.add(deptBox, 1, row++);

        // Semester
        grid.add(createLabel("Semester"), 0, row);
        semSpinner.setEditable(true);
        semSpinner.setPrefWidth(100);
        grid.add(semSpinner, 1, row++);

        // Gender
        grid.add(createLabel("Gender"), 0, row);
        maleRadio.setToggleGroup(genderGroup);
        femaleRadio.setToggleGroup(genderGroup);
        otherRadio.setToggleGroup(genderGroup);
        HBox genderBox = new HBox(16, maleRadio, femaleRadio, otherRadio);
        grid.add(genderBox, 1, row++);

        // Date of Birth
        grid.add(createLabel("Date of Birth *"), 0, row);
        dobPicker.setPromptText("Select date");
        dobPicker.setMaxWidth(Double.MAX_VALUE);
        grid.add(dobPicker, 1, row++);

        // Enrollment Date
        grid.add(createLabel("Enrollment Date"), 0, row);
        enrollPicker.setPromptText("Select date");
        enrollPicker.setMaxWidth(Double.MAX_VALUE);
        grid.add(enrollPicker, 1, row++);

        // Address
        grid.add(createLabel("Address"), 0, row);
        addressArea.setPromptText("Enter full address");
        addressArea.setPrefRowCount(3);
        addressArea.setWrapText(true);
        grid.add(addressArea, 1, row);

        return grid;
    }

    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        return label;
    }

    private boolean validate() {
        StringBuilder errors = new StringBuilder();

        if (nameField.getText().trim().isEmpty()) {
            errors.append("• Full Name is required.\n");
        }
        if (rollField.getText().trim().isEmpty()) {
            errors.append("• Roll Number is required.\n");
        }
        if (deptBox.getValue() == null || deptBox.getValue().isEmpty()) {
            errors.append("• Department is required.\n");
        }

        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            errors.append("• Email is required.\n");
        } else if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            errors.append("• Email format is invalid.\n");
        }

        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            errors.append("• Phone is required.\n");
        } else if (!phone.matches("^\\d{10,15}$")) {
            errors.append("• Phone must be 10-15 digits.\n");
        }

        if (dobPicker.getValue() == null) {
            errors.append("• Date of Birth is required.\n");
        }

        if (errors.length() > 0) {
            errorLabel.setText(errors.toString());
            errorLabel.setVisible(true);
            return false;
        }

        errorLabel.setVisible(false);
        return true;
    }

    private Student buildStudentFromForm() {
        String gender = "Male";
        if (femaleRadio.isSelected()) gender = "Female";
        else if (otherRadio.isSelected()) gender = "Other";

        return new Student(
            0,
            nameField.getText().trim(),
            rollField.getText().trim(),
            emailField.getText().trim(),
            phoneField.getText().trim(),
            deptBox.getValue(),
            semSpinner.getValue(),
            gender,
            dobPicker.getValue(),
            addressArea.getText().trim(),
            enrollPicker.getValue()
        );
    }
}

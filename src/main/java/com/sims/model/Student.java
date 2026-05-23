package com.sims.model;

import javafx.beans.property.*;
import java.time.LocalDate;

/**
 * Student model class using JavaFX properties for data binding with TableView.
 */
public class Student {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty rollNumber;
    private final StringProperty email;
    private final StringProperty phone;
    private final StringProperty department;
    private final IntegerProperty semester;
    private final StringProperty gender;
    private final ObjectProperty<LocalDate> dateOfBirth;
    private final StringProperty address;
    private final ObjectProperty<LocalDate> enrollmentDate;

    public Student() {
        this(0, "", "", "", "", "", 1, "Male", null, "", LocalDate.now());
    }

    public Student(int id, String name, String rollNumber, String email, String phone,
                   String department, int semester, String gender, LocalDate dateOfBirth,
                   String address, LocalDate enrollmentDate) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.rollNumber = new SimpleStringProperty(rollNumber);
        this.email = new SimpleStringProperty(email);
        this.phone = new SimpleStringProperty(phone);
        this.department = new SimpleStringProperty(department);
        this.semester = new SimpleIntegerProperty(semester);
        this.gender = new SimpleStringProperty(gender);
        this.dateOfBirth = new SimpleObjectProperty<>(dateOfBirth);
        this.address = new SimpleStringProperty(address);
        this.enrollmentDate = new SimpleObjectProperty<>(enrollmentDate);
    }

    // --- ID ---
    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    // --- Name ---
    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    // --- Roll Number ---
    public String getRollNumber() { return rollNumber.get(); }
    public void setRollNumber(String value) { rollNumber.set(value); }
    public StringProperty rollNumberProperty() { return rollNumber; }

    // --- Email ---
    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }
    public StringProperty emailProperty() { return email; }

    // --- Phone ---
    public String getPhone() { return phone.get(); }
    public void setPhone(String value) { phone.set(value); }
    public StringProperty phoneProperty() { return phone; }

    // --- Department ---
    public String getDepartment() { return department.get(); }
    public void setDepartment(String value) { department.set(value); }
    public StringProperty departmentProperty() { return department; }

    // --- Semester ---
    public int getSemester() { return semester.get(); }
    public void setSemester(int value) { semester.set(value); }
    public IntegerProperty semesterProperty() { return semester; }

    // --- Gender ---
    public String getGender() { return gender.get(); }
    public void setGender(String value) { gender.set(value); }
    public StringProperty genderProperty() { return gender; }

    // --- Date of Birth ---
    public LocalDate getDateOfBirth() { return dateOfBirth.get(); }
    public void setDateOfBirth(LocalDate value) { dateOfBirth.set(value); }
    public ObjectProperty<LocalDate> dateOfBirthProperty() { return dateOfBirth; }

    // --- Address ---
    public String getAddress() { return address.get(); }
    public void setAddress(String value) { address.set(value); }
    public StringProperty addressProperty() { return address; }

    // --- Enrollment Date ---
    public LocalDate getEnrollmentDate() { return enrollmentDate.get(); }
    public void setEnrollmentDate(LocalDate value) { enrollmentDate.set(value); }
    public ObjectProperty<LocalDate> enrollmentDateProperty() { return enrollmentDate; }
}

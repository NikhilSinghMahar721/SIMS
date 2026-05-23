package com.sims.database;

import com.sims.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Singleton database manager handling all SQLite CRUD operations for students.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:sims.db";
    private static DatabaseManager instance;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /** Creates the students table if it doesn't exist. */
    public void initialize() {
        String sql = """
            CREATE TABLE IF NOT EXISTS students (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                roll_number TEXT UNIQUE NOT NULL,
                email TEXT,
                phone TEXT,
                department TEXT,
                semester INTEGER DEFAULT 1,
                gender TEXT,
                date_of_birth TEXT,
                address TEXT,
                enrollment_date TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean addStudent(Student s) {
        String sql = "INSERT INTO students (name, roll_number, email, phone, department, semester, gender, date_of_birth, address, enrollment_date) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStudent(ps, s);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStudent(Student s) {
        String sql = "UPDATE students SET name=?, roll_number=?, email=?, phone=?, department=?, semester=?, gender=?, date_of_birth=?, address=?, enrollment_date=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStudent(ps, s);
            ps.setInt(11, s.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ObservableList<Student> getAllStudents() {
        return queryStudents("SELECT * FROM students ORDER BY created_at DESC");
    }

    public ObservableList<Student> searchStudents(String keyword) {
        String sql = "SELECT * FROM students WHERE name LIKE ? OR roll_number LIKE ? OR email LIKE ? OR department LIKE ? ORDER BY name";
        ObservableList<Student> list = FXCollections.observableArrayList();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getTotalStudents() {
        return countQuery("SELECT COUNT(*) FROM students");
    }

    public int getDepartmentCount() {
        return countQuery("SELECT COUNT(DISTINCT department) FROM students WHERE department IS NOT NULL AND department != ''");
    }

    public Map<String, Integer> getStudentsPerDepartment() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT department, COUNT(*) as cnt FROM students WHERE department IS NOT NULL AND department != '' GROUP BY department ORDER BY cnt DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("department"), rs.getInt("cnt"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public ObservableList<Student> getRecentStudents(int limit) {
        return queryStudents("SELECT * FROM students ORDER BY created_at DESC LIMIT " + limit);
    }

    // --- helpers ---

    private void bindStudent(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getName());
        ps.setString(2, s.getRollNumber());
        ps.setString(3, s.getEmail());
        ps.setString(4, s.getPhone());
        ps.setString(5, s.getDepartment());
        ps.setInt(6, s.getSemester());
        ps.setString(7, s.getGender());
        ps.setString(8, s.getDateOfBirth() != null ? s.getDateOfBirth().toString() : null);
        ps.setString(9, s.getAddress());
        ps.setString(10, s.getEnrollmentDate() != null ? s.getEnrollmentDate().toString() : null);
    }

    private ObservableList<Student> queryStudents(String sql) {
        ObservableList<Student> list = FXCollections.observableArrayList();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private int countQuery(String sql) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("roll_number"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("department"),
            rs.getInt("semester"),
            rs.getString("gender"),
            parseDate(rs.getString("date_of_birth")),
            rs.getString("address"),
            parseDate(rs.getString("enrollment_date"))
        );
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try { return LocalDate.parse(dateStr); } catch (Exception e) { return null; }
    }
}

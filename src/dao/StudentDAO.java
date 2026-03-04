package dao;

import config.DatabaseConfig;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public void createTableIfNotExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id    VARCHAR(10)   PRIMARY KEY,
                    full_name     VARCHAR(100)  NOT NULL,
                    date_of_birth BIGINT        NOT NULL,
                    major         VARCHAR(10)   NOT NULL,
                    gpa           DECIMAL(4,2)  NOT NULL,
                    homeroom      VARCHAR(20)   NOT NULL
                )
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    public boolean insert(Student s) throws SQLException {
        String sql = "INSERT INTO students VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentId());
            ps.setString(2, s.getFullName());
            ps.setLong(3, s.getDateOfBirth());
            ps.setString(4, s.getMajor());
            ps.setDouble(5, s.getGpa());
            ps.setString(6, s.getHomeroom());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Student s) throws SQLException {
        String sql = "UPDATE students SET full_name=?, date_of_birth=?, major=?, gpa=?, homeroom=? WHERE student_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setLong(2, s.getDateOfBirth());
            ps.setString(3, s.getMajor());
            ps.setDouble(4, s.getGpa());
            ps.setString(5, s.getHomeroom());
            ps.setString(6, s.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    public Student findById(String studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public List<Student> findAll() throws SQLException {
        return query("SELECT * FROM students ORDER BY full_name");
    }

    public List<Student> findByHomeroom(String homeroom) throws SQLException {
        String sql = "SELECT * FROM students WHERE homeroom = ? ORDER BY full_name";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, homeroom);
            return mapRows(ps.executeQuery());
        }
    }

    public List<Student> findByMajor(String major) throws SQLException {
        String sql = "SELECT * FROM students WHERE major = ? ORDER BY full_name";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, major.toUpperCase());
            return mapRows(ps.executeQuery());
        }
    }

    public List<Student> findAllOrderByGpa(boolean ascending) throws SQLException {
        String sql = ascending
                ? "SELECT * FROM students ORDER BY gpa ASC"
                : "SELECT * FROM students ORDER BY gpa DESC";
        return query(sql);
    }

    public List<Student> findByBirthMonth(int month) throws SQLException {
        List<Student> all = findAll();
        List<Student> result = new ArrayList<>();
        for (Student s : all) {
            if (s.getBirthMonth() == month) result.add(s);
        }
        return result;
    }

    public List<String> getAllHomerooms() throws SQLException {
        List<String> rooms = new ArrayList<>();
        String sql = "SELECT DISTINCT homeroom FROM students ORDER BY homeroom";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) rooms.add(rs.getString("homeroom"));
        }
        return rooms;
    }

    public boolean exists(String studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        }
        return false;
    }

    private List<Student> query(String sql) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapRows(rs);
        }
    }

    private List<Student> mapRows(ResultSet rs) throws SQLException {
        List<Student> list = new ArrayList<>();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("student_id"),
                rs.getString("full_name"),
                rs.getLong("date_of_birth"),
                rs.getString("major"),
                rs.getDouble("gpa"),
                rs.getString("homeroom")
        );
    }
}

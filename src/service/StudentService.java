package service;

import dao.StudentDAO;
import model.Student;
import util.Validator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StudentService {
    private final StudentDAO dao = new StudentDAO();

    public void init() throws SQLException {
        dao.createTableIfNotExists();
    }

    public String addStudent(Student s) throws SQLException {
        String major = Validator.normalizeMajor(s.getMajor());
        if (!Validator.isValidMajor(major))
            return "Ngành đào tạo chỉ được là CNTT hoặc KTPM.";
        s.setMajor(major);

        if (!Validator.isValidStudentId(s.getStudentId(), major))
            return "Mã sinh viên không hợp lệ. Phải có 10 chữ số, bắt đầu bằng "
                    + (major.equals("CNTT") ? "455105xxxx" : "455109xxxx");

        if (dao.exists(s.getStudentId()))
            return "Mã sinh viên " + s.getStudentId() + " đã tồn tại.";

        if (!Validator.isValidName(s.getFullName()))
            return "Họ tên không được để trống.";
        s.setFullName(Validator.normalizeName(s.getFullName()));

        LocalDate dob = s.getBirthAsLocalDate();
        if (!Validator.isValidAge(dob))
            return "Tuổi sinh viên phải từ 15 đến 110.";

        if (!Validator.isValidGpa(s.getGpa()))
            return "Điểm trung bình phải trong khoảng [0.0, 10.0].";

        if (s.getHomeroom() == null || s.getHomeroom().trim().isEmpty())
            return "Lớp sinh hoạt không được để trống.";
        s.setHomeroom(s.getHomeroom().trim().toUpperCase());

        dao.insert(s);
        return "Thêm sinh viên " + s.getFullName() + " thành công.";
    }

    public String deleteStudent(String studentId) throws SQLException {
        if (!dao.exists(studentId))
            return "Không tìm thấy sinh viên có mã " + studentId;
        Student s = dao.findById(studentId);
        dao.delete(studentId);
        return "Đã xóa sinh viên " + s.getFullName() + " (mã: " + studentId + ")";
    }

    public String updateStudent(Student s) throws SQLException {
        if (!dao.exists(s.getStudentId()))
            return "Không tìm thấy sinh viên có mã " + s.getStudentId();

        String major = Validator.normalizeMajor(s.getMajor());
        if (!Validator.isValidMajor(major))
            return "Ngành đào tạo chỉ được là CNTT hoặc KTPM.";
        s.setMajor(major);

        if (!Validator.isValidStudentId(s.getStudentId(), major))
            return "Mã sinh viên không khớp với ngành " + major;

        if (!Validator.isValidName(s.getFullName()))
            return "Họ tên không được để trống.";
        s.setFullName(Validator.normalizeName(s.getFullName()));

        LocalDate dob = s.getBirthAsLocalDate();
        if (!Validator.isValidAge(dob))
            return "Tuổi sinh viên phải từ 15 đến 110.";

        if (!Validator.isValidGpa(s.getGpa()))
            return "Điểm trung bình phải trong khoảng [0.0, 10.0].";

        if (s.getHomeroom() == null || s.getHomeroom().trim().isEmpty())
            return "Lớp sinh hoạt không được để trống.";
        s.setHomeroom(s.getHomeroom().trim().toUpperCase());

        dao.update(s);
        return "Cập nhật sinh viên " + s.getFullName() + " thành công.";
    }

    public Student findById(String studentId) throws SQLException {
        return dao.findById(studentId);
    }

    public List<Student> findAll() throws SQLException {
        return dao.findAll();
    }

    public List<Student> findByHomeroom(String homeroom) throws SQLException {
        return dao.findByHomeroom(homeroom.trim().toUpperCase());
    }

    public List<Student> findByMajor(String major) throws SQLException {
        return dao.findByMajor(Validator.normalizeMajor(major));
    }

    public List<Student> findAllOrderByGpa(boolean ascending) throws SQLException {
        return dao.findAllOrderByGpa(ascending);
    }

    public List<Student> findByBirthMonth(int month) throws SQLException {
        return dao.findByBirthMonth(month);
    }

    public List<String> getAllHomerooms() throws SQLException {
        return dao.getAllHomerooms();
    }
}
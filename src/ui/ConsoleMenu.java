package ui;

import model.Student;
import service.StudentService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private final StudentService service;
    private final Scanner sc;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ConsoleMenu(StudentService service) {
        this.service = service;
        this.sc = new Scanner(System.in);
    }

    public void run() {
        System.out.println("=== QUẢN LÝ SINH VIÊN ===");
        System.out.println("Ngành: CNTT & KTPM | Database: MySQL");

        while (true) {
            System.out.println();
            System.out.println("1.  Thêm sinh viên");
            System.out.println("2.  Xóa sinh viên");
            System.out.println("3.  Sửa sinh viên");
            System.out.println("4.  Xem chi tiết sinh viên");
            System.out.println("5.  Danh sách tất cả sinh viên");
            System.out.println("6.  Danh sách theo lớp sinh hoạt");
            System.out.println("7.  Danh sách theo ngành");
            System.out.println("8.  Danh sách sắp xếp theo điểm trung bình");
            System.out.println("9.  Danh sách sinh viên sinh trong tháng");
            System.out.println("10. Nhập 10 sinh viên mẫu");
            System.out.println("0.  Thoát");
            System.out.println();

            int choice = readInt("Chọn: ");
            System.out.println();

            switch (choice) {
                case 1  -> addStudent();
                case 2  -> deleteStudent();
                case 3  -> updateStudent();
                case 4  -> viewStudent();
                case 5  -> listAll();
                case 6  -> listByHomeroom();
                case 7  -> listByMajor();
                case 8  -> listByGpa();
                case 9  -> listByMonth();
                case 10 -> insertSample();
                case 0  -> { System.out.println("Thoát chương trình."); return; }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void addStudent() {
        System.out.println("--- Thêm sinh viên mới ---");
        Student s = inputStudent();
        if (s == null) return;
        try {
            System.out.println(service.addStudent(s));
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        System.out.println("--- Xóa sinh viên ---");
        String id = readString("Mã sinh viên: ");
        System.out.print("Xác nhận xóa? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Đã hủy.");
            return;
        }
        try {
            System.out.println(service.deleteStudent(id));
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void updateStudent() {
        System.out.println("--- Sửa sinh viên ---");
        String id = readString("Mã sinh viên cần sửa: ");
        try {
            Student existing = service.findById(id);
            if (existing == null) {
                System.out.println("Không tìm thấy sinh viên có mã " + id);
                return;
            }
            System.out.println("Thông tin hiện tại:");
            TablePrinter.printDetail(existing);
            System.out.println("Nhập thông tin mới (Enter để giữ nguyên):");
            Student updated = inputStudentWithDefaults(existing);
            if (updated == null) return;
            System.out.println(service.updateStudent(updated));
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void viewStudent() {
        System.out.println("--- Xem chi tiết ---");
        String id = readString("Mã sinh viên: ");
        try {
            Student s = service.findById(id);
            if (s == null) System.out.println("Không tìm thấy sinh viên có mã " + id);
            else TablePrinter.printDetail(s);
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void listAll() {
        try {
            TablePrinter.printTable(service.findAll(), "DANH SÁCH TẤT CẢ SINH VIÊN");
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void listByHomeroom() {
        try {
            List<String> rooms = service.getAllHomerooms();
            if (rooms.isEmpty()) { System.out.println("Chưa có dữ liệu."); return; }
            System.out.println("Các lớp hiện có: " + String.join(", ", rooms));
            String room = readString("Nhập tên lớp: ");
            TablePrinter.printTable(service.findByHomeroom(room), "SINH VIÊN LỚP " + room.toUpperCase());
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void listByMajor() {
        System.out.println("1. CNTT   2. KTPM");
        int ch = readInt("Chọn ngành: ");
        String major = ch == 1 ? "CNTT" : ch == 2 ? "KTPM" : null;
        if (major == null) { System.out.println("Lựa chọn không hợp lệ."); return; }
        try {
            TablePrinter.printTable(service.findByMajor(major), "SINH VIÊN NGÀNH " + major);
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void listByGpa() {
        System.out.println("1. Tăng dần   2. Giảm dần");
        int ch = readInt("Chọn: ");
        boolean asc = ch != 2;
        try {
            TablePrinter.printTable(service.findAllOrderByGpa(asc),
                    "SINH VIÊN SẮP XẾP THEO ĐTB " + (asc ? "(tăng dần)" : "(giảm dần)"));
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void listByMonth() {
        int month = readInt("Nhập tháng sinh (1-12): ");
        if (month < 1 || month > 12) { System.out.println("Tháng không hợp lệ."); return; }
        try {
            TablePrinter.printTable(service.findByBirthMonth(month), "SINH VIÊN SINH THÁNG " + month);
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void insertSample() {
        System.out.print("Thêm 10 sinh viên mẫu vào CSDL? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) { System.out.println("Đã hủy."); return; }

        Object[][] data = {
                {"4551051001", "Nguyễn Văn An",   "05/03/2003", "CNTT", 8.5, "CNTT01"},
                {"4551051002", "Trần Thị Bảo",    "12/07/2002", "CNTT", 7.2, "CNTT01"},
                {"4551051003", "Lê Hoàng Cường",  "20/11/2003", "CNTT", 9.1, "CNTT01"},
                {"4551051004", "Phạm Thị Dung",   "08/03/2004", "CNTT", 6.8, "CNTT02"},
                {"4551051005", "Hoàng Minh Đức",  "15/05/2002", "CNTT", 7.9, "CNTT02"},
                {"4551091001", "Vũ Thị Hoa",      "22/09/2003", "KTPM", 8.3, "KTPM01"},
                {"4551091002", "Đặng Văn Khoa",   "30/01/2004", "KTPM", 5.5, "KTPM01"},
                {"4551091003", "Bùi Thị Lan",     "17/06/2003", "KTPM", 9.5, "KTPM01"},
                {"4551091004", "Ngô Văn Mạnh",    "25/12/2002", "KTPM", 7.0, "KTPM02"},
                {"4551091005", "Đinh Thị Ngọc",   "03/08/2003", "KTPM", 8.8, "KTPM02"},
        };

        int ok = 0, fail = 0;
        for (Object[] row : data) {
            try {
                LocalDate date = LocalDate.parse((String) row[2], FMT);
                Student s = new Student(
                        (String) row[0],
                        (String) row[1],
                        Student.toEpoch(date),
                        (String) row[3],
                        (Double) row[4],
                        (String) row[5]
                );
                String msg = service.addStudent(s);
                System.out.println(msg);
                if (msg.startsWith("Thêm")) ok++; else fail++;
            } catch (Exception e) {
                System.out.println("Lỗi sinh viên " + row[1] + ": " + e.getMessage());
                fail++;
            }
        }
        System.out.println("\nKết quả: " + ok + " thành công, " + fail + " thất bại.");
    }

    private Student inputStudent() {
        Student s = new Student();

        String major;
        while (true) {
            major = readString("Ngành (CNTT/KTPM): ").toUpperCase().trim();
            if (major.equals("CNTT") || major.equals("KTPM")) break;
            System.out.println("Chỉ được nhập CNTT hoặc KTPM.");
        }
        s.setMajor(major);

        String startWith = major.equals("CNTT") ? "455105" : "455109";
        String hint      = major.equals("CNTT") ? "455105xxxx" : "455109xxxx";
        String id;
        while (true) {
            id = readString("Mã sinh viên (10 số, bắt đầu " + hint + "): ").trim();
            if (id.matches("\\d{10}") && id.startsWith(startWith)) break;
            System.out.println("Mã SV phải có 10 chữ số, bắt đầu bằng " + startWith);
        }
        s.setStudentId(id);

        s.setFullName(readString("Họ và tên: "));
        LocalDate dob = readDate("Ngày sinh (dd/MM/yyyy): ");
        s.setDateOfBirth(Student.toEpoch(dob));
        s.setGpa(readDouble("Điểm trung bình [0.0 - 10.0]: "));
        s.setHomeroom(readString("Lớp sinh hoạt: "));
        return s;
    }

    private Student inputStudentWithDefaults(Student e) {
        try {
            Student s = new Student();
            s.setStudentId(e.getStudentId());

            System.out.print("Họ và tên [" + e.getFullName() + "]: ");
            String name = sc.nextLine().trim();
            s.setFullName(name.isEmpty() ? e.getFullName() : name);

            System.out.print("Ngày sinh [" + e.getBirthFormatted() + "]: ");
            String dobStr = sc.nextLine().trim();
            LocalDate dob = dobStr.isEmpty() ? e.getBirthAsLocalDate() : LocalDate.parse(dobStr, FMT);
            s.setDateOfBirth(Student.toEpoch(dob));

            System.out.print("Ngành [" + e.getMajor() + "]: ");
            String major = sc.nextLine().trim();
            s.setMajor(major.isEmpty() ? e.getMajor() : major.toUpperCase());

            System.out.print("Điểm TB [" + e.getGpa() + "]: ");
            String gpaStr = sc.nextLine().trim();
            s.setGpa(gpaStr.isEmpty() ? e.getGpa() : Double.parseDouble(gpaStr));

            System.out.print("Lớp sinh hoạt [" + e.getHomeroom() + "]: ");
            String room = sc.nextLine().trim();
            s.setHomeroom(room.isEmpty() ? e.getHomeroom() : room);

            return s;
        } catch (Exception ex) {
            System.out.println("Lỗi nhập liệu: " + ex.getMessage());
            return null;
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số nguyên.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số thực.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return LocalDate.parse(input, FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Định dạng ngày không đúng. Vui lòng nhập dd/MM/yyyy.");
            }
        }
    }
}

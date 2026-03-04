package ui;

import model.Student;

import java.util.List;

public class TablePrinter {

    public static void printTable(List<Student> students, String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("-".repeat(80));
        System.out.printf("%-12s  %-28s  %-12s  %-6s  %5s  %-10s%n",
                "Mã SV", "Họ và Tên", "Ngày Sinh", "Ngành", "ĐTB", "Lớp SH");
        System.out.println("-".repeat(80));

        if (students == null || students.isEmpty()) {
            System.out.println("Không có sinh viên nào.");
            System.out.println();
            return;
        }

        for (Student s : students) {
            System.out.printf("%-12s  %-28s  %-12s  %-6s  %5.2f  %-10s%n",
                    s.getStudentId(),
                    truncate(s.getFullName(), 28),
                    s.getBirthFormatted(),
                    s.getMajor(),
                    s.getGpa(),
                    s.getHomeroom());
        }
        System.out.println("-".repeat(80));
        System.out.println("Tổng: " + students.size() + " sinh viên");
        System.out.println();
    }

    public static void printDetail(Student s) {
        if (s == null) {
            System.out.println("Không tìm thấy sinh viên.");
            return;
        }
        System.out.println();
        System.out.println("Mã SV       : " + s.getStudentId());
        System.out.println("Họ tên      : " + s.getFullName());
        System.out.println("Ngày sinh   : " + s.getBirthFormatted());
        System.out.println("Ngành       : " + s.getMajor());
        System.out.printf( "Điểm TB     : %.2f%n", s.getGpa());
        System.out.println("Lớp sinh HT : " + s.getHomeroom());
        System.out.println();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "." : s;
    }
}
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import config.DatabaseConfig;
import service.StudentService;
import ui.ConsoleMenu;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        System.out.println("Đang kết nối MySQL...");
        try {
            StudentService service = new StudentService();
            service.init();
            System.out.println("Kết nối thành công.");

            ConsoleMenu menu = new ConsoleMenu(service);
            menu.run();

        } catch (SQLException e) {
            System.err.println("Không thể kết nối MySQL: " + e.getMessage());
            System.err.println("Kiểm tra lại:");
            System.err.println("  1. MySQL đang chạy chưa?");
            System.err.println("  2. Đã tạo database 'student_manager' chưa?");
            System.err.println("     CREATE DATABASE student_manager;");
            System.err.println("  3. Username/password trong DatabaseConfig.java có đúng không?");
        } finally {
            DatabaseConfig.closeConnection();
        }
    }
}
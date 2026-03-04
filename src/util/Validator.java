package util;

import java.time.LocalDate;
import java.time.Period;

public class Validator {

    public static boolean isValidStudentId(String id, String major) {
        if (id == null || !id.matches("\\d{10}")) return false;
        if ("CNTT".equalsIgnoreCase(major)) return id.startsWith("455105");
        if ("KTPM".equalsIgnoreCase(major)) return id.startsWith("455109");
        return false;
    }

    public static boolean isValidMajor(String major) {
        return "CNTT".equalsIgnoreCase(major) || "KTPM".equalsIgnoreCase(major);
    }

    public static boolean isValidAge(LocalDate dob) {
        if (dob == null) return false;
        LocalDate now = LocalDate.now();
        if (dob.isAfter(now)) return false;
        int age = Period.between(dob, now).getYears();
        return age >= 15 && age <= 110;
    }

    public static boolean isValidGpa(double gpa) {
        return gpa >= 0.0 && gpa <= 10.0;
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public static String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) return "";
        String[] words = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) sb.append(word.substring(1).toLowerCase());
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static String normalizeMajor(String major) {
        if (major == null) return "";
        return major.trim().toUpperCase();
    }
}

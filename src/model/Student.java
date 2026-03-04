package model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Student {
    private String studentId;
    private String fullName;
    private long dateOfBirth;
    private String major;
    private double gpa;
    private String homeroom;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Student() {}

    public Student(String studentId, String fullName, long dateOfBirth,
                   String major, double gpa, String homeroom) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.major = major;
        this.gpa = gpa;
        this.homeroom = homeroom;
    }

    public static long toEpoch(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
    }

    public LocalDate getBirthAsLocalDate() {
        return Instant.ofEpochSecond(dateOfBirth)
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    public String getBirthFormatted() {
        return getBirthAsLocalDate().format(FMT);
    }

    public int getBirthMonth() {
        return getBirthAsLocalDate().getMonthValue();
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public long getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(long dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }

    public String getHomeroom() { return homeroom; }
    public void setHomeroom(String homeroom) { this.homeroom = homeroom; }
}
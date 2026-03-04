CREATE DATABASE IF NOT EXISTS student_manager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_manager;

CREATE TABLE IF NOT EXISTS students (
    student_id    VARCHAR(10)   NOT NULL,
    full_name     VARCHAR(100)  NOT NULL,
    date_of_birth BIGINT        NOT NULL,
    major         VARCHAR(10)   NOT NULL,
    gpa           DECIMAL(4,2)  NOT NULL,
    homeroom      VARCHAR(20)   NOT NULL,
    PRIMARY KEY (student_id),
    CONSTRAINT chk_major CHECK (major IN ('CNTT', 'KTPM')),
    CONSTRAINT chk_gpa   CHECK (gpa BETWEEN 0.0 AND 10.0)
);

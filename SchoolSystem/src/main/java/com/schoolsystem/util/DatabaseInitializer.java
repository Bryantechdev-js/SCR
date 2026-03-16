package com.schoolsystem.util;

import com.schoolsystem.config.DatabaseConfig;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class DatabaseInitializer {

    public static void createTables() {
        Connection c = DatabaseConfig.getConnection();
        boolean my = DatabaseConfig.isMySQL();
        String AI   = my ? "AUTO_INCREMENT" : "AUTOINCREMENT";
        String BOOL = my ? "TINYINT(1)" : "INTEGER";

        String[] ddl = {
            // users
            """
            CREATE TABLE IF NOT EXISTS users (
                id        INTEGER PRIMARY KEY %s,
                username  VARCHAR(60) UNIQUE NOT NULL,
                password  VARCHAR(255) NOT NULL,
                full_name VARCHAR(120) NOT NULL,
                email     VARCHAR(120),
                phone     VARCHAR(30),
                role      VARCHAR(10) NOT NULL CHECK(role IN ('ADMIN','LECTURER')),
                active    %s DEFAULT 1,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )""".formatted(AI, BOOL),

            // classes
            """
            CREATE TABLE IF NOT EXISTS classes (
                id   INTEGER PRIMARY KEY %s,
                name VARCHAR(60) UNIQUE NOT NULL,
                description VARCHAR(200)
            )""".formatted(AI),

            // subjects
            """
            CREATE TABLE IF NOT EXISTS subjects (
                id   INTEGER PRIMARY KEY %s,
                name VARCHAR(120) NOT NULL,
                code VARCHAR(30) UNIQUE NOT NULL,
                description VARCHAR(200)
            )""".formatted(AI),

            // class_subjects
            """
            CREATE TABLE IF NOT EXISTS class_subjects (
                id          INTEGER PRIMARY KEY %s,
                class_id    INTEGER NOT NULL,
                subject_id  INTEGER NOT NULL,
                lecturer_id INTEGER,
                UNIQUE(class_id, subject_id),
                FOREIGN KEY(class_id)    REFERENCES classes(id)  ON DELETE CASCADE,
                FOREIGN KEY(subject_id)  REFERENCES subjects(id) ON DELETE CASCADE,
                FOREIGN KEY(lecturer_id) REFERENCES users(id)    ON DELETE SET NULL
            )""".formatted(AI),

            // students
            """
            CREATE TABLE IF NOT EXISTS students (
                id             INTEGER PRIMARY KEY %s,
                student_number VARCHAR(30) UNIQUE NOT NULL,
                first_name     VARCHAR(60) NOT NULL,
                last_name      VARCHAR(60) NOT NULL,
                date_of_birth  DATE,
                gender         VARCHAR(10),
                class_id       INTEGER,
                guardian_name  VARCHAR(120),
                guardian_phone VARCHAR(30),
                address        VARCHAR(250),
                active         %s DEFAULT 1,
                created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(class_id) REFERENCES classes(id) ON DELETE SET NULL
            )""".formatted(AI, BOOL),

            // grading_rules
            """
            CREATE TABLE IF NOT EXISTS grading_rules (
                id         INTEGER PRIMARY KEY %s,
                grade      VARCHAR(5) NOT NULL,
                min_score  REAL NOT NULL,
                max_score  REAL NOT NULL,
                remark     VARCHAR(60),
                gpa_points REAL DEFAULT 0
            )""".formatted(AI),

            // semesters
            """
            CREATE TABLE IF NOT EXISTS semesters (
                id            INTEGER PRIMARY KEY %s,
                name          VARCHAR(60) NOT NULL,
                academic_year VARCHAR(20) NOT NULL,
                is_current    %s DEFAULT 0
            )""".formatted(AI, BOOL),

            // marks  (total_score stored, computed in Java)
            """
            CREATE TABLE IF NOT EXISTS marks (
                id          INTEGER PRIMARY KEY %s,
                student_id  INTEGER NOT NULL,
                subject_id  INTEGER NOT NULL,
                class_id    INTEGER NOT NULL,
                semester_id INTEGER NOT NULL,
                test_score  REAL DEFAULT 0,
                exam_score  REAL DEFAULT 0,
                total_score REAL DEFAULT 0,
                entered_by  INTEGER,
                entered_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                UNIQUE(student_id, subject_id, semester_id),
                FOREIGN KEY(student_id)  REFERENCES students(id) ON DELETE CASCADE,
                FOREIGN KEY(subject_id)  REFERENCES subjects(id) ON DELETE CASCADE,
                FOREIGN KEY(class_id)    REFERENCES classes(id)  ON DELETE CASCADE,
                FOREIGN KEY(semester_id) REFERENCES semesters(id) ON DELETE CASCADE
            )""".formatted(AI),

            // audit_log
            """
            CREATE TABLE IF NOT EXISTS audit_log (
                id       INTEGER PRIMARY KEY %s,
                user_id  INTEGER,
                action   VARCHAR(100) NOT NULL,
                detail   TEXT,
                log_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )""".formatted(AI)
        };

        try (Statement st = c.createStatement()) {
            for (String sql : ddl) st.execute(sql);
            seedGrading(c);
            seedSemester(c);
        } catch (SQLException e) {
            throw new RuntimeException("DB init failed: " + e.getMessage(), e);
        }
    }

    private static void seedGrading(Connection c) throws SQLException {
        try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM grading_rules")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }
        String sql = "INSERT INTO grading_rules(grade,min_score,max_score,remark,gpa_points) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            Object[][] rows = {
                {"A",70.0,100.0,"Excellent",  4.0},
                {"B",60.0, 69.9,"Very Good",  3.0},
                {"C",50.0, 59.9,"Good",       2.0},
                {"D",45.0, 49.9,"Pass",       1.0},
                {"F", 0.0, 44.9,"Fail",       0.0}
            };
            for (Object[] r : rows) {
                ps.setString(1,(String)r[0]); ps.setDouble(2,(Double)r[1]);
                ps.setDouble(3,(Double)r[2]); ps.setString(4,(String)r[3]);
                ps.setDouble(5,(Double)r[4]); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedSemester(Connection c) throws SQLException {
        try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM semesters")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO semesters(name,academic_year,is_current) VALUES(?,?,1)")) {
            ps.setString(1,"Third Term"); ps.setString(2,"2024/2025"); ps.executeUpdate();
        }
    }

    public static void createDefaultAdmin() {
        try (ResultSet rs = DatabaseConfig.getConnection().createStatement()
                .executeQuery("SELECT COUNT(*) FROM users WHERE role='ADMIN'")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        } catch (SQLException e) { return; }
        String hash = BCrypt.hashpw("admin123", BCrypt.gensalt(12));
        try (PreparedStatement ps = DatabaseConfig.getConnection().prepareStatement(
                "INSERT INTO users(username,password,full_name,role) VALUES(?,?,?,?)")) {
            ps.setString(1,"admin"); ps.setString(2,hash);
            ps.setString(3,"System Administrator"); ps.setString(4,"ADMIN");
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Admin seed error: " + e.getMessage());
        }
    }
}

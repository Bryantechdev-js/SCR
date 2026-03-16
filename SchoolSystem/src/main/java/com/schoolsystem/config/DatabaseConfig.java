package com.schoolsystem.config;

import java.io.File;
import java.sql.*;
import java.util.logging.Logger;

/**
 * DB config: tries MySQL (XAMPP) first, auto-falls back to SQLite.
 * IMPORTANT: No module-info.java — all drivers loaded via Class.forName at runtime.
 */
public class DatabaseConfig {
    private static final Logger log = Logger.getLogger(DatabaseConfig.class.getName());

    private static final String MYSQL_URL =
        "jdbc:mysql://localhost:3306/schoolsystem" +
        "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASS = "";

    public static final String DATA_DIR   = System.getProperty("user.home") + "/SchoolSystem";
    private static final String SQLITE_URL = "jdbc:sqlite:" + DATA_DIR + "/schoolsystem.db";

    private static Connection conn;
    private static boolean usingMySQL = false;

    public static void initialize() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASS);
            usingMySQL = true;
            log.info("Connected to MySQL");
        } catch (Exception e) {
            log.warning("MySQL unavailable → SQLite fallback. Reason: " + e.getMessage());
            initSQLite();
        }
    }

    private static void initSQLite() {
        try {
            new File(DATA_DIR).mkdirs();
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(SQLITE_URL);
            try (Statement s = conn.createStatement()) {
                s.execute("PRAGMA journal_mode=WAL");
                s.execute("PRAGMA foreign_keys=ON");
            }
            usingMySQL = false;
            log.info("Connected to SQLite: " + SQLITE_URL);
        } catch (Exception ex) {
            throw new RuntimeException("FATAL: No database available — " + ex.getMessage(), ex);
        }
    }

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) { log.warning("Reconnecting..."); initialize(); }
        } catch (SQLException ignored) { initialize(); }
        return conn;
    }

    public static boolean isMySQL() { return usingMySQL; }

    public static void close() {
        try { if (conn != null && !conn.isClosed()) conn.close(); } catch (SQLException ignored) {}
    }
}

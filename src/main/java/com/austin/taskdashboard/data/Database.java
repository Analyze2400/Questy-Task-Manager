package com.austin.taskdashboard.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String DB_URL = "jdbc:sqlite:questy.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement pragma = conn.createStatement()) {
            pragma.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeSchema() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS currency_balance (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    amount INTEGER NOT NULL DEFAULT 0
                );
            """);

            stmt.execute("""
                INSERT OR IGNORE INTO currency_balance (id, amount) VALUES (1, 0);
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    priority TEXT NOT NULL,
                    type TEXT NOT NULL,
                    due_date TEXT,
                    completed_date TEXT,
                    done INTEGER NOT NULL DEFAULT 0
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pantry (
                    category_kind TEXT NOT NULL,
                    category_value TEXT NOT NULL,
                    count INTEGER NOT NULL DEFAULT 0,
                    PRIMARY KEY (category_kind, category_value)
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS rewards (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    currency_cost INTEGER NOT NULL DEFAULT 0
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS recipe_requirements (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    reward_id INTEGER NOT NULL,
                    category_kind TEXT NOT NULL,
                    category_value TEXT NOT NULL,
                    count INTEGER NOT NULL,
                    FOREIGN KEY (reward_id) REFERENCES rewards(id) ON DELETE CASCADE
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bounties (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    period TEXT NOT NULL,
                    requirement_type TEXT NOT NULL,
                    target_currency INTEGER,
                    target_category_kind TEXT,
                    target_category_value TEXT,
                    target_ingredient_count INTEGER,
                    current_progress INTEGER NOT NULL DEFAULT 0,
                    claimed INTEGER NOT NULL DEFAULT 0,
                    reward_type TEXT NOT NULL,
                    reward_currency_amount INTEGER,
                    created_at TEXT NOT NULL,
                    expires_at TEXT NOT NULL
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS app_state (
                    key TEXT PRIMARY KEY,
                    value TEXT
                );
            """);
        }
    }
}
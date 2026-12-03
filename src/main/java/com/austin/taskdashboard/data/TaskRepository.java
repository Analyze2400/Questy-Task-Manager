package com.austin.taskdashboard.data;

import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.Task;
import com.austin.taskdashboard.model.TaskType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskRepository {

    public Task create(Task task) throws SQLException {
        String sql = """
            INSERT INTO tasks (title, difficulty, priority, type, due_date, completed_date, done)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindTaskFields(stmt, task);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getInt(1));
                }
            }
        }
        return task;
    }

    public Optional<Task> findById(int id) throws SQLException {
        String sql = "SELECT * FROM tasks WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Task> findAll() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY due_date ASC";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tasks.add(mapRow(rs));
            }
        }
        return tasks;
    }

    public List<Task> findIncomplete() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE done = 0 ORDER BY due_date ASC";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tasks.add(mapRow(rs));
            }
        }
        return tasks;
    }

    public void update(Task task) throws SQLException {
        String sql = """
            UPDATE tasks
            SET title = ?, difficulty = ?, priority = ?, type = ?, due_date = ?, completed_date = ?, done = ?
            WHERE id = ?
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindTaskFields(stmt, task);
            stmt.setInt(8, task.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Persists an already-completed task: writes its completed_date/done
     * state, deposits the given currency, and increments THREE independent
     * pantry counters — one for its difficulty, one for its type, one for
     * its priority — all in a single transaction.
     * Caller must call task.markComplete() and compute currencyEarned
     * (via CurrencyCalculator) BEFORE calling this method.
     */
    public void completeTask(Task task, int currencyEarned) throws SQLException {
        if (!task.isDone() || task.getCompletedDate() == null) {
            throw new IllegalArgumentException(
                    "Task must already be marked complete before calling completeTask().");
        }

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement stmt = conn.prepareStatement("""
                        UPDATE tasks
                        SET done = 1, completed_date = ?
                        WHERE id = ?
                    """)) {
                    stmt.setString(1, task.getCompletedDate().toString());
                    stmt.setInt(2, task.getId());
                    stmt.executeUpdate();
                }

                incrementPantry(conn, "DIFFICULTY", task.getDifficulty().name());
                incrementPantry(conn, "TYPE", task.getType().name());
                incrementPantry(conn, "PRIORITY", task.getPriority().name());

                try (PreparedStatement stmt = conn.prepareStatement("""
                        UPDATE currency_balance
                        SET amount = amount + ?
                        WHERE id = 1
                    """)) {
                    stmt.setInt(1, currencyEarned);
                    stmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void incrementPantry(Connection conn, String kind, String value) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("""
                INSERT INTO pantry (category_kind, category_value, count)
                VALUES (?, ?, 1)
                ON CONFLICT (category_kind, category_value)
                DO UPDATE SET count = count + 1
            """)) {
            stmt.setString(1, kind);
            stmt.setString(2, value);
            stmt.executeUpdate();
        }
    }

    private void bindTaskFields(PreparedStatement stmt, Task task) throws SQLException {
        stmt.setString(1, task.getTitle());
        stmt.setString(2, task.getDifficulty().name());
        stmt.setString(3, task.getPriority().name());
        stmt.setString(4, task.getType().name());
        stmt.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
        stmt.setString(6, task.getCompletedDate() != null ? task.getCompletedDate().toString() : null);
        stmt.setBoolean(7, task.isDone());
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        String completedStr = rs.getString("completed_date");
        LocalDateTime completedDate = completedStr != null ? LocalDateTime.parse(completedStr) : null;

        return Task.fromStorage(
                rs.getInt("id"),
                rs.getString("title"),
                Difficulty.valueOf(rs.getString("difficulty")),
                Priority.valueOf(rs.getString("priority")),
                TaskType.valueOf(rs.getString("type")),
                rs.getString("due_date") != null ? LocalDateTime.parse(rs.getString("due_date")) : null,
                completedDate,
                rs.getBoolean("done")
        );
    }
}
package com.austin.taskdashboard.data;

import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.TaskType;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class PantryRepository {

    public Map<IngredientCategory, Integer> getAllCounts() throws SQLException {
        Map<IngredientCategory, Integer> counts = new LinkedHashMap<>();

        for (Difficulty d : Difficulty.values()) {
            counts.put(d, 0);
        }
        for (TaskType t : TaskType.values()) {
            counts.put(t, 0);
        }
        for (Priority p : Priority.values()) {
            counts.put(p, 0);
        }

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM pantry")) {

            while (rs.next()) {
                IngredientCategory category = IngredientCategory.fromKindAndName(
                        rs.getString("category_kind"), rs.getString("category_value"));
                counts.put(category, rs.getInt("count"));
            }
        }

        return counts;
    }
}
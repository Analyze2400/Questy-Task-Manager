package com.austin.taskdashboard.data;

import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.IngredientRequirement;
import com.austin.taskdashboard.model.Pantry;
import com.austin.taskdashboard.model.Recipe;
import com.austin.taskdashboard.model.Reward;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RewardRepository {

    public Reward create(Reward reward) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO rewards (name, currency_cost) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, reward.getName());
                    stmt.setInt(2, reward.getCurrencyCost());
                    stmt.executeUpdate();

                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            reward.setId(keys.getInt(1));
                        }
                    }
                }

                if (reward.hasRecipe()) {
                    insertRecipeRequirements(conn, reward.getId(), reward.getRecipe());
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return reward;
    }

    public Optional<Reward> findById(int id) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            Reward reward = null;

            try (PreparedStatement stmt = conn.prepareStatement("SELECT * FROM rewards WHERE id = ?")) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        reward = mapRewardRow(rs);
                    }
                }
            }

            if (reward != null) {
                attachRecipe(conn, reward);
            }
            return Optional.ofNullable(reward);
        }
    }

    public List<Reward> findAll() throws SQLException {
        List<Reward> rewards = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM rewards ORDER BY name ASC")) {

            while (rs.next()) {
                rewards.add(mapRewardRow(rs));
            }
        }

        try (Connection conn = Database.getConnection()) {
            for (Reward reward : rewards) {
                attachRecipe(conn, reward);
            }
        }

        return rewards;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM rewards WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean canRedeem(Reward reward) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            if (reward.hasCurrencyCost() && getCurrentBalance(conn) < reward.getCurrencyCost()) {
                return false;
            }

            if (reward.hasRecipe()) {
                Map<IngredientCategory, Integer> pantry = loadPantry(conn);
                if (!Pantry.canSatisfy(pantry, reward.getRecipe().getRequirements())) {
                    return false;
                }
            }

            return true;
        }
    }

    public void redeem(Reward reward) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                if (reward.hasCurrencyCost() && getCurrentBalance(conn) < reward.getCurrencyCost()) {
                    throw new IllegalStateException("Insufficient currency to redeem this reward.");
                }

                if (reward.hasRecipe()) {
                    Map<IngredientCategory, Integer> pantry = loadPantry(conn);
                    if (!Pantry.canSatisfy(pantry, reward.getRecipe().getRequirements())) {
                        throw new IllegalStateException("Insufficient ingredients to redeem this reward.");
                    }
                }

                if (reward.hasCurrencyCost()) {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE currency_balance SET amount = amount - ? WHERE id = 1")) {
                        stmt.setInt(1, reward.getCurrencyCost());
                        stmt.executeUpdate();
                    }
                }

                if (reward.hasRecipe()) {
                    for (IngredientRequirement req : reward.getRecipe().getRequirements()) {
                        try (PreparedStatement stmt = conn.prepareStatement("""
                                UPDATE pantry SET count = count - ?
                                WHERE category_kind = ? AND category_value = ?
                            """)) {
                            stmt.setInt(1, req.count());
                            stmt.setString(2, req.category().getCategoryKind());
                            stmt.setString(3, req.category().toString());
                            stmt.executeUpdate();
                        }
                    }
                }

                conn.commit();
            } catch (SQLException | IllegalStateException e) {
                conn.rollback();
                if (e instanceof IllegalStateException ise) {
                    throw ise;
                }
                throw (SQLException) e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private int getCurrentBalance(Connection conn) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT amount FROM currency_balance WHERE id = 1");
             ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getInt("amount");
        }
    }

    private Map<IngredientCategory, Integer> loadPantry(Connection conn) throws SQLException {
        Map<IngredientCategory, Integer> pantry = new HashMap<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM pantry")) {
            while (rs.next()) {
                IngredientCategory category = IngredientCategory.fromKindAndName(
                        rs.getString("category_kind"), rs.getString("category_value"));
                pantry.put(category, rs.getInt("count"));
            }
        }
        return pantry;
    }

    private void insertRecipeRequirements(Connection conn, int rewardId, Recipe recipe) throws SQLException {
        String sql = """
            INSERT INTO recipe_requirements (reward_id, category_kind, category_value, count)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (IngredientRequirement req : recipe.getRequirements()) {
                stmt.setInt(1, rewardId);
                stmt.setString(2, req.category().getCategoryKind());
                stmt.setString(3, req.category().toString());
                stmt.setInt(4, req.count());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void attachRecipe(Connection conn, Reward reward) throws SQLException {
        String sql = "SELECT * FROM recipe_requirements WHERE reward_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reward.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                Recipe recipe = new Recipe();
                boolean hasRows = false;

                while (rs.next()) {
                    hasRows = true;
                    IngredientCategory category = IngredientCategory.fromKindAndName(
                            rs.getString("category_kind"), rs.getString("category_value"));
                    recipe.addRequirement(new IngredientRequirement(category, rs.getInt("count")));
                }

                if (hasRows) {
                    reward.setRecipe(recipe);
                }
            }
        }
    }

    private Reward mapRewardRow(ResultSet rs) throws SQLException {
        Reward reward = new Reward(rs.getString("name"), rs.getInt("currency_cost"), null);
        reward.setId(rs.getInt("id"));
        return reward;
    }
}
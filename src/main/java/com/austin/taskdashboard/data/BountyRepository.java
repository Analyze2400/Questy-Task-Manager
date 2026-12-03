package com.austin.taskdashboard.data;

import com.austin.taskdashboard.model.Bounty;
import com.austin.taskdashboard.model.BountyPeriod;
import com.austin.taskdashboard.model.BountyRewardType;
import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.RequirementType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BountyRepository {

    public Bounty create(Bounty bounty) throws SQLException {
        String sql = """
            INSERT INTO bounties (
                name, period, requirement_type, target_currency,
                target_category_kind, target_category_value, target_ingredient_count,
                current_progress, claimed, reward_type, reward_currency_amount,
                created_at, expires_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindBountyFields(stmt, bounty);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    bounty.setId(keys.getInt(1));
                }
            }
        }
        return bounty;
    }

    public Optional<Bounty> findById(int id) throws SQLException {
        String sql = "SELECT * FROM bounties WHERE id = ?";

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

    public List<Bounty> findActive() throws SQLException {
        List<Bounty> bounties = new ArrayList<>();
        String sql = "SELECT * FROM bounties WHERE claimed = 0 AND expires_at > ? ORDER BY expires_at ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, LocalDateTime.now().toString());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bounties.add(mapRow(rs));
                }
            }
        }
        return bounties;
    }

    public List<Bounty> findByPeriod(BountyPeriod period) throws SQLException {
        List<Bounty> bounties = new ArrayList<>();
        String sql = "SELECT * FROM bounties WHERE period = ? ORDER BY expires_at ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, period.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bounties.add(mapRow(rs));
                }
            }
        }
        return bounties;
    }

    public void updateProgress(Bounty bounty) throws SQLException {
        String sql = "UPDATE bounties SET current_progress = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bounty.getCurrentProgress());
            stmt.setInt(2, bounty.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM bounties WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public void deleteExpired() throws SQLException {
        String sql = "DELETE FROM bounties WHERE expires_at <= ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, LocalDateTime.now().toString());
            stmt.executeUpdate();
        }
    }

    /**
     * Claims a completed bounty: marks it claimed, and deposits its reward
     * — either currency or one specific ingredient category into the pantry.
     * chosenCategory is only used when rewardType is RANDOM_INGREDIENT; the
     * actual random selection happens in RedemptionService, not here.
     */
    public void claimBounty(Bounty bounty, IngredientCategory chosenCategory) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                bounty.markClaimed();

                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE bounties SET claimed = 1 WHERE id = ?")) {
                    stmt.setInt(1, bounty.getId());
                    stmt.executeUpdate();
                }

                if (bounty.getRewardType() == BountyRewardType.CURRENCY) {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE currency_balance SET amount = amount + ? WHERE id = 1")) {
                        stmt.setInt(1, bounty.getRewardCurrencyAmount());
                        stmt.executeUpdate();
                    }
                } else {
                    if (chosenCategory == null) {
                        throw new IllegalArgumentException(
                                "chosenCategory is required for RANDOM_INGREDIENT rewards.");
                    }
                    try (PreparedStatement stmt = conn.prepareStatement("""
                            INSERT INTO pantry (category_kind, category_value, count)
                            VALUES (?, ?, 1)
                            ON CONFLICT (category_kind, category_value)
                            DO UPDATE SET count = count + 1
                        """)) {
                        stmt.setString(1, chosenCategory.getCategoryKind());
                        stmt.setString(2, chosenCategory.toString());
                        stmt.executeUpdate();
                    }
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

    private void bindBountyFields(PreparedStatement stmt, Bounty bounty) throws SQLException {
        stmt.setString(1, bounty.getName());
        stmt.setString(2, bounty.getPeriod().name());
        stmt.setString(3, bounty.getRequirementType().name());

        if (bounty.getRequirementType() == RequirementType.CURRENCY) {
            stmt.setInt(4, bounty.getTargetCurrency());
            stmt.setNull(5, java.sql.Types.VARCHAR);
            stmt.setNull(6, java.sql.Types.VARCHAR);
            stmt.setNull(7, java.sql.Types.INTEGER);
        } else {
            stmt.setNull(4, java.sql.Types.INTEGER);
            stmt.setString(5, bounty.getTargetIngredientCategory().getCategoryKind());
            stmt.setString(6, bounty.getTargetIngredientCategory().toString());
            stmt.setInt(7, bounty.getTargetIngredientCount());
        }

        stmt.setInt(8, bounty.getCurrentProgress());
        stmt.setBoolean(9, bounty.isClaimed());
        stmt.setString(10, bounty.getRewardType().name());

        if (bounty.getRewardType() == BountyRewardType.CURRENCY) {
            stmt.setInt(11, bounty.getRewardCurrencyAmount());
        } else {
            stmt.setNull(11, java.sql.Types.INTEGER);
        }

        stmt.setString(12, LocalDateTime.now().toString());
        stmt.setString(13, bounty.getExpiresAt().toString());
    }

    private Bounty mapRow(ResultSet rs) throws SQLException {
        RequirementType requirementType = RequirementType.valueOf(rs.getString("requirement_type"));

        IngredientCategory targetCategory = null;
        int targetIngredientCount = 0;
        int targetCurrency = 0;

        if (requirementType == RequirementType.CURRENCY) {
            targetCurrency = rs.getInt("target_currency");
        } else {
            targetCategory = IngredientCategory.fromKindAndName(
                    rs.getString("target_category_kind"), rs.getString("target_category_value"));
            targetIngredientCount = rs.getInt("target_ingredient_count");
        }

        BountyRewardType rewardType = BountyRewardType.valueOf(rs.getString("reward_type"));
        int rewardCurrencyAmount = rewardType == BountyRewardType.CURRENCY
                ? rs.getInt("reward_currency_amount") : 0;

        return Bounty.fromStorage(
                rs.getInt("id"),
                rs.getString("name"),
                BountyPeriod.valueOf(rs.getString("period")),
                requirementType,
                targetCurrency,
                targetCategory,
                targetIngredientCount,
                rs.getInt("current_progress"),
                rs.getBoolean("claimed"),
                rewardType,
                rewardCurrencyAmount,
                LocalDateTime.parse(rs.getString("created_at")),
                LocalDateTime.parse(rs.getString("expires_at"))
        );
    }
}
package com.austin.taskdashboard.logic;

import com.austin.taskdashboard.data.BountyRepository;
import com.austin.taskdashboard.model.Bounty;
import com.austin.taskdashboard.model.BountyPeriod;
import com.austin.taskdashboard.model.BountyRewardType;
import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.RequirementType;
import com.austin.taskdashboard.model.TaskType;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BountyGenerator {

    private static final ZoneId PACIFIC = ZoneId.of("America/Los_Angeles");
    private static final int BOUNTIES_PER_BATCH = 3;

    private final BountyRepository bountyRepository;
    private final Random random;

    private record Template(String name, RequirementType requirementType, int targetCurrency,
                            IngredientCategory targetCategory, int targetIngredientCount,
                            BountyRewardType rewardType, int rewardCurrencyAmount) {
    }

    private static final List<Template> DAILY_TEMPLATES = List.of(
            new Template("Quick coin", RequirementType.CURRENCY, 20, null, 0, BountyRewardType.CURRENCY, 12),
            new Template("Easy pickings", RequirementType.INGREDIENT, 0, Difficulty.EASY, 2, BountyRewardType.CURRENCY, 10),
            new Template("Home front", RequirementType.INGREDIENT, 0, TaskType.UPKEEP, 1, BountyRewardType.CURRENCY, 14),
            new Template("Personal touch", RequirementType.INGREDIENT, 0, TaskType.PERSONAL, 1, BountyRewardType.CURRENCY, 14),
            new Template("Small priority", RequirementType.INGREDIENT, 0, Priority.LOW, 2, BountyRewardType.CURRENCY, 10),
            new Template("Steady pace", RequirementType.CURRENCY, 35, null, 0, BountyRewardType.RANDOM_INGREDIENT, 0)
    );

    private static final List<Template> WEEKLY_TEMPLATES = List.of(
            new Template("Big earner", RequirementType.CURRENCY, 150, null, 0, BountyRewardType.CURRENCY, 60),
            new Template("Hard worker", RequirementType.INGREDIENT, 0, Difficulty.HARD, 4, BountyRewardType.CURRENCY, 50),
            new Template("Career focus", RequirementType.INGREDIENT, 0, TaskType.CAREER_SCHOOL, 4, BountyRewardType.CURRENCY, 50),
            new Template("High stakes", RequirementType.INGREDIENT, 0, Priority.HIGH, 3, BountyRewardType.CURRENCY, 50),
            new Template("Well rounded", RequirementType.INGREDIENT, 0, Difficulty.MEDIUM, 5, BountyRewardType.RANDOM_INGREDIENT, 0),
            new Template("Big haul", RequirementType.CURRENCY, 200, null, 0, BountyRewardType.RANDOM_INGREDIENT, 0)
    );

    public BountyGenerator(BountyRepository bountyRepository) {
        this.bountyRepository = bountyRepository;
        this.random = new Random();
    }

    /**
     * Checks whether a fresh batch of daily/weekly bounties is needed
     * (fewer than BOUNTIES_PER_BATCH currently active for that period),
     * clears out anything expired, and generates a new batch if needed.
     * Safe to call repeatedly — a no-op if a full batch is already active.
     */
    public void ensureBountiesGenerated() throws SQLException {
        bountyRepository.deleteExpired();

        long activeDailies = bountyRepository.findByPeriod(BountyPeriod.DAILY).stream()
                .filter(b -> !b.isExpired())
                .count();
        if (activeDailies == 0) {
            generateBatch(BountyPeriod.DAILY, DAILY_TEMPLATES, nextDailyExpiration());
        }

        long activeWeeklies = bountyRepository.findByPeriod(BountyPeriod.WEEKLY).stream()
                .filter(b -> !b.isExpired())
                .count();
        if (activeWeeklies == 0) {
            generateBatch(BountyPeriod.WEEKLY, WEEKLY_TEMPLATES, nextWeeklyExpiration());
        }
    }

    private void generateBatch(BountyPeriod period, List<Template> pool, LocalDateTime expiresAt) throws SQLException {
        List<Template> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, random);

        LocalDateTime createdAt = LocalDateTime.now();

        for (int i = 0; i < BOUNTIES_PER_BATCH && i < shuffled.size(); i++) {
            Template template = shuffled.get(i);
            Bounty bounty = new Bounty(template.name(), period, createdAt, expiresAt);
            bounty.setRequirementType(template.requirementType());

            if (template.requirementType() == RequirementType.CURRENCY) {
                bounty.setTargetCurrency(template.targetCurrency());
            } else {
                bounty.setTargetIngredientCategory(template.targetCategory());
                bounty.setTargetIngredientCount(template.targetIngredientCount());
            }

            bounty.setRewardType(template.rewardType());
            if (template.rewardType() == BountyRewardType.CURRENCY) {
                bounty.setRewardCurrencyAmount(template.rewardCurrencyAmount());
            }

            bountyRepository.create(bounty);
        }
    }

    private LocalDateTime nextDailyExpiration() {
        ZonedDateTime now = ZonedDateTime.now(PACIFIC);
        ZonedDateTime nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(PACIFIC);
        return nextMidnight.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }

    private LocalDateTime nextWeeklyExpiration() {
        ZonedDateTime now = ZonedDateTime.now(PACIFIC);
        ZonedDateTime nextFriday = now.toLocalDate()
                .with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
                .atStartOfDay(PACIFIC);

        // If it's already past midnight Friday (i.e. today IS Friday and
        // we're at/after midnight), roll to the FOLLOWING Friday instead.
        if (!nextFriday.isAfter(now)) {
            nextFriday = nextFriday.plusWeeks(1);
        }

        return nextFriday.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }
}
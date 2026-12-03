package com.austin.taskdashboard.model;

import java.time.LocalDateTime;

public class Bounty {

    private int id;
    private String name;
    private BountyPeriod period;

    private RequirementType requirementType;
    private int targetCurrency;
    private IngredientCategory targetIngredientCategory;
    private int targetIngredientCount;

    private int currentProgress;
    private boolean claimed;

    private BountyRewardType rewardType;
    private int rewardCurrencyAmount;

    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public Bounty(String name, BountyPeriod period, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.name = name;
        this.period = period;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.currentProgress = 0;
        this.claimed = false;
    }

    public static Bounty fromStorage(int id, String name, BountyPeriod period,
                                     RequirementType requirementType, int targetCurrency,
                                     IngredientCategory targetIngredientCategory, int targetIngredientCount,
                                     int currentProgress, boolean claimed,
                                     BountyRewardType rewardType, int rewardCurrencyAmount,
                                     LocalDateTime createdAt, LocalDateTime expiresAt) {
        Bounty bounty = new Bounty(name, period, createdAt, expiresAt);
        bounty.id = id;
        bounty.requirementType = requirementType;
        bounty.targetCurrency = targetCurrency;
        bounty.targetIngredientCategory = targetIngredientCategory;
        bounty.targetIngredientCount = targetIngredientCount;
        bounty.currentProgress = currentProgress;
        bounty.claimed = claimed;
        bounty.rewardType = rewardType;
        bounty.rewardCurrencyAmount = rewardCurrencyAmount;
        return bounty;
    }

    public void addProgress(int amount) {
        this.currentProgress += amount;
    }

    public boolean isComplete() {
        int target = (requirementType == RequirementType.CURRENCY) ? targetCurrency : targetIngredientCount;
        return currentProgress >= target;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isClaimable() {
        return isComplete() && !claimed && !isExpired();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BountyPeriod getPeriod() {
        return period;
    }

    public RequirementType getRequirementType() {
        return requirementType;
    }

    public int getTargetCurrency() {
        return targetCurrency;
    }

    public IngredientCategory getTargetIngredientCategory() {
        return targetIngredientCategory;
    }

    public int getTargetIngredientCount() {
        return targetIngredientCount;
    }

    public int getCurrentProgress() {
        return currentProgress;
    }

    public boolean isClaimed() {
        return claimed;
    }

    public BountyRewardType getRewardType() {
        return rewardType;
    }

    public int getRewardCurrencyAmount() {
        return rewardCurrencyAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setRequirementType(RequirementType requirementType) {
        this.requirementType = requirementType;
    }

    public void setTargetCurrency(int targetCurrency) {
        this.targetCurrency = targetCurrency;
    }

    public void setTargetIngredientCategory(IngredientCategory targetIngredientCategory) {
        this.targetIngredientCategory = targetIngredientCategory;
    }

    public void setTargetIngredientCount(int targetIngredientCount) {
        this.targetIngredientCount = targetIngredientCount;
    }

    public void setRewardType(BountyRewardType rewardType) {
        this.rewardType = rewardType;
    }

    public void setRewardCurrencyAmount(int rewardCurrencyAmount) {
        this.rewardCurrencyAmount = rewardCurrencyAmount;
    }

    public void markClaimed() {
        this.claimed = true;
    }
}
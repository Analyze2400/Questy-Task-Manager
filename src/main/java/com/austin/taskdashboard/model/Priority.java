package com.austin.taskdashboard.model;

public enum Priority implements IngredientCategory {
    LOW(1),
    MEDIUM(2),
    HIGH(4);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String getCategoryKind() {
        return "PRIORITY";
    }
}
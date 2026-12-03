package com.austin.taskdashboard.model;

public enum Difficulty implements IngredientCategory {
    EASY(2),
    MEDIUM(5),
    HARD(10);

    private final int weight;

    Difficulty(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String getCategoryKind() {
        return "DIFFICULTY";
    }
}
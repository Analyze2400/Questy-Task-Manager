package com.austin.taskdashboard.model;

public interface IngredientCategory {

    String getCategoryKind();

    static IngredientCategory fromKindAndName(String kind, String name) {
        return switch (kind) {
            case "DIFFICULTY" -> Difficulty.valueOf(name);
            case "TYPE" -> TaskType.valueOf(name);
            case "PRIORITY" -> Priority.valueOf(name);
            default -> throw new IllegalArgumentException("Unknown category kind: " + kind);
        };
    }
}
package com.austin.taskdashboard.model;

public enum TaskType implements IngredientCategory {
    PERSONAL,
    UPKEEP,
    CAREER_SCHOOL;

    @Override
    public String getCategoryKind() {
        return "TYPE";
    }
}
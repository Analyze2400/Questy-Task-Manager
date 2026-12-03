package com.austin.taskdashboard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Recipe {

    private final List<IngredientRequirement> requirements;

    public Recipe() {
        this.requirements = new ArrayList<>();
    }

    public void addRequirement(IngredientRequirement requirement) {
        requirements.add(requirement);
    }

    public List<IngredientRequirement> getRequirements() {
        return Collections.unmodifiableList(requirements);
    }
}
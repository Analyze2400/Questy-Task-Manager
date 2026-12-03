package com.austin.taskdashboard.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Pantry {

    private final Map<IngredientCategory, Integer> tally = new HashMap<>();

    public void add(IngredientCategory category) {
        tally.merge(category, 1, Integer::sum);
    }

    public int getCount(IngredientCategory category) {
        return tally.getOrDefault(category, 0);
    }

    public boolean hasAtLeast(List<IngredientRequirement> requirements) {
        return canSatisfy(tally, requirements);
    }

    public void consume(List<IngredientRequirement> requirements) {
        if (!hasAtLeast(requirements)) {
            throw new IllegalStateException("Not enough ingredients to consume this recipe.");
        }
        for (IngredientRequirement req : requirements) {
            tally.merge(req.category(), -req.count(), Integer::sum);
        }
    }

    public Map<IngredientCategory, Integer> getSnapshot() {
        return Collections.unmodifiableMap(tally);
    }

    /**
     * Checks whether the given tally has enough of each requirement,
     * aggregating any requirement lines that reference the same category
     * so duplicates don't get double-counted as satisfiable.
     */
    public static boolean canSatisfy(Map<IngredientCategory, Integer> tally, List<IngredientRequirement> requirements) {
        Map<IngredientCategory, Integer> needed = new HashMap<>();
        for (IngredientRequirement req : requirements) {
            needed.merge(req.category(), req.count(), Integer::sum);
        }
        for (Map.Entry<IngredientCategory, Integer> entry : needed.entrySet()) {
            if (tally.getOrDefault(entry.getKey(), 0) < entry.getValue()) {
                return false;
            }
        }
        return true;
    }
}
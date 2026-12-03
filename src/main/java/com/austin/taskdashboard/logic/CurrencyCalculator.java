package com.austin.taskdashboard.logic;

import com.austin.taskdashboard.model.Task;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class CurrencyCalculator {

    private static final int BASE_PAYOUT = 5;
    private static final int PRIORITY_MULTIPLIER = 2;

    private final EarlyBonusCurve earlyBonusCurve;

    public CurrencyCalculator() {
        this.earlyBonusCurve = new EarlyBonusCurve();
    }

    /**
     * Calculates total currency earned for completing a task, based on its
     * difficulty, priority, and how far ahead of its due date it was
     * completed. Assumes task.markComplete() has already been called, so
     * completedDate is populated.
     */
    public int calculate(Task task) {
        int total = BASE_PAYOUT;
        total += task.getDifficulty().getWeight();
        total += task.getPriority().getWeight() * PRIORITY_MULTIPLIER;
        total += calculateEarlyBonus(task);
        return total;
    }

    private int calculateEarlyBonus(Task task) {
        LocalDateTime dueDate = task.getDueDate();
        LocalDateTime completedDate = task.getCompletedDate();

        if (dueDate == null || completedDate == null) {
            return 0;
        }

        long daysEarly = ChronoUnit.DAYS.between(completedDate, dueDate);
        if (daysEarly <= 0) {
            return 0;
        }

        return earlyBonusCurve.calculateBonus(daysEarly);
    }
}
package com.austin.taskdashboard.logic;

public class EarlyBonusCurve {

    private static final int MINIMUM_DAYS_EARLY = 3;
    private static final double SCALE_FACTOR = 15.0;

    /**
     * Computes the early-completion bonus given how many days ahead of the
     * due date a task was completed. Returns 0 if completed fewer than
     * MINIMUM_DAYS_EARLY days early (including exactly on time or late).
     * Beyond that threshold, the bonus grows logarithmically —
     * diminishing returns for finishing extremely far ahead, but never
     * a penalty.
     */
    public int calculateBonus(long daysEarly) {
        if (daysEarly < MINIMUM_DAYS_EARLY) {
            return 0;
        }

        double excessDays = daysEarly - MINIMUM_DAYS_EARLY + 1;
        double bonus = SCALE_FACTOR * Math.log(excessDays + 1);
        return (int) Math.round(bonus);
    }
}
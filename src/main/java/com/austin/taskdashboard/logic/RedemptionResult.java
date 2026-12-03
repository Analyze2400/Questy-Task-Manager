package com.austin.taskdashboard.logic;

public record RedemptionResult(boolean successful, String message) {

    public static RedemptionResult success() {
        return new RedemptionResult(true, null);
    }

    public static RedemptionResult success(String detail) {
        return new RedemptionResult(true, detail);
    }

    public static RedemptionResult failure(String message) {
        return new RedemptionResult(false, message);
    }
}
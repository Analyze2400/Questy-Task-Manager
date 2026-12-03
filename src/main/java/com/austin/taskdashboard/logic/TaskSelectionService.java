package com.austin.taskdashboard.logic;

import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.Task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TaskSelectionService {

    private static final int MAX_TASKS = 10;

    /**
     * Picks up to MAX_TASKS incomplete tasks for a daily summary:
     * fills from HIGH priority first (closest due date first), then
     * MEDIUM if there's room left, then LOW if there's still room.
     */
    public List<Task> selectDailySummaryTasks(List<Task> incompleteTasks) {
        List<Task> result = new ArrayList<>();

        addUpTo(result, filterAndSort(incompleteTasks, Priority.HIGH), MAX_TASKS);
        addUpTo(result, filterAndSort(incompleteTasks, Priority.MEDIUM), MAX_TASKS);
        addUpTo(result, filterAndSort(incompleteTasks, Priority.LOW), MAX_TASKS);

        return result;
    }

    private List<Task> filterAndSort(List<Task> tasks, Priority priority) {
        return tasks.stream()
                .filter(t -> t.getPriority() == priority)
                .sorted(Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    private void addUpTo(List<Task> result, List<Task> candidates, int max) {
        for (Task task : candidates) {
            if (result.size() >= max) {
                return;
            }
            result.add(task);
        }
    }
}
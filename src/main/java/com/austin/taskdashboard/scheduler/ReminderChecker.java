package com.austin.taskdashboard.scheduler;

import com.austin.taskdashboard.data.AppStateRepository;
import com.austin.taskdashboard.data.TaskRepository;
import com.austin.taskdashboard.logic.TaskSelectionService;
import com.austin.taskdashboard.model.Task;
import com.austin.taskdashboard.notify.DiscordNotifier;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReminderChecker {

    private static final String LAST_SENT_KEY = "daily_summary_last_sent";
    private static final LocalTime SUMMARY_TIME = LocalTime.NOON;

    private final TaskRepository taskRepository;
    private final AppStateRepository appStateRepository;
    private final TaskSelectionService taskSelectionService;
    private final DiscordNotifier discordNotifier;
    private final ScheduledExecutorService executor;

    public ReminderChecker(TaskRepository taskRepository, AppStateRepository appStateRepository,
                           TaskSelectionService taskSelectionService, DiscordNotifier discordNotifier) {
        this.taskRepository = taskRepository;
        this.appStateRepository = appStateRepository;
        this.taskSelectionService = taskSelectionService;
        this.discordNotifier = discordNotifier;
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "reminder-checker");
            thread.setDaemon(true);
            return thread;
        });
    }

    /** Checks every 60 seconds whether it's time to send today's summary. */
    public void start() {
        executor.scheduleAtFixedRate(this::checkAndSend, 0, 60, TimeUnit.SECONDS);
    }

    public void stop() {
        executor.shutdownNow();
    }

    private void checkAndSend() {
        try {
            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();

            String lastSent = appStateRepository.get(LAST_SENT_KEY).orElse("");
            boolean alreadySentToday = lastSent.equals(today.toString());

            if (!alreadySentToday && !now.isBefore(SUMMARY_TIME)) {
                List<Task> incomplete = taskRepository.findIncomplete();
                List<Task> selected = taskSelectionService.selectDailySummaryTasks(incomplete);
                discordNotifier.sendDailySummary(selected);
                appStateRepository.set(LAST_SENT_KEY, today.toString());
                System.out.println("Daily Discord summary sent.");
            }
        } catch (Exception e) {
            System.err.println("Reminder check failed:");
            e.printStackTrace();
        }
    }
}
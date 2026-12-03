package com.austin.taskdashboard.notify;

import com.austin.taskdashboard.model.Task;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DiscordNotifier {

    private static final DateTimeFormatter DUE_FORMAT = DateTimeFormatter.ofPattern("MMM d");

    private final String webhookUrl;
    private final HttpClient httpClient;

    public DiscordNotifier(String webhookUrl) {
        this.webhookUrl = webhookUrl;
        this.httpClient = HttpClient.newHttpClient();
    }

    public void sendDailySummary(List<Task> tasks) throws IOException, InterruptedException {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            System.err.println("Discord webhook URL not configured — skipping daily summary.");
            return;
        }

        String content = buildMessage(tasks);
        String json = "{\"content\": \"" + escapeJson(content) + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        httpClient.send(request, HttpResponse.BodyHandlers.discarding());
    }

    private String buildMessage(List<Task> tasks) {
        if (tasks.isEmpty()) {
            return "**Today's quest board is clear.** No pressing tasks — nice work.";
        }

        StringBuilder sb = new StringBuilder("**Today's top tasks:**\n");
        int i = 1;
        for (Task task : tasks) {
            sb.append(i++).append(". **").append(task.getTitle()).append("** — ")
                    .append(task.getPriority()).append(" priority");
            if (task.getDueDate() != null) {
                sb.append(", due ").append(task.getDueDate().format(DUE_FORMAT));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
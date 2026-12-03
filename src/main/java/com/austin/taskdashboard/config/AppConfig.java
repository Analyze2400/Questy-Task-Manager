package com.austin.taskdashboard.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class AppConfig {

    private static final String CONFIG_FILE = "config.properties";
    private final Properties properties = new Properties();

    public AppConfig() {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            properties.load(in);
        } catch (IOException e) {
            System.err.println("No config.properties found — Discord notifications will be disabled until you create one.");
        }
    }

    public String getDiscordWebhookUrl() {
        return properties.getProperty("discord.webhook.url");
    }
}
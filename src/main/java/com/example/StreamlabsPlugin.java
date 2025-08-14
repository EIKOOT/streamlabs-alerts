package com.example;

import com.example.StreamlabsConfig;
import com.example.StreamlabsPanel;
import net.runelite.api.Client;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import com.google.inject.Provides;
import javax.inject.Inject;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import net.runelite.client.config.ConfigManager;

@PluginDescriptor(
        name = "Streamlabs",
        description = "Streamlabs API integration for alerts and events"
)
public class StreamlabsPlugin extends Plugin {

    @Inject
    private Client client;

    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private StreamlabsConfig config;

    @Inject
    private ConfigManager configManager;

    private StreamlabsPanel panel;
    private NavigationButton navButton;

    @Override
    protected void startUp() throws Exception {
        panel = new StreamlabsPanel(this);

        final BufferedImage icon = ImageUtil.getResourceStreamFromClass(getClass(), "/streamlabs_icon.png");
        navButton = NavigationButton.builder()
                                    .tooltip("Streamlabs")
                                    .icon(icon)
                                    .priority(5)
                                    .panel(panel)
                                    .build();

        clientToolbar.addNavigation(navButton);
    }

    @Override
    protected void shutDown() throws Exception {
        clientToolbar.removeNavigation(navButton);
    }

    @Provides
    StreamlabsConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(StreamlabsConfig.class);
    }

    public void saveHostAndPort(String host, int port) {
        configManager.setConfiguration("streamlabs", "streamlabsHost", host);
        configManager.setConfiguration("streamlabs", "streamlabsPort", port);
    }

    public void saveEventSettings(boolean deathEvents, boolean dropEvents, boolean petEvents) {
        configManager.setConfiguration("streamlabs", "enableDeathEvents", deathEvents);
        configManager.setConfiguration("streamlabs", "enableDropEvents", dropEvents);
        configManager.setConfiguration("streamlabs", "enablePetEvents", petEvents);
    }

    public void saveAlertAssignments(String deathAlertId, String dropAlertId, String petAlertId) {
        configManager.setConfiguration("streamlabs", "deathAlertId", deathAlertId);
        configManager.setConfiguration("streamlabs", "dropAlertId", dropAlertId);
        configManager.setConfiguration("streamlabs", "petAlertId", petAlertId);
    }

    private String getApiUrl(String endpoint) {
        return "http://" + config.streamlabsHost() + ":" + config.streamlabsPort() + endpoint;
    }

    @Subscribe
    public void onActorDeath(ActorDeath event) {
        if (config.enableDeathEvents() && event.getActor() == client.getLocalPlayer()) {
            String alertId = config.deathAlertId();
            if (!alertId.isEmpty()) {
                triggerSpecificAlert(alertId, "Player died!");
            } else {
                triggerAlert("death", "Player died!");
            }
        }
    }

    @Subscribe
    public void onChatMessage(ChatMessage event) {
        String message = event.getMessage();

        if (config.enableDropEvents() && message.contains("drop")) {
            String alertId = config.dropAlertId();
            if (!alertId.isEmpty()) {
                triggerSpecificAlert(alertId, "Item dropped: " + message);
            } else {
                triggerAlert("drop", "Item dropped: " + message);
            }
        }

        if (config.enablePetEvents() && message.contains("pet")) {
            String alertId = config.petAlertId();
            if (!alertId.isEmpty()) {
                triggerSpecificAlert(alertId, "Pet obtained: " + message);
            } else {
                triggerAlert("pet", "Pet obtained: " + message);
            }
        }
    }

    public void triggerSpecificAlert(String alertId, String message) {
        CompletableFuture.runAsync(() -> {
            try {
                URL url = new URL(getApiUrl("/api/alerts/" + alertId + "/trigger"));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JsonObject data = new JsonObject();
                data.addProperty("message", message);

                conn.getOutputStream().write(data.toString().getBytes());
                int responseCode = conn.getResponseCode();
                conn.disconnect();

                if (responseCode != 200) {
                    System.out.println("Specific alert failed with code: " + responseCode);
                }
            } catch (IOException e) {
                System.out.println("Failed to trigger specific alert: " + alertId);
            }
        });
    }

    public void triggerAlert(String type, String message) {
        CompletableFuture.runAsync(() -> {
            try {
                URL url = new URL(getApiUrl("/api/notifications"));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JsonObject alert = new JsonObject();
                alert.addProperty("type", type);
                alert.addProperty("message", message);
                alert.addProperty("sound_href", "");
                alert.addProperty("image_href", "");

                conn.getOutputStream().write(alert.toString().getBytes());
                int responseCode = conn.getResponseCode();
                conn.disconnect();

                if (responseCode != 200) {
                    System.out.println("Alert failed with code: " + responseCode);
                }
            } catch (IOException e) {
                System.out.println("Streamlabs Desktop not running or API unavailable");
            }
        });
    }

    public List<Alert> fetchAlerts() {
        List<Alert> alerts = new ArrayList<>();

        try {
            URL url = new URL(getApiUrl("/api/alerts"));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);

            if (conn.getResponseCode() == 200) {
                String response = new String(conn.getInputStream().readAllBytes());
                JsonArray alertsJson = new Gson().fromJson(response, JsonArray.class);

                for (int i = 0; i < alertsJson.size(); i++) {
                    JsonObject alertJson = alertsJson.get(i).getAsJsonObject();
                    alerts.add(new Alert(
                            alertJson.get("id").getAsString(),
                            alertJson.get("name").getAsString(),
                            alertJson.get("type").getAsString()
                    ));
                }
            }
            conn.disconnect();
        } catch (IOException e) {
            return alerts;
        }

        return alerts;
    }

    public StreamlabsConfig getConfig() {
        return config;
    }

    public boolean checkStreamlabsStatus() {
        try {
            URL url = new URL(getApiUrl("/api/status"));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (IOException e) {
            return false;
        }
    }

    public static class Alert {
        private String id;
        private String name;
        private String type;

        public Alert(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getType() { return type; }

        @Override
        public String toString() {
            return name + " (" + type + ")";
        }
    }
}
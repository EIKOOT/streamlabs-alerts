package com.example;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("streamlabs")
public interface StreamlabsConfig extends Config {

    @ConfigItem(
            keyName = "streamlabsHost",
            name = "Streamlabs Host",
            description = "Streamlabs Desktop API host address"
    )
    default String streamlabsHost() {
        return "localhost";
    }

    @ConfigItem(
            keyName = "streamlabsPort",
            name = "Streamlabs Port",
            description = "Local Streamlabs Desktop API port"
    )
    default int streamlabsPort() {
        return 59650;
    }

    @ConfigItem(
            keyName = "enableDeathEvents",
            name = "Death Events",
            description = "Trigger alerts on player death"
    )
    default boolean enableDeathEvents() {
        return false;
    }

    @ConfigItem(
            keyName = "enableDropEvents",
            name = "Drop Events",
            description = "Trigger alerts on item drops"
    )
    default boolean enableDropEvents() {
        return false;
    }

    @ConfigItem(
            keyName = "enablePetEvents",
            name = "Pet Events",
            description = "Trigger alerts on pet drops"
    )
    default boolean enablePetEvents() {
        return false;
    }

    @ConfigItem(
            keyName = "deathAlertId",
            name = "Death Alert",
            description = "Alert ID for death events"
    )
    default String deathAlertId() {
        return "";
    }

    @ConfigItem(
            keyName = "dropAlertId",
            name = "Drop Alert",
            description = "Alert ID for drop events"
    )
    default String dropAlertId() {
        return "";
    }

    @ConfigItem(
            keyName = "petAlertId",
            name = "Pet Alert",
            description = "Alert ID for pet events"
    )
    default String petAlertId() {
        return "";
    }
}
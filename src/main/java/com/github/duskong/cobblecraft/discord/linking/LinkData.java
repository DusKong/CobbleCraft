package com.github.duskong.cobblecraft.discord.linking;

import com.google.gson.JsonObject;

import java.util.UUID;

public class LinkData {

    private UUID uuid;
    private String discordId;

    public LinkData(UUID uuid, String discordId) {
        this.uuid = uuid;
        this.discordId = discordId;
    }

    public UUID getUUID() { return this.uuid; }

    public String getDiscordId() { return this.discordId; }

    public void serialize(JsonObject jsonObject) {
        jsonObject.addProperty("uuid", this.uuid.toString());
        jsonObject.addProperty("discord", this.discordId);
    }
}

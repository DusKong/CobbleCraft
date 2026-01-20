package com.github.duskong.cobblecraft.discord.linking;

import com.github.duskong.cobblecraft.Global;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.Util;
import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.util.GsonHelper;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

public class DataBase {

    public static final File DISCORDLINK_FILE = new File("discord-players.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, LinkData> map = Maps.<String, LinkData>newHashMap();

    public final ArrayList<LinkData> linkDatas = new ArrayList<>();

    public DataBase() {
        try {
            this.load();
            this.save();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void add(LinkData data) {
        this.map.put(data.getUUID().toString(), data);

        try {
            this.save();
        } catch (IOException var3) {
            Global.LOGGER.warning("ユーザーを追加した後、リストを保存できませんでした.");
        }
    }

    public void remove(LinkData data) {
        this.map.remove(data.getUUID().toString());

        try {
            this.save();
        } catch (IOException var3) {
            Global.LOGGER.warning("ユーザーを追加した後、リストを保存できませんでした.");
        }
    }

    public boolean contains(LinkData data) {
        return this.map.containsKey(data.getUUID().toString());
    }

    protected LinkData createLinkData(JsonObject jsonObject) {
        String string = jsonObject.get("uuid").getAsString();
        UUID uUID = UUID.fromString(string);
        return new LinkData(uUID, jsonObject.get("discord").getAsString());
    }

    public void save() throws IOException {
        JsonArray jsonArray = new JsonArray();
        this.map.values().stream()
                .map(linkData -> Util.make(new JsonObject(), linkData::serialize))
                .forEach(jsonArray::add);
        BufferedWriter bufferedWriter = Files.newWriter(DISCORDLINK_FILE, StandardCharsets.UTF_8);

        try {
            GSON.toJson(jsonArray, GSON.newJsonWriter(bufferedWriter));
        } catch (Throwable var6) {
            if (bufferedWriter != null) {
                try {
                    bufferedWriter.close();
                } catch (Throwable var5) {
                    var6.addSuppressed(var5);
                }
            }

            throw var6;
        }

        if (bufferedWriter != null) {
            bufferedWriter.close();
        }
    }

    public void load() throws IOException {
        if (DISCORDLINK_FILE.exists()) {
            BufferedReader bufferedReader = Files.newReader(DISCORDLINK_FILE, StandardCharsets.UTF_8);

            label54: {
                try {
                    this.map.clear();
                    JsonArray jsonArray = GSON.fromJson(bufferedReader, JsonArray.class);
                    if (jsonArray == null) {
                        break label54;
                    }

                    for (JsonElement jsonElement : jsonArray) {
                        JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "entry");
                        LinkData linkData = this.createLinkData(jsonObject);
                        if (linkData.getUUID() != null) {
                            this.map.put(linkData.getUUID().toString(), linkData);
                        }
                    }
                } catch (Throwable var8) {
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable var7) {
                            var8.addSuppressed(var7);
                        }
                    }

                    throw var8;
                }

                if (bufferedReader != null) {
                    bufferedReader.close();
                }

                return;
            }

            if (bufferedReader != null) {
                bufferedReader.close();
            }
        }
    }
}

package com.github.duskong.cobblecraft.utils;

import com.github.duskong.cobblecraft.Global;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.player.Player;
import okhttp3.CacheControl;
import okhttp3.Request;
import okhttp3.Response;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.NoSuchElementException;
import java.util.UUID;

public class Utils {

    public static GameProfile getGameProfile(String player) {
        Request request = new Request.Builder()
                .url("https://api.mojang.com/users/profiles/minecraft/" + player)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .build();

        try (Response response = Global.HTTP_CLIENT.newCall(request).execute()) {
            if (response.body() != null && response.code() == 200) {
                JsonObject json = new Gson().fromJson(response.body().string(), JsonObject.class);
                String id = json.get("id").getAsString();
                UUID uuid = UUID.fromString(String.format("%s-%s-%s-%s-%s", id.substring(0, 8), id.substring(8, 12), id.substring(12, 16), id.substring(16, 20), id.substring(20, 32)));
                String name = json.get("name").getAsString();

                return new GameProfile(uuid, name);
            } else if (response.code() == 404) {
                return null;
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        return null;
    }

    public static String getAvatarUrl(Player player, String avatarApi) {
        String hash = "null";
        try {
            String textures = player.getGameProfile().getProperties().get("textures").iterator().next().value();

            JsonObject json = new Gson().fromJson(new String(Base64.getDecoder().decode(textures), StandardCharsets.UTF_8), JsonObject.class);
            String url = json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();

            hash = url.replace("http://textures.minecraft.net/texture/", "");
        } catch (NoSuchElementException ignored) {
        }
        return avatarApi
                .replace("{player_uuid}", player.getUUID().toString())
                .replace("{player_name}", player.getName().getString())
                .replace("{player_textures}", hash);
    }

    public static String getHeadUrl(UUID uuid) {
        return "https://mc-heads.net/head/" + uuid;
    }
}

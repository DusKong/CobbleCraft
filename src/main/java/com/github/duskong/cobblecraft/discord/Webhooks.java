package com.github.duskong.cobblecraft.discord;

import com.github.duskong.cobblecraft.Global;
import com.google.gson.JsonObject;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Webhook;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Webhooks {

    public static Webhook CONSOLE;

    public static void onInitialize(Guild guild) {
        CONSOLE = getWebhook(guild.getTextChannelById(Global.CONFIG.channels.console), "Chat Console");
    }

    public static Webhook getWebhook(TextChannel channel, String name) {
        List<Webhook> webhooks;
        try {
            webhooks = channel.getGuild().retrieveWebhooks().complete();
        } catch (Exception e) {
            //LOGGER.error("Insufficient guild permission, the full functionality of DMCC Webhook Check is not available!", e);
            webhooks = channel.retrieveWebhooks().complete();
        }

        for (Webhook webhook : webhooks) {
            if(name.equals(webhook.getName())) {
                if(webhook.getChannel().asTextChannel() == channel) {
                    return webhook;
                }
            }
        }

        return channel.createWebhook(name).complete();
    }

    public static void sendDiscordConsoleMessage(String content, String username, String avatar_url) {
        if(CONSOLE != null) {
            JsonObject body = new JsonObject();
            body.addProperty("content", content);
            body.addProperty("username", username);
            body.addProperty("avatar_url", avatar_url);
            sendDiscordConsoleMessage(body);
        }
    }

    public static void sendDiscordConsoleMessage(JsonObject body) {
        sendDiscordConsoleMessage(body.toString());
    }

    public static void sendDiscordConsoleMessage(String bodyString) {
        Request request = new Request.Builder()
                .url(CONSOLE.getUrl())
                .post(RequestBody.create(bodyString, MediaType.get("application/json")))
                .build();

        ExecutorService executor = Executors.newFixedThreadPool(1);
        executor.submit(() -> {
            try (Response response = Global.HTTP_CLIENT.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    if (response.body() != null) {
                        throw new Exception("Unexpected code " + response.code() + ": " + response.body().string());
                    } else {
                        throw new Exception("Unexpected code " + response.code());
                    }
                }
            } catch (Exception e) {
                Global.LOGGER.warning(ExceptionUtils.getStackTrace(e));
            }
        });
        executor.shutdown();
    }
}

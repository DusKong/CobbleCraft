package com.github.duskong.cobblecraft.mixin;

import com.github.duskong.cobblecraft.Global;
import com.github.duskong.cobblecraft.discord.Discord;
import com.github.duskong.cobblecraft.discord.Webhooks;
import com.github.duskong.cobblecraft.utils.Utils;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Webhook;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

@Mixin(PlayerList.class)
public class PlayerManagerMixin {

    @Shadow @Final private MinecraftServer server;

    @Inject(at = @At(value = "TAIL"), method = "placeNewPlayer")
    private void onPlayerJoin(Connection connection, ServerPlayer serverPlayer, CommonListenerCookie commonListenerCookie, CallbackInfo ci) {

        Vec3 vec = serverPlayer.getPosition(0.0f);

        JsonObject body = new JsonObject();
        body.addProperty("username", serverPlayer.getDisplayName().getString());
        body.addProperty("avatar_url", Utils.getHeadUrl(serverPlayer.getUUID()));
        body.addProperty(
                "content",
                "サーバー参加: ("
                        + Math.round(serverPlayer.getX()) + ", "
                        + serverPlayer.getY() + ", "
                        + Math.round(serverPlayer.getZ()) + ")"
        );

        //EmbedBuilder builder = new EmbedBuilder();
        //builder.setTitle("サーバーに参加");

        //body.addProperty("embeds", builder.build().toData().toString());

        //Global.LOGGER.info(body.toString());
        Webhooks.sendDiscordConsoleMessage(body);

        Discord.getInstance().updatePresence();
    }

    @Inject(at = @At("RETURN"), method = "remove")
    private void onPlayerQuit(ServerPlayer serverPlayer, CallbackInfo ci) {
        Discord.getInstance().updatePresence();
    }
}

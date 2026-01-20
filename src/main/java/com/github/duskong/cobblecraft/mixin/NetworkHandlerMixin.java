package com.github.duskong.cobblecraft.mixin;

import com.github.duskong.cobblecraft.discord.Discord;
import com.github.duskong.cobblecraft.discord.Webhooks;
import com.github.duskong.cobblecraft.utils.Utils;
import com.google.gson.JsonObject;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerGamePacketListenerImpl.class)
public class NetworkHandlerMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "onDisconnect", at = @At("HEAD"))
    private void onDisconnect(DisconnectionDetails disconnectionDetails, CallbackInfo ci) {
        final Component reason = disconnectionDetails.reason();

        Vec3 vec = player.getPosition(0.0f);

        JsonObject body = new JsonObject();
        body.addProperty("username", player.getDisplayName().getString());
        body.addProperty("avatar_url", Utils.getHeadUrl(player.getUUID()));
        body.addProperty(
                "content",
                "サーバー退出: ("
                        + Math.round(player.getX()) + ", "
                        + player.getY() + ", "
                        + Math.round(player.getZ()) + ")"
        );

        Webhooks.sendDiscordConsoleMessage(body);
    }
}

package com.github.duskong.cobblecraft.mixin;

import com.github.duskong.cobblecraft.discord.Webhooks;
import com.github.duskong.cobblecraft.utils.Utils;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Pattern;

@Mixin(Commands.class)
public class CommandMixin {

    @Inject(method = "performCommand", cancellable = true, at = @At("HEAD"))
    public void execute(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
        final CommandSourceStack source = parseResults.getContext().getSource();
        command = command.replaceFirst(Pattern.quote("/"), "");

        if(source.getEntity() instanceof Player player) {
            Webhooks.sendDiscordConsoleMessage(
                    "**コマンドを使用** : /" + command,
                    player.getDisplayName().getString(),
                    Utils.getHeadUrl(player.getUUID())
            );
        }
    }
}

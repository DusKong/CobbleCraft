package com.github.duskong.cobblecraft.discord;

import com.github.duskong.cobblecraft.Global;
import com.google.gson.JsonObject;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class Discord {

    public static Discord instance;

    public static JDA JDA = null;

    public Guild guild;

    public Discord() {
        instance = this;
        try {
            JDA = JDABuilder.createDefault(Global.CONFIG.botToken)
                    .setChunkingFilter(ChunkingFilter.ALL)
                    .setMemberCachePolicy(MemberCachePolicy.ALL)
                    .enableIntents(GatewayIntent.GUILD_MEMBERS, GatewayIntent.MESSAGE_CONTENT)
                    .addEventListeners(new DiscordEventListener(this))
                    .setStatus(OnlineStatus.ONLINE)
                    .build();

            JDA.awaitReady();

            guild = JDA.getGuildById(Global.CONFIG.guildId);

            guild.updateCommands()
                    .addCommands(
                            Commands.slash("embed", "Create Embeed")
                    )
                    .queue();

            Webhooks.onInitialize(guild);

        } catch (Exception e) {
            Global.LOGGER.warning(ExceptionUtils.getStackTrace(e));
            System.exit(1);
        }
    }

    public void ready() {

        JsonObject body = new JsonObject();
        body.addProperty("content", "Bot is Ready!!");
        Webhooks.sendDiscordConsoleMessage(body);
    }

    public void shutdown() {
        JsonObject body = new JsonObject();
        body.addProperty("content", "Bot is Shutdown");
        Webhooks.sendDiscordConsoleMessage(body);

        try{
            JDA.shutdown();
        } catch(Exception e) {
            Global.LOGGER.warning(ExceptionUtils.getStackTrace(e));
        }
    }

    public static Discord getInstance() { return instance; }

    public Guild getGuild() { return this.guild; }

    public void updatePresence() {
        if(Global.SERVER == null)
            return;

        int playerCount = Global.SERVER.getPlayerCount();
        if(playerCount == 0) {
            JDA.getPresence().setStatus(OnlineStatus.IDLE);
        }else{
            JDA.getPresence().setStatus(OnlineStatus.ONLINE);
        }

        JDA.getPresence().setActivity(
                Activity.of(
                        Activity.ActivityType.PLAYING,
                        "Players (" + playerCount + "/" + Global.SERVER.getMaxPlayers() + ")"
                )
        );
    }
}

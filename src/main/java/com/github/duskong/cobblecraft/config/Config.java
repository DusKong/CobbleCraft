package com.github.duskong.cobblecraft.config;

import com.github.duskong.cobblecraft.discord.Discord;
import net.dv8tion.jda.api.entities.channel.Channel;

import java.util.ArrayList;
import java.util.List;

public class Config {

    public String botToken = "";

    public String guildId = "";

    public Roles roles = new Roles();

    public Channels channels = new Channels();

    public List<String> disableAdvancement = new ArrayList<>();

    public static class Roles {
        public String admin = "";
        public String moderator = "";
        public String whitelist = "";
        public String block = "";
    }

    public static class Channels {
        public String playerlist = "";
        public String console = "";
    }
}

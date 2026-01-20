package com.github.duskong.cobblecraft;

import com.github.duskong.cobblecraft.config.Config;
import net.dv8tion.jda.api.JDA;
import net.minecraft.server.MinecraftServer;
import okhttp3.OkHttpClient;

import java.util.logging.Logger;

public class Global {

    public static final Logger LOGGER = Logger.getLogger("CobbleCraft");

    public static JDA JDA;
    public static Config CONFIG;

    public static MinecraftServer SERVER;
    public static final OkHttpClient HTTP_CLIENT = new OkHttpClient();
}

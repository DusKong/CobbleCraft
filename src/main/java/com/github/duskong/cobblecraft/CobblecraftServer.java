package com.github.duskong.cobblecraft;

import com.github.duskong.cobblecraft.config.ConfigManager;
import com.github.duskong.cobblecraft.discord.Discord;
import com.github.duskong.cobblecraft.discord.linking.DataBase;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class CobblecraftServer implements DedicatedServerModInitializer {

    public static CobblecraftServer INSTANCE;

    public Discord discord;

    public DataBase database;

    @Override
    public void onInitializeServer() {
        INSTANCE = this;
        try {

            ConfigManager.init(false);
            this.discord = new Discord();

        } catch (Exception e) {
            Global.LOGGER.info(ExceptionUtils.getStackTrace(e));
            System.exit(1);
        }

        this.discord.ready();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            Global.SERVER = server;
            discord.updatePresence();
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            onDisable();
        });

        //this.database = new DataBase();
    }

    public void onDisable() {
        discord.shutdown();
        Global.HTTP_CLIENT.connectionPool().evictAll();
        Global.HTTP_CLIENT.dispatcher().executorService().shutdown();
    }

    public DataBase getDataBase() {
        return this.database;
    }
}

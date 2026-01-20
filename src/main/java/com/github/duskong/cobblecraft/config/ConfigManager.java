package com.github.duskong.cobblecraft.config;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

import com.github.duskong.cobblecraft.Global;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import static java.lang.System.Logger.Level.*;
import static org.apache.commons.lang3.exception.ExceptionUtils.*;

public class ConfigManager {

    public static final File file = new File(FabricLoader.getInstance().getConfigDir().toFile(), "cobblecraft.json");

    public static void init(boolean throwException) throws Exception {
        if (file.length() != 0) {
            load();
            update();
        } else {
            create();
            System.exit(0);
        }
    }

    private static void create() {
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            String jsonString = new GsonBuilder()
                    .setPrettyPrinting()
                    .disableHtmlEscaping()
                    .create()
                    .toJson(new Config());

            IOUtils.write(jsonString, outputStream, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Global.LOGGER.warning(ExceptionUtils.getStackTrace(e));
        }
    }

    private static void load() {
        try {
            Global.CONFIG = new GsonBuilder()
                    .setPrettyPrinting()
                    .disableHtmlEscaping()
                    .create()
                    .fromJson(IOUtils.toString(file.toURI(), StandardCharsets.UTF_8), Config.class);
        } catch (Exception e) {
            Global.LOGGER.warning(ExceptionUtils.getStackTrace(e));
        }
    }

    public static void update() {
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            String jsonString = new GsonBuilder()
                    .setPrettyPrinting()
                    .disableHtmlEscaping()
                    .create()
                    .toJson(Global.CONFIG);

            IOUtils.write(jsonString, outputStream, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Global.LOGGER.warning(ExceptionUtils.getStackTrace(e));
        }
    }
}

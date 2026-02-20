package com.fomdev.sconf.init;

import com.fomdev.sconf.api.ConfigAPI;
import com.fomdev.sconf.command.CommandConfig;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class SpigotConfig extends JavaPlugin {
    public static Logger logger;

    @Override
    public void onEnable() {
        logger = getLogger();
        ConfigAPI.initConfig();

        assert getCommand("sconf") != null;
        getCommand("sconf").setExecutor(new CommandConfig.ConfigCommand());
        getCommand("sconf").setTabCompleter(new CommandConfig.ConfigCompletion());
    }

    @Override
    public void onDisable() {
        ConfigAPI.saveAllConfig();
    }
}
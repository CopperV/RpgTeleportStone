package me.vark123.dsrpg.rpgTeleportStone;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public final class RpgTeleportStone extends JavaPlugin {

    @Getter
    private static RpgTeleportStone instance;

    @Override
    public void onEnable() {
        init();
        registerListeners();
        registerCommands();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private void init() {
        instance = this;
    }

    private void registerListeners() {
    }

    private void registerCommands() {
    }
}

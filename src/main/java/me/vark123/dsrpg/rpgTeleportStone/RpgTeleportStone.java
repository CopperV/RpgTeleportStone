package me.vark123.dsrpg.rpgTeleportStone;

import lombok.Getter;
import me.vark123.dsrpg.rpgTeleportStone.command.TeleportStoneCommand;
import me.vark123.dsrpg.rpgTeleportStone.registry.TeleportPointRegistry;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

public final class RpgTeleportStone extends JavaPlugin {

    @Getter
    private static RpgTeleportStone instance;

    private TeleportPointRegistry teleportPointRegistry;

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
        teleportPointRegistry = new TeleportPointRegistry(this);
        teleportPointRegistry.load();
    }

    private void registerListeners() {
    }

    private void registerCommands() {
        registerCommand("teleportstone", new TeleportStoneCommand(this, teleportPointRegistry));
    }

    private void registerCommand(String cmd, CommandExecutor executor) {
        var pluginCmd = getCommand(cmd);
        if(pluginCmd != null) {
            pluginCmd.setExecutor(executor);

            if(executor instanceof TabCompleter completer)
                pluginCmd.setTabCompleter(completer);
        }
    }
}

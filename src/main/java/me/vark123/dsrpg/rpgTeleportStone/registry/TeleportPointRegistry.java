package me.vark123.dsrpg.rpgTeleportStone.registry;

import me.vark123.dsrpg.rpgTeleportStone.model.TeleportPoint;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;

public final class TeleportPointRegistry {
    private static final String SPAWN_POINTS_FILE = "spawn-points.yml";

    private final JavaPlugin plugin;
    private final File file;
    private final Map<String, TeleportPoint> points = new HashMap<>();

    public TeleportPointRegistry(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), SPAWN_POINTS_FILE);
    }

    public void load() {
        points.clear();

        if(!file.exists())
            plugin.saveResource(SPAWN_POINTS_FILE, false);

        var config = YamlConfiguration.loadConfiguration(file);
        config.getKeys(false).stream()
                .filter(config::isConfigurationSection)
                .map(config::getConfigurationSection)
                .filter(Objects::nonNull)
                .forEach(section -> {
                    var id = section.getName().toLowerCase();
                    try {
                        var point = TeleportPoint.fromConfig(id, section);
                        points.put(id, point);
                    } catch (Exception e) {
                        plugin.getLogger().log(Level.WARNING, "Failed to load TeleportPoint from config: " + id, e);
                    }
                });

        plugin.getLogger().log(Level.INFO, "Loaded " + points.size() + " TeleportPoints from config.");
    }

    public void save() {
        var config = new YamlConfiguration();
        for(var point : points.values()) {
            var section = config.createSection(point.getId());
            point.saveTo(section);
        }

        try {
            if(!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                plugin.getLogger().severe("Failed to create data folder.");
                return;
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Failed to save TeleportPoints to config", e);
        }
    }

    public Optional<TeleportPoint> get(String id) {
        return Optional.ofNullable(points.get(id.toLowerCase()));
    }

    public boolean exists(String id) {
        return points.containsKey(id.toLowerCase());
    }

    public Collection<TeleportPoint> getAll() {
        return points.values();
    }

    public boolean create(String id, String displayName, Location location) {
        var key = id.toLowerCase();
        if(points.containsKey(key))
            return false;

        if(location.getWorld() == null)
            return false;

        var point = new TeleportPoint(
                id.toLowerCase(),
                displayName,
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
        points.put(key, point);
        save();
        return true;
    }

    public boolean setLocation(String id, Location location) {
        var point = points.get(id.toLowerCase());
        if(point == null)
            return false;

        point.updateLocation(location);
        save();
        return true;
    }

    public boolean setDisplayName(String id, String displayName) {
        var point = points.get(id.toLowerCase());
        if(point == null)
            return false;

        point.setDisplayName(displayName);
        save();
        return true;
    }

    public boolean delete(String id) {
        var removed =  points.remove(id.toLowerCase());
        if(removed == null)
            return false;

        save();
        return true;
    }

    public int size() {
        return points.size();
    }
}

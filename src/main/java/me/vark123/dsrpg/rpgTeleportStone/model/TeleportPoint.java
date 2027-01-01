package me.vark123.dsrpg.rpgTeleportStone.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Objects;

@AllArgsConstructor
@Getter
public final class TeleportPoint {

    private String id;
    @Setter
    private String displayName;
    private String worldName;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;

    public static TeleportPoint fromConfig(String id, ConfigurationSection section) {
        var displayName = section.getString("name", "<green>"+id+"</green>");
        var world = section.getString("world", "world");
        var x = section.getDouble("x", 0);
        var y = section.getDouble("y", 0);
        var z = section.getDouble("z", 0);
        var yaw = (float) section.getDouble("yaw", 0);
        var pitch = (float) section.getDouble("pitch", 0);

        return new TeleportPoint(id, displayName, world, x, y, z, yaw, pitch);
    }

    public void saveTo(ConfigurationSection section) {
        section.set("name", displayName);
        section.set("world", worldName);
        section.set("x", x);
        section.set("y", y);
        section.set("z", z);
        section.set("yaw", yaw);
        section.set("pitch", pitch);
    }

    public Location toBukkitLocation() {
        var world = Bukkit.getWorld(worldName);
        if (world == null)
            return null;
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void updateLocation(Location newLocation) {
        var world = newLocation.getWorld();
        if(world == null)
            throw new IllegalArgumentException("Location world cannot be null");

        this.worldName = world.getName();
        this.x = newLocation.getX();
        this.y = newLocation.getY();
        this.z = newLocation.getZ();
        this.yaw = newLocation.getYaw();
        this.pitch = newLocation.getPitch();
    }

    @Override
    public boolean equals(Object o) {
        if(this == o)
            return true;
        if(!(o instanceof TeleportPoint that))
            return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

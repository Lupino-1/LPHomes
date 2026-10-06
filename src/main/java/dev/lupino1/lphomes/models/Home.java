package dev.lupino1.lphomes.models;

import lombok.Getter;
import lombok.AllArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

@Getter
@AllArgsConstructor
public class Home {
    private final String name;
    private final String worldName;
    private final double x, y, z;
    private final float yaw, pitch;

    public Location getLocation() {
        World world = Bukkit.getWorld(worldName);
        return (world != null) ? new Location(world, x, y, z, yaw, pitch) : null;
    }




}
package dev.rajce.ketchupHomes.managers;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.models.Home;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class HomesManager {

    private final KetchupHomes plugin;
    private final DatabaseManager databaseManager;

    private final Map<UUID, Map<String, Home>> homeCache = new ConcurrentHashMap<>();


    public void loadPlayer(UUID uuid) {
        databaseManager.loadHomesAsync(uuid).thenAccept(loadedHomes -> {
            homeCache.put(uuid, new ConcurrentHashMap<>(loadedHomes));

        });
    }

    public void reload(){
        databaseManager.close();
        plugin.reloadConfig();
        homeCache.clear();
        databaseManager.initialize();
        Bukkit.getOnlinePlayers().forEach(player -> loadPlayer(player.getUniqueId()));

    }
    public void unloadPlayer(UUID uuid) {
        homeCache.remove(uuid);
    }
    public boolean exists(UUID uuid, String name) {
        return getHome(uuid, name) != null;
    }

    public CompletableFuture<Boolean> createHome(UUID uuid, String name, Location loc, int limit) {
        String lowerName = name.toLowerCase();

        if (getHome(uuid, lowerName) != null) {
            return CompletableFuture.completedFuture(false);
        }


        if (getHomeCount(uuid) >= limit) {

            return CompletableFuture.completedFuture(false);
        }

        Home newHome = new Home(name, loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());

        return databaseManager.saveHomeAsync(uuid, newHome).thenApply(success -> {
            if (success) {
                homeCache.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>()).put(lowerName, newHome);

            }
            return success;
        });
    }

    public CompletableFuture<Boolean> deleteHome(UUID uuid, String name) {
        String lowerName = name.toLowerCase();

        if (!exists(uuid, lowerName)) {
            return CompletableFuture.completedFuture(false);
        }

        return databaseManager.deleteHomeAsync(uuid, lowerName).thenApply(success -> {
            if (success) {
                Map<String, Home> playerHomes = homeCache.get(uuid);
                if (playerHomes != null) playerHomes.remove(lowerName);
            }
            return success;
        });
    }

    public Home getHome(UUID uuid, String name) {
        Map<String, Home> playerHomes = homeCache.get(uuid);
        return (playerHomes != null) ? playerHomes.get(name.toLowerCase()) : null;
    }

    public Collection<Home> getHomes(UUID uuid) {
        Map<String, Home> playerHomes = homeCache.get(uuid);
        return (playerHomes != null) ? playerHomes.values() : Collections.emptyList();
    }
    public long getHomeCount(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if( player ==null) return plugin.getConfig().getLong("default-limit");

        String prefix = "ketchuphomes.limit.";

        return player.getEffectivePermissions().stream()
                .map(perm -> perm.getPermission().toLowerCase())
                .filter(perm -> perm.startsWith(prefix))
                .map(perm -> {
                    try {

                        return Long.parseLong(perm.substring(prefix.length()));
                    } catch (NumberFormatException e) {

                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .max(Long::compare)
                .orElse(plugin.getConfig().getLong("default-limit"));
    }
}
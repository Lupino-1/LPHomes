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

    // Hlavní cache: UUID -> (Název homu -> Objekt Home)
    private final Map<UUID, Map<String, Home>> homeCache = new ConcurrentHashMap<>();

    /**
     * Asynchronně načte domovy z DB a uloží je do cache.
     * Volá se v PlayerJoinEvent.
     */
    public void loadPlayer(UUID uuid) {
        databaseManager.loadHomesAsync(uuid).thenAccept(loadedHomes -> {
            homeCache.put(uuid, new ConcurrentHashMap<>(loadedHomes));
            plugin.getLogger().info("Načteno " + loadedHomes.size() + " domovů pro " + uuid);
        });
    }

    /**
     * Okamžitě vymaže cache při odpojení hráče (Wipe).
     */
    public void unloadPlayer(UUID uuid) {
        homeCache.remove(uuid);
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

    /**
     * Smaže domov z cache i z databáze.
     */
    public void deleteHome(UUID uuid, String name) {
        Map<String, Home> playerHomes = homeCache.get(uuid);
        if (playerHomes != null) {
            playerHomes.remove(name.toLowerCase());
        }

        databaseManager.deleteHomeAsync(uuid, name.toLowerCase());
    }

    /**
     * Vrátí domov z cache (O(1) rychlost).
     */
    public Home getHome(UUID uuid, String name) {
        Map<String, Home> playerHomes = homeCache.get(uuid);
        return (playerHomes != null) ? playerHomes.get(name.toLowerCase()) : null;
    }

    /**
     * Vrátí všechny domovy pro potřeby GUI.
     */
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
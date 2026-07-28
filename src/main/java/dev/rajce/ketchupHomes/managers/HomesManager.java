package dev.rajce.ketchupHomes.managers;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.folia.FoliaRunnable;
import dev.rajce.ketchupHomes.folia.TaskWrapper;
import dev.rajce.ketchupHomes.models.Home;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;


public class HomesManager {

    private final KetchupHomes plugin;
    @Getter
    private final DatabaseManager databaseManager;

    private final MessageManager messageManager;

    private final Map<UUID, Map<String, Home>> homeCache = new ConcurrentHashMap<>();
    @Getter
    private final Map<UUID,Location> homeConfirm = new ConcurrentHashMap<>();

    private final Gson gson = new Gson();

    public HomesManager(KetchupHomes plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.messageManager = plugin.getMessageManager();
    }

    public void loadPlayer(UUID uuid) {
        databaseManager.loadHomesAsync(uuid).thenAccept(loadedHomes -> {
            homeCache.put(uuid, Collections.synchronizedMap(new LinkedHashMap<>(loadedHomes)));
        });
    }

    public void reload(){
        if (databaseManager != null) {
            databaseManager.close();
        }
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

    public CompletableFuture<Boolean> createHome(UUID uuid, String name, Location loc) {
        String lowerName = name.toLowerCase();

        if (getHome(uuid, lowerName) != null) {
            return CompletableFuture.completedFuture(false);
        }

        Home newHome = new Home(name, loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());

        return databaseManager.saveHomeAsync(uuid, newHome).thenApply(success -> {
            if (success) {
                homeCache.computeIfAbsent(uuid, k -> Collections.synchronizedMap(new LinkedHashMap<>())).put(lowerName, newHome);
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
        if (playerHomes == null) return Collections.emptyList();

        synchronized (playerHomes) {
            return new ArrayList<>(playerHomes.values());
        }
    }

    public long getHomeCount(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if( player ==null) return plugin.getConfig().getLong("default-limit");

        String prefix = "ketchuphomes.limit.";

        if(player.hasPermission("*")||player.hasPermission("ketchuphomes.admin"))return Integer.MAX_VALUE;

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


    public List<String> getHomesNames(UUID uuid){
        Map<String, Home> playerHomes = homeCache.get(uuid);
        if (playerHomes == null) return Collections.emptyList();

        synchronized (playerHomes) {
            return new ArrayList<>(playerHomes.keySet());
        }
    }

    public CompletableFuture<List<String>> getHomesNamesAsync(UUID uuid) {
        Map<String, Home> playerHomes = homeCache.get(uuid);
        if (playerHomes != null) {
            synchronized (playerHomes) {
                return CompletableFuture.completedFuture(new ArrayList<>(playerHomes.keySet()));
            }
        }
        return databaseManager.fetchHomesNamesAsync(uuid);
    }

    public CompletableFuture<Home> getHomeAsync(UUID uuid, String homeName) {
        Map<String, Home> playerHomes = homeCache.get(uuid);
        if (playerHomes != null && playerHomes.containsKey(homeName)) {
            return CompletableFuture.completedFuture(playerHomes.get(homeName));
        }
        return databaseManager.fetchHomeAsync(uuid,homeName);
    }

    public CompletableFuture<Boolean> teleportPlayer(Player player, Location destination, int cooldown,boolean safeCheck) {
        CompletableFuture<Boolean> result = new CompletableFuture<>();
        Location startLoc = player.getLocation().clone();
        UUID uuid = player.getUniqueId();

        new FoliaRunnable() {
            int timeLeft = cooldown;
            @Override
            public void run(TaskWrapper task) {

                Player p = Bukkit.getPlayer(uuid);
                if (p == null || !p.isOnline()) {
                    task.cancel();
                    result.complete(false);
                    return;
                }

                FoliaManager.runAtEntity(p,()->{
                    Location currentLoc = p.getLocation();
                    if (startLoc.getBlockX() != currentLoc.getBlockX() ||
                            startLoc.getBlockY() != currentLoc.getBlockY() ||
                            startLoc.getBlockZ() != currentLoc.getBlockZ() ||
                            !startLoc.getWorld().equals(currentLoc.getWorld())) {
                        messageManager.sendMessageFromConfig(p, "cancelled-movement");
                        task.cancel();
                        result.complete(false);
                    }
                });

                if (timeLeft <= 0) {
                    FoliaManager.runAtLocation(destination,()->{
                        Bukkit.getLogger().info("safe check: "+safeCheck+" destinace: "+destination);
                        if(!isLocationSafe(destination)&&safeCheck){
                            FoliaManager.runAtEntity(p,()->{messageManager.sendMessageFromConfig(p, "un-safe-location");});
                            homeConfirm.put(uuid,destination);
                            task.cancel();
                            result.complete(false);
                            return;
                        }
                        FoliaManager.runAtEntity(p,()->{
                            p.teleportAsync(destination).thenAccept(success ->{
                                        if(success)messageManager.sendMessageFromConfig(player,"successful-teleport");
                                        result.complete(success);
                                    }
                            );
                            task.cancel();
                        });
                    });


                }
                messageManager.sendMessageFromConfig(player,"time-left",Map.of("time",String.valueOf(timeLeft)));
                timeLeft--;
            }
        }.runTaskTimerGlobal(1,20);

        return result;
    }



    private boolean isLocationSafe(Location loc) {

        Block feet = loc.getBlock();
        Block head = loc.getBlock().getRelative(org.bukkit.block.BlockFace.UP);
        Block ground = loc.getBlock().getRelative(org.bukkit.block.BlockFace.DOWN);
        Bukkit.getLogger().info("feet: " + feet.getType() +" head: "+ head.getType()+" ground: "+ground.getType());
        if (!feet.isPassable() || !head.isPassable()) {
            return false;
        }
        if (ground.getType() == org.bukkit.Material.LAVA || ground.getType() == org.bukkit.Material.FIRE || ground.getType().isAir()) {
            return false;
        }
        return true;
    }


    public boolean isValidName(String name) {
        if(name.length()>64) return false;
        if(name.equalsIgnoreCase("reload")) return false;
        return name.matches("^[a-zA-Z0-9_]{1,16}$");
    }


    public void importFromJSON(CommandSender sender, String fileName) {
        File importFile = new File(plugin.getDataFolder(), fileName);

        if (!importFile.exists()) {
            messageManager.sendMessage(sender, "&cFile " + fileName + " not found.");
            return;
        }

        sender.sendMessage("§eStarting asynchronous import from " + fileName + "...");

        FoliaManager.runAsync(() -> {
            long startTime = System.currentTimeMillis();
            try (FileReader reader = new FileReader(importFile)) {
                Type listType = new TypeToken<List<Map<String, Object>>>() {}.getType();
                List<Map<String, Object>> rows = gson.fromJson(reader, listType);

                if (rows == null || rows.isEmpty()) {
                    plugin.getLogger().warning("File " + fileName + " is empty!");
                    return;
                }

                rows.sort((o1, o2) -> {
                    Number id1 = (Number) o1.get("id");
                    Number id2 = (Number) o2.get("id");
                    if (id1 == null && id2 == null) return 0;
                    if (id1 == null) return -1;
                    if (id2 == null) return 1;
                    return Long.compare(id1.longValue(), id2.longValue());
                });

                Map<UUID, Map<String, Home>> sanitizedData = new LinkedHashMap<>();

                for (Map<String, Object> row : rows) {
                    try {
                        String rawUuid = (String) row.get("uuid");
                        String homeName = (String) row.get("name");
                        String worldName = (String) row.get("world");

                        if (rawUuid == null || homeName == null || worldName == null) continue;

                        double x = ((Number) row.get("x")).doubleValue();
                        double y = ((Number) row.get("y")).doubleValue();
                        double z = ((Number) row.get("z")).doubleValue();
                        float yaw = ((Number) row.get("yaw")).floatValue();
                        float pitch = ((Number) row.get("pitch")).floatValue();

                        if (homeName.length() > 64) {
                            homeName = homeName.substring(0, 64);
                        }

                        UUID uuid = UUID.fromString(rawUuid);

                        if (Bukkit.getWorld(worldName) == null) continue;

                        Home home = new Home(homeName, worldName, x, y, z, yaw, pitch);

                        sanitizedData.computeIfAbsent(uuid, k -> new LinkedHashMap<>());
                        sanitizedData.get(uuid).put(homeName.toLowerCase(), home);

                    } catch (Exception ignored) {
                    }
                }

                int migratedCount = 0;
                List<Home> batchList = new ArrayList<>();
                List<UUID> uuidList = new ArrayList<>();
                
                for (Map.Entry<UUID, Map<String, Home>> playerEntry : sanitizedData.entrySet()) {
                    UUID playerUuid = playerEntry.getKey();
                    Map<String, Home> playerHomes = playerEntry.getValue();

                    boolean isPlayerOnline = Bukkit.getPlayer(playerUuid) != null;

                    for (Home home : playerHomes.values()) {
                        Location loc = home.getLocation();
                        if (loc == null) continue;

                        batchList.add(home);
                        uuidList.add(playerUuid);

                        if (isPlayerOnline) {
                            this.homeCache.computeIfAbsent(playerUuid, k -> Collections.synchronizedMap(new LinkedHashMap<>())).put(home.getName().toLowerCase(), home);
                        }

                        migratedCount++;
                    }
                }

                boolean dbSuccess = false;
                if (!batchList.isEmpty()) {
                    dbSuccess = databaseManager.executeBatchInsert(uuidList, batchList);
                }

                long duration = System.currentTimeMillis() - startTime;

                if (dbSuccess) {
                    plugin.getLogger().info("=== IMPORT Finished ===");
                    plugin.getLogger().info("Imported: " + migratedCount + " homes.");
                    plugin.getLogger().info("Time: " + duration + "ms");

                    final int finalCount = migratedCount;
                    FoliaManager.runGlobal(() -> {
                        messageManager.sendMessage(sender, "&aImport was successful. " + finalCount + " homes imported.");
                    });
                } else {
                    plugin.getLogger().severe("=== IMPORT FAILED DUE TO DATABASE ERROR ===");
                    FoliaManager.runGlobal(() -> {
                        messageManager.sendMessage(sender, "&cImport failed due to a database error. Check console.");
                    });
                }

            } catch (IOException e) {
                plugin.getLogger().severe("Error while reading file " + fileName + ": " + e.getMessage());
                FoliaManager.runGlobal(() -> messageManager.sendMessage(sender, "&cImport was unsuccessful."));
            }
        });
    }

}
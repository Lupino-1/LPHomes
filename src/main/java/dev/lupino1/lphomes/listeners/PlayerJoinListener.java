package dev.lupino1.lphomes.listeners;

import dev.lupino1.lphomes.managers.HomesManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final HomesManager homesManager;

    public PlayerJoinListener(HomesManager homesManager) {
        this.homesManager = homesManager;
    }
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();

        homesManager.loadPlayer(player.getUniqueId());
    }




}

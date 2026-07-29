package dev.lupino1.lphomes.listeners;

import dev.lupino1.lphomes.managers.HomesManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerLeaveListener implements Listener {
    private final HomesManager homesManager;

    public PlayerLeaveListener(HomesManager homesManager) {
        this.homesManager = homesManager;
    }
    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event){
        Player player = event.getPlayer();
        homesManager.unloadPlayer(player.getUniqueId());
    }

}

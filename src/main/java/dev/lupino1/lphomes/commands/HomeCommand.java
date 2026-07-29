package dev.lupino1.lphomes.commands;

import dev.lupino1.lphomes.LPHomes;
import dev.lupino1.lphomes.managers.HomesManager;
import dev.lupino1.lphomes.managers.MessageManager;
import dev.lupino1.lphomes.models.Home;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class HomeCommand implements CommandExecutor {

    private final LPHomes plugin;

    private final MessageManager messageManager;

    private final HomesManager homesManager;

    public HomeCommand(LPHomes plugin, HomesManager homesManager) {
        this.plugin = plugin;
        this.messageManager = plugin.getMessageManager();
        this.homesManager = homesManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {

        if(!(commandSender instanceof Player player)) return true;

        if (args.length < 1) {
            messageManager.sendMessageFromConfig(player,"usage.home");
            return true;
        }
        String homeName = args[0];
        Home home = homesManager.getHome(player.getUniqueId(),homeName);
        if(home==null){
            messageManager.sendMessageFromConfig(player,"usage.dont-exist", Map.of("name",homeName));
            return true;
        }
        int cooldown = plugin.getConfig().getInt("teleport-time");
        boolean safeCheck = plugin.getConfig().getBoolean("check-for-safe-location",true);
        if (player.hasPermission("lphomes.admin")||player.hasPermission("lphomes.cooldown.bypass")){
            cooldown = 0;
        }
        homesManager.teleportPlayer(player,home.getLocation(),cooldown,safeCheck);
        return true;
    }
}

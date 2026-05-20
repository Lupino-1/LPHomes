package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import dev.rajce.ketchupHomes.models.Home;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class HomeCommand implements CommandExecutor {

    private final KetchupHomes plugin;

    private final MessageManager messageManager;

    private final HomesManager homesManager;

    public HomeCommand(KetchupHomes plugin, HomesManager homesManager) {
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
        homesManager.teleportPlayer(player,home.getLocation(),plugin.getConfig().getInt("teleport-time")).thenAccept(success -> {
            if (success) {
                messageManager.sendMessageFromConfig(player,"successful-teleport");
            } else {
                // Zde logiku pro neúspěch (pohyb/odpojení)
            }
        });






        return true;
    }
}

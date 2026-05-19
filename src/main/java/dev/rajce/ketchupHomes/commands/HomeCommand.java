package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class HomeCommand implements CommandExecutor {

    private final MessageManager messageManager;

    private final HomesManager homesManager;

    public HomeCommand(MessageManager messageManager, HomesManager homesManager) {
        this.messageManager = messageManager;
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
        if(homesManager.getHome(player.getUniqueId(),homeName)==null){
            messageManager.sendMessageFromConfig(player,"usage.dont-exist", Map.of("name",homeName));
            return true;
        }







        return true;
    }
}

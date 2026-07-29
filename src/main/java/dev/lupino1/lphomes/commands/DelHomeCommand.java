package dev.lupino1.lphomes.commands;

import dev.lupino1.lphomes.LPHomes;
import dev.lupino1.lphomes.managers.HomesManager;
import dev.lupino1.lphomes.managers.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;


public class DelHomeCommand implements CommandExecutor {

    private final LPHomes plugin;
    private final HomesManager homesManager;
    private final MessageManager messageManager;

    public DelHomeCommand(LPHomes plugin, HomesManager homesManager) {
        this.plugin = plugin;
        this.homesManager = homesManager;
        this.messageManager = plugin.getMessageManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length < 1) {
            messageManager.sendMessageFromConfig(player,"usage.delhome");
            return true;
        }

        String homeName = args[0];

        homesManager.deleteHome(player.getUniqueId(), homeName).thenAccept(success -> {
            if (success) {
                messageManager.sendMessageFromConfig(player,"cmd.deleted", Map.of("name",homeName));
            } else {
                messageManager.sendMessageFromConfig(player,"usage.dont-exist", Map.of("name",homeName));
            }
        });

        return true;
    }
}
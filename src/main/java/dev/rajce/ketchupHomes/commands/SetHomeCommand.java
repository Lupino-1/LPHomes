package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.CompletableFuture;


public class SetHomeCommand implements CommandExecutor {

    private final KetchupHomes plugin;
    private final HomesManager homesManager;
    private final MessageManager messageManager;

    public SetHomeCommand(KetchupHomes plugin, HomesManager homesManager) {
        this.plugin = plugin;
        this.homesManager = homesManager;
        this.messageManager = plugin.getMessageManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length < 1) {

            return true;
        }

        String homeName = args[0];


        if (!homesManager.isValidName(homeName)) {
            messageManager.sendMessageFromConfig(player,"usage.invalid-name");
            return true;
        }

        int limit = (int) homesManager.getHomeCount(player.getUniqueId());

        if (homesManager.getHomes(player.getUniqueId()).size() >= limit) {
            messageManager.sendMessageFromConfig(player,"usage.limit", Map.of("limit",String.valueOf(limit)));
            return true;
        }

        homesManager.createHome(player.getUniqueId(), homeName, player.getLocation())
                .thenAccept(success -> {
                    if (success) {
                        messageManager.sendMessageFromConfig(player,"cmd.created", Map.of("name",homeName));
                    } else {
                        messageManager.sendMessageFromConfig(player,"usage.same-home", Map.of("name",homeName));
                    }
                });

        return true;
    }


}





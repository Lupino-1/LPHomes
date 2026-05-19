package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.managers.HomesManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class DelHomeCommand implements CommandExecutor {

    private final KetchupHomes plugin;
    private final HomesManager homesManager;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length < 1) {
            player.sendMessage("§cUsage: /delhome <name>");
            return true;
        }

        String homeName = args[0];


        homesManager.deleteHome(player.getUniqueId(), homeName).thenAccept(success -> {
            if (success) {
                player.sendMessage("§aDomov §f" + homeName + " §abyl úspěšně smazán.");
            } else {
                player.sendMessage("§cTento domov neexistuje.");
            }
        });

        return true;
    }
}
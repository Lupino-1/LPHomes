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
public class SetHomeCommand implements CommandExecutor {

    private final KetchupHomes plugin;
    private final HomesManager homesManager;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length < 1) {
            player.sendMessage("§cPoužití: /sethome <název>");
            return true;
        }

        String homeName = args[0];
        int limit = (int) homesManager.getHomeCount(player.getUniqueId());


        homesManager.createHome(player.getUniqueId(), homeName, player.getLocation(), limit)
                .thenAccept(success -> {
                    if (success) {
                        player.sendMessage("§aDomov §f" + homeName + " §abyl úspěšně vytvořen.");
                    } else {
                        player.sendMessage("§cChyba: Domov již existuje nebo jsi dosáhl limitu (" + limit + ").");
                    }
                });

        return true;
    }

    public boolean isValidName(String name) {

        return name.matches("^[a-zA-Z0-9_]{1,16}$");
    }
}





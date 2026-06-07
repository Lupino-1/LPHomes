package dev.rajce.ketchupHomes.tabcompleters;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class HomesCompleter implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {

        List<String> list = new ArrayList<>();

        if (!(sender instanceof Player player)) {
            return list;
        }


        List<String> playerNames = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            playerNames.add(online.getName());
        }


        if (args.length == 1) {

            if (hasPermission(player, "reload")) list.add("reload");
            if (hasPermission(player, "homes.others")) list.add("manage");
            if (hasPermission(player, "migrate")) list.add("migrate");

            return list;
        }


        if (args.length == 2) {

            if (hasPermission(player, "homes.others")){

                return playerNames;
            }

        }

        return list;
    }


    private boolean hasPermission(Player player, String command) {
        return player.hasPermission("ketchuphomes.command." + command) || player.hasPermission("ketchuphomes.admin");
    }
}

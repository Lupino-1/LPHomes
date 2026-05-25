package dev.rajce.ketchupHomes.tabcompleters;

import dev.rajce.ketchupHomes.managers.HomesManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
@RequiredArgsConstructor
public class DelHomeCompleter implements TabCompleter {

    private final HomesManager homesManager;

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {

        if (strings.length==1){

            if(!(commandSender instanceof Player player))return null;

            return homesManager.getHomesNames(player.getUniqueId());
        }


        return null;
    }
}

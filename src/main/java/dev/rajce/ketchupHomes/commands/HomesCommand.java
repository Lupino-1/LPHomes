package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class HomesCommand implements CommandExecutor {


    private final KetchupHomes plugin;
    private final HomesManager homesManager;
    private final MessageManager messageManager;

    public HomesCommand(KetchupHomes plugin, HomesManager homesManager) {
        this.plugin = plugin;
        this.homesManager = homesManager;
        this.messageManager = plugin.getMessageManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {

        if (args.length < 1) {
            if(!(commandSender instanceof Player player)) return true;
            if(!commandSender.hasPermission("ketchuphomes.command.homes")){
                messageManager.sendMessageFromConfig(commandSender,"no-perm");
                return true;
            }


            //Open menu


            return true;
        }

        switch (args[0].toLowerCase()){

            case "manage":
                if(!(commandSender instanceof Player sender)) return true;
                if(args.length<2){

                    messageManager.sendMessageFromConfig(sender,"usage.manage");
                    return true;
                }

                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if(!target.hasPlayedBefore()){
                    messageManager.sendMessageFromConfig(sender, "invalid-player");
                    return true;
                }

                return true;


            case "reload":
                try {
                    homesManager.reload();
                    messageManager.reloadMessages();
                    plugin.reloadConfig();
                }catch (Exception e){


                }
                messageManager.sendMessageFromConfig(commandSender,"reload");


        }


        return true;
    }
}

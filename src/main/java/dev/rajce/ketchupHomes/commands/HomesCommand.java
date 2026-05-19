package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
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
            if(!commandSender.hasPermission("ketchuphomes.command.homes")){
                messageManager.sendMessageFromConfig(commandSender,"no-perm");
                return true;
            }


            //Open menu


            return true;
        }

        switch (args[0].toLowerCase()){




        }


        return true;
    }
}

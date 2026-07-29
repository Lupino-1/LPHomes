package dev.lupino1.lphomes.commands;

import dev.lupino1.lphomes.LPHomes;
import dev.lupino1.lphomes.folia.FoliaManager;
import dev.lupino1.lphomes.managers.HomesManager;
import dev.lupino1.lphomes.managers.MenuManager;
import dev.lupino1.lphomes.managers.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class HomesCommand implements CommandExecutor {
    private final LPHomes plugin;
    private final HomesManager homesManager;
    private final MessageManager messageManager;
    private final MenuManager menuManager;


    public HomesCommand(LPHomes plugin, HomesManager homesManager) {
        this.plugin = plugin;
        this.homesManager = homesManager;
        this.messageManager = plugin.getMessageManager();
        this.menuManager = plugin.getMenuManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {

        if (args.length < 1) {
            if(!(commandSender instanceof Player player)) return true;

            if(!hasPermission(player,"homes")){
                messageManager.sendMessageFromConfig(commandSender,"no-perm");
                return true;
            }

            menuManager.openHomeGui(player,player,plugin.getGuiConfig(),plugin.getDeleteConfirmConfig());

            return true;
        }

        switch (args[0].toLowerCase()){

            case "manage":

                if(!(commandSender instanceof Player player)) return true;

                if(!hasPermission(player,"homes.others")){
                    messageManager.sendMessageFromConfig(commandSender,"no-perm");
                    return true;
                }
                if(args.length<2){
                    messageManager.sendMessageFromConfig(player,"usage.manage");
                    return true;
                }

                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if(!target.hasPlayedBefore()){
                    messageManager.sendMessageFromConfig(player, "invalid-player");
                    return true;
                }
                menuManager.openHomeGui(player,target,plugin.getGuiConfig(),plugin.getDeleteConfirmConfig());
                return true;


            case "reload":
                if(!hasPermission(commandSender,"homes.others")) {
                    messageManager.sendMessageFromConfig(commandSender, "no-perm");
                    return true;
                }
                FoliaManager.runAsync(()->{
                    try {
                        homesManager.reload();
                        messageManager.reloadMessages();
                        plugin.reloadGuiConfigs();

                    }catch (Exception e){
                        plugin.getSLF4JLogger().error("Reload error!", e);

                        FoliaManager.runGlobal(()->{
                            messageManager.sendMessageFromConfig(commandSender,"reload-fail");

                        });
                    }
                    FoliaManager.runGlobal(()->{
                        messageManager.sendMessageFromConfig(commandSender,"reload");

                    });

                });
                return true;
            case "migrate":
                if(!hasPermission(commandSender,"migrate")) {
                    messageManager.sendMessageFromConfig(commandSender, "no-perm");
                    return true;
                }
                if(args.length<2){
                    messageManager.sendMessageFromConfig(commandSender,"usage.migrate");
                    return true;
                }

                homesManager.importFromJSON(commandSender,args[1]);

                return true;
            case "confirm":
                if(!(commandSender instanceof Player player)) return true;

                if(!hasPermission(commandSender,"confirm")) {
                    messageManager.sendMessageFromConfig(commandSender, "no-perm");
                    return true;
                }

                if(homesManager.getHomeConfirm().getOrDefault(player.getUniqueId(),null)!=null){
                    int cooldown = plugin.getConfig().getInt("teleport-time");
                    if (player.hasPermission("lphomes.admin") || player.hasPermission("lphomes.cooldown.bypass")) {
                        cooldown = 0;
                    }
                    Location location = homesManager.getHomeConfirm().remove(player.getUniqueId());
                    homesManager.teleportPlayer(player,location,cooldown,false);
                    return true;
                }

                messageManager.sendMessageFromConfig(commandSender, "no-confirm");
                return true;

        }


        return true;
    }
    public static boolean hasPermission(Player player, String command) {
        return player.hasPermission("lphomes.command." + command) || player.hasPermission("lphomes.admin");
    }
    public static boolean hasPermission(CommandSender sender, String command) {
        return sender.hasPermission("lphomes.command." + command) || sender.hasPermission("lphomes.admin");
    }

}

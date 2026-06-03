package dev.rajce.ketchupHomes.commands;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.configs.GuiConfig;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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

    private final GuiConfig homeGuiConfig;

    public HomesCommand(KetchupHomes plugin, HomesManager homesManager) {
        this.plugin = plugin;
        this.homesManager = homesManager;
        this.messageManager = plugin.getMessageManager();
        this.homeGuiConfig = plugin.getGuiConfig();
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

                }catch (Exception e){


                }
                messageManager.sendMessageFromConfig(commandSender,"reload");


        }


        return true;
    }

    public void openHomeGui(Player player,GuiConfig guiConfig) {
    PaginatedGui gui = Gui.paginated()
            .title(Component.text(messageManager.translateLegacy(guiConfig.getTitle())))
            .rows(guiConfig.getRows())
            .create();

    guiConfig.getItems().forEach((key, itemCfg) -> {
        GuiItem item = ItemBuilder.from(Material.valueOf(itemCfg.getMaterial()))
                .setName(messageManager.translateLegacy(itemCfg.getName()))
                .setLore(messageManager.translateLore(itemCfg.getLore()))
                .asGuiItem(event -> {
                    handleAction(player, itemCfg.getAction(), key,gui);
                });

        for(int i:itemCfg.getParsedSlots()){
            gui.setItem(i,item);
        }
    });

    FoliaManager.runAtEntity(player, () -> gui.open(player));
}

    private void handleAction(Player player, String action, String key,PaginatedGui gui) {
        if (action == null) return;

        switch (action.toLowerCase()) {
            case "teleport":
                // Logika pro teleportaci (např. zavoláš homesManager.teleportPlayer)
                break;
            case "close":
                player.closeInventory();
                break;
            // další akce...
        }
    }
}

package dev.rajce.ketchupHomes.managers;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.configs.GuiConfig;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.models.Home;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.builder.item.SkullBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuManager {

    private final MessageManager messageManager;

    private final HomesManager homesManager;

    private final KetchupHomes plugin;


    public MenuManager(MessageManager messageManager, HomesManager homesManager, KetchupHomes plugin) {
        this.messageManager = messageManager;
        this.homesManager = homesManager;
        this.plugin = plugin;
    }

    public void openHomeGui(Player player, GuiConfig guiConfig) {
        PaginatedGui gui = Gui.paginated()
                .title(Component.text(messageManager.translateLegacy(guiConfig.getTitle())))
                .rows(guiConfig.getRows())
                .create();

        gui.setDefaultClickAction(event -> event.setCancelled(true));



        guiConfig.getItems().forEach((key, itemCfg) -> {
            if (itemCfg.getLeftClickActions().contains("teleport") || itemCfg.getRightClickActions().contains("teleport")) {

                for (String homeName : homesManager.getHomesNames(player.getUniqueId())) {


                    GuiItem homeItem = ItemBuilder.from(itemCfg.parseItem(itemCfg.getMaterial()))
                            .setName(messageManager.replacePlaceholders(itemCfg.getName(), Map.of("home", homeName)))
                            .setLore(messageManager.replacePlaceholdersInLore(itemCfg.getLore(),Map.of("home", homeName) ))
                            .model(itemCfg.getModelData())
                            .asGuiItem(event -> {
                                if (event.isLeftClick()) {
                                    handleHomeAction(player, itemCfg.getLeftClickActions(), homeName, gui);
                                }
                                if (event.isRightClick()) {
                                    handleHomeAction(player, itemCfg.getRightClickActions(), homeName, gui);
                                }
                            });

                    gui.addItem(homeItem);
                }
                return;
            }

            Map<String, String> placeholders = Map.of(
                    "current-page", String.valueOf(gui.getCurrentPageNum()),
                    "next-page", String.valueOf(gui.getNextPageNum()),
                    "prev-page", String.valueOf(gui.getPrevPageNum()),
                    "max-page", String.valueOf(gui.getPagesNum())
            );

            GuiItem staticItem = ItemBuilder.from(itemCfg.parseItem(itemCfg.getMaterial()))
                    .setName(messageManager.replacePlaceholders(itemCfg.getName(), placeholders))
                    .setLore(messageManager.replacePlaceholdersInLore(itemCfg.getLore(), placeholders))
                    .model(itemCfg.getModelData())
                    .asGuiItem(event -> {
                        if (event.isLeftClick()) {
                            handleStaticAction(player, itemCfg.getLeftClickActions(), key, gui);
                        }
                        if (event.isRightClick()) {
                            handleStaticAction(player, itemCfg.getRightClickActions(), key, gui);
                        }
                    });

            for (int i : itemCfg.getParsedSlots()) {
                gui.setItem(i, staticItem);
            }
        });

        FoliaManager.runAtEntity(player, () -> gui.open(player));
    }


    private void handleHomeAction(Player player, List<String> actions, String homeName, PaginatedGui gui) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "teleport":

                    player.closeInventory();
                    Home home = homesManager.getHome(player.getUniqueId(),homeName);
                    if(home==null){
                        messageManager.sendMessageFromConfig(player,"usage.dont-exist", Map.of("name",homeName));
                        return;
                    }
                    int cooldown = plugin.getConfig().getInt("teleport-time");
                    if (player.hasPermission("ketchuphomes.admin")||player.hasPermission("ketchuphomes.cooldown.bypass")){
                        cooldown = 0;
                    }
                    homesManager.teleportPlayer(player, home.getLocation(),cooldown);

                    break;
                case "close":
                    player.closeInventory();
                    break;
                case "delete":
                    gui.close(player);
                    homesManager.deleteHome(player.getUniqueId(), homeName).thenAccept(success -> {
                        if (success) {
                            messageManager.sendMessageFromConfig(player,"cmd.deleted", Map.of("name",homeName));
                        } else {
                            messageManager.sendMessageFromConfig(player,"usage.dont-exist", Map.of("name",homeName));
                        }
                    });
                    //openHomeGui();
                    break;
            }
        }
    }

    private void handleStaticAction(Player player, List<String> actions, String key, PaginatedGui gui) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "close":
                    player.closeInventory();
                    break;
                case "next_page":
                    gui.next();
                    break;
                case "prev_page":
                    gui.previous();
                    break;
            }
        }
    }




}

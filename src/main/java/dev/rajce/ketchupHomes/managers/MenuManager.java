package dev.rajce.ketchupHomes.managers;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.configs.GuiConfig;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.models.Home;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import dev.triumphteam.gui.guis.BaseGui;
import net.kyori.adventure.text.Component;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MenuManager {

    private final MessageManager messageManager;
    private final HomesManager homesManager;
    private final KetchupHomes plugin;

    public MenuManager(MessageManager messageManager, HomesManager homesManager, KetchupHomes plugin) {
        this.messageManager = messageManager;
        this.homesManager = homesManager;
        this.plugin = plugin;
    }

    public void openHomeGui(Player viewer, OfflinePlayer target, GuiConfig guiConfig, GuiConfig confirmGuiConfig) {
        UUID targetUuid = target.getUniqueId();

        homesManager.getHomesNamesAsync(targetUuid).thenAccept(homes -> {
            FoliaManager.runAtEntity(viewer, () -> {
                buildAndOpenHomeGui(viewer, targetUuid, homes, guiConfig, confirmGuiConfig);
            });
        });
    }

    private void buildAndOpenHomeGui(Player viewer, UUID targetUuid, List<String> homes, GuiConfig guiConfig, GuiConfig confirmGuiConfig) {
        PaginatedGui gui = Gui.paginated()
                .title(Component.text(messageManager.translateLegacy(guiConfig.getTitle())))
                .rows(guiConfig.getRows())
                .create();

        gui.setDefaultClickAction(event -> event.setCancelled(true));

        guiConfig.getItems().forEach((key, itemCfg) -> {
            if (itemCfg.getLeftClickActions().contains("teleport") || itemCfg.getRightClickActions().contains("teleport")) {

                for (String homeName : homes) {
                    GuiItem homeItem = ItemBuilder.from(itemCfg.parseItem(itemCfg.getMaterial()))
                            .setName(messageManager.replacePlaceholders(itemCfg.getName(), Map.of("home", homeName)))
                            .setLore(messageManager.replacePlaceholdersInLore(itemCfg.getLore(), Map.of("home", homeName)))
                            .model(itemCfg.getModelData())
                            .asGuiItem(event -> {
                                if (event.isLeftClick()) {
                                    handleHomeAction(viewer, targetUuid, itemCfg.getLeftClickActions(), homeName, guiConfig, confirmGuiConfig);
                                }
                                if (event.isRightClick()) {
                                    handleHomeAction(viewer, targetUuid, itemCfg.getRightClickActions(), homeName, guiConfig, confirmGuiConfig);
                                }
                            });

                    gui.addItem(homeItem);
                }
            }
        });

        Map<String, String> placeholders = Map.of(
                "current-page", String.valueOf(gui.getCurrentPageNum()),
                "next-page", String.valueOf(gui.getNextPageNum()),
                "prev-page", String.valueOf(gui.getPrevPageNum()),
                "max-page", String.valueOf(gui.getPagesNum())
        );

        guiConfig.getItems().forEach((key, itemCfg) -> {
            if (itemCfg.getLeftClickActions().contains("teleport") || itemCfg.getRightClickActions().contains("teleport")) {
                return;
            }

            GuiItem staticItem = ItemBuilder.from(itemCfg.parseItem(itemCfg.getMaterial()))
                    .setName(messageManager.replacePlaceholders(itemCfg.getName(), placeholders))
                    .setLore(messageManager.replacePlaceholdersInLore(itemCfg.getLore(), placeholders))
                    .model(itemCfg.getModelData())
                    .asGuiItem(event -> {
                        if (event.isLeftClick()) {
                            handleStaticAction(viewer, itemCfg.getLeftClickActions(), gui);
                        }
                        if (event.isRightClick()) {
                            handleStaticAction(viewer, itemCfg.getRightClickActions(), gui);
                        }
                    });

            for (int i : itemCfg.getParsedSlots()) {
                gui.setItem(i, staticItem);
            }
        });

        gui.open(viewer);
    }

    private void openConfirmDeleteGui(Player viewer, UUID targetUuid, String homeName, GuiConfig mainGuiConfig, GuiConfig confirmGuiConfig) {
        String formattedTitle = messageManager.replacePlaceholders(confirmGuiConfig.getTitle(), Map.of("home", homeName));

        BaseGui gui = Gui.gui()
                .title(Component.text(messageManager.translateLegacy(formattedTitle)))
                .rows(confirmGuiConfig.getRows())
                .create();

        gui.setDefaultClickAction(event -> event.setCancelled(true));
        Map<String, String> placeholders = Map.of("home", homeName);

        confirmGuiConfig.getItems().forEach((key, itemCfg) -> {
            GuiItem guiItem = ItemBuilder.from(itemCfg.parseItem(itemCfg.getMaterial()))
                    .setName(messageManager.replacePlaceholders(itemCfg.getName(), placeholders))
                    .setLore(messageManager.replacePlaceholdersInLore(itemCfg.getLore(), placeholders))
                    .model(itemCfg.getModelData())
                    .asGuiItem(event -> {
                        if (event.isLeftClick()) {
                            handleConfirmAction(viewer, targetUuid, itemCfg.getLeftClickActions(), homeName, mainGuiConfig, confirmGuiConfig);
                        }
                        if (event.isRightClick()) {
                            handleConfirmAction(viewer, targetUuid, itemCfg.getRightClickActions(), homeName, mainGuiConfig, confirmGuiConfig);
                        }
                    });

            for (int i : itemCfg.getParsedSlots()) {
                gui.setItem(i, guiItem);
            }
        });

        FoliaManager.runAtEntity(viewer, () -> gui.open(viewer));
    }

    private void handleHomeAction(Player viewer, UUID targetUuid, List<String> actions, String homeName, GuiConfig mainGuiConfig, GuiConfig confirmGuiConfig) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "teleport":
                    viewer.closeInventory();
                    if(!hasPermission(viewer,"homes.others.teleport")){
                        messageManager.sendMessageFromConfig(viewer,"no-perm");
                        return;
                    }

                    homesManager.getHomeAsync(targetUuid, homeName).thenAccept(home -> {
                        FoliaManager.runAtEntity(viewer, () -> {
                            if (home == null) {
                                messageManager.sendMessageFromConfig(viewer, "usage.dont-exist", Map.of("name", homeName));
                                return;
                            }
                            int cooldown = plugin.getConfig().getInt("teleport-time");
                            if (viewer.hasPermission("ketchuphomes.admin") || viewer.hasPermission("ketchuphomes.cooldown.bypass")) {
                                cooldown = 0;
                            }
                            homesManager.teleportPlayer(viewer, home.getLocation(), cooldown);
                        });
                    });
                    return;

                case "close":
                    viewer.closeInventory();
                    return;

                case "delete":
                    if(!hasPermission(viewer,"homes.others.delete")){
                        messageManager.sendMessageFromConfig(viewer,"no-perm");
                        return;
                    }
                    openConfirmDeleteGui(viewer, targetUuid, homeName, mainGuiConfig, confirmGuiConfig);
                    return;
            }
        }
    }

    private void handleConfirmAction(Player viewer, UUID targetUuid, List<String> actions, String homeName, GuiConfig mainGuiConfig, GuiConfig confirmGuiConfig) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "confirm_delete":
                    viewer.closeInventory();
                    homesManager.deleteHome(targetUuid, homeName).thenAccept(success -> {
                        FoliaManager.runAtEntity(viewer, () -> {
                            if (success) {
                                messageManager.sendMessageFromConfig(viewer, "cmd.deleted", Map.of("name", homeName));
                            } else {
                                messageManager.sendMessageFromConfig(viewer, "usage.dont-exist", Map.of("name", homeName));
                            }
                        });
                    });
                    return;

                case "cancel_delete":
                    OfflinePlayer offlineTarget = plugin.getServer().getOfflinePlayer(targetUuid);
                    openHomeGui(viewer, offlineTarget, mainGuiConfig, confirmGuiConfig);
                    return;

                case "close":
                    viewer.closeInventory();
                    return;
            }
        }
    }

    private void handleStaticAction(Player viewer, List<String> actions, PaginatedGui gui) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "close":
                    viewer.closeInventory();
                    return;
                case "next_page":
                    gui.next();
                    return;
                case "prev_page":
                    gui.previous();
                    return;
            }
        }
    }

    private boolean hasPermission(Player player, String command) {
        return player.hasPermission("ketchuphomes.command." + command) || player.hasPermission("ketchuphomes.admin");
    }
}
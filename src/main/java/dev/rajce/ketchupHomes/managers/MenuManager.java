package dev.rajce.ketchupHomes.managers;

import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.commands.HomesCommand;
import dev.rajce.ketchupHomes.configs.ConfirmGuiConfig;
import dev.rajce.ketchupHomes.configs.GuiConfig;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.models.Home;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.text.Component;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    public void openHomeGui(Player viewer, OfflinePlayer target, GuiConfig guiConfig, ConfirmGuiConfig confirmGuiConfig) {
        UUID targetUuid = target.getUniqueId();

        homesManager.getHomesNamesAsync(targetUuid).thenAccept(homes -> {
            FoliaManager.runAtEntity(viewer, () -> {
                buildAndOpenHomeGui(viewer, targetUuid, homes, 0, guiConfig, confirmGuiConfig);
            });
        });
    }

    private List<Integer> getHomeSlots(GuiConfig guiConfig) {
        List<Integer> homeSlots = new ArrayList<>();
        guiConfig.getItems().forEach((key, itemCfg) -> {
            if (itemCfg.getLeftClickActions().contains("teleport") || itemCfg.getRightClickActions().contains("teleport")) {
                homeSlots.addAll(itemCfg.getParsedSlots());
            }
        });

        if (homeSlots.isEmpty()) {
            Set<Integer> staticSlots = new HashSet<>();
            guiConfig.getItems().forEach((key, itemCfg) -> {
                if (!itemCfg.getLeftClickActions().contains("teleport") && !itemCfg.getRightClickActions().contains("teleport")) {
                    staticSlots.addAll(itemCfg.getParsedSlots());
                }
            });

            int totalSlots = guiConfig.getRows() * 9;
            for (int i = 0; i < totalSlots; i++) {
                if (!staticSlots.contains(i)) {
                    homeSlots.add(i);
                }
            }
        }

        return homeSlots;
    }

    private void buildAndOpenHomeGui(Player viewer, UUID targetUuid, List<String> homes, int currentPage, GuiConfig guiConfig, ConfirmGuiConfig confirmGuiConfig) {
        List<Integer> homeSlots = getHomeSlots(guiConfig);
        int itemsPerPage = homeSlots.size();
        if (itemsPerPage == 0) itemsPerPage = 1;

        int maxPages = (int) Math.ceil((double) homes.size() / itemsPerPage);
        if (maxPages == 0) maxPages = 1;

        Map<String, String> placeholders = Map.of(
                "current-page", String.valueOf(currentPage + 1),
                "next-page", String.valueOf(Math.min(currentPage + 2, maxPages)),
                "prev-page", String.valueOf(Math.max(currentPage, 1)),
                "max-page", String.valueOf(maxPages)

        );

        final int max = maxPages;

        Component formattedTitle = messageManager.replacePlaceholdersAndColors(guiConfig.getTitle(), placeholders);

        Gui gui = Gui.gui()
                .title(formattedTitle)
                .rows(guiConfig.getRows())
                .create();

        gui.setDefaultClickAction(event -> event.setCancelled(true));

        int startIndex = currentPage * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, homes.size());

        List<String> pageHomes = (startIndex < homes.size() && startIndex >= 0)
                ? homes.subList(startIndex, endIndex)
                : Collections.emptyList();

        guiConfig.getItems().forEach((key, itemCfg) -> {
            if (itemCfg.getLeftClickActions().contains("teleport") || itemCfg.getRightClickActions().contains("teleport")) {

                for (int i = 0; i < pageHomes.size(); i++) {
                    String homeName = pageHomes.get(i);
                    int slot = homeSlots.get(i);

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

                    gui.setItem(slot, homeItem);
                }
            }
        });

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
                            handleStaticAction(viewer, targetUuid, homes, currentPage,max,itemCfg.getLeftClickActions(), guiConfig, confirmGuiConfig);
                        }
                        if (event.isRightClick()) {
                            handleStaticAction(viewer, targetUuid, homes, currentPage,max ,itemCfg.getRightClickActions(), guiConfig, confirmGuiConfig);

                        }
                    });


            for (int i : itemCfg.getParsedSlots()) {
                if(i< guiConfig.getRows()*9){
                    gui.setItem(i, staticItem);
                }

            }
        });

        gui.open(viewer);
    }

    private void openConfirmDeleteGui(Player viewer, UUID targetUuid, String homeName, GuiConfig mainGuiConfig, ConfirmGuiConfig confirmGuiConfig) {
        Component formattedTitle = messageManager.replacePlaceholdersAndColors(confirmGuiConfig.getTitle(), Map.of("home", homeName));

        Gui gui = Gui.gui()
                .title(formattedTitle)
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

    private void handleHomeAction(Player viewer, UUID targetUuid, List<String> actions, String homeName, GuiConfig mainGuiConfig, ConfirmGuiConfig confirmGuiConfig) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "teleport":
                    viewer.closeInventory();
                    if (!viewer.getUniqueId().equals(targetUuid)&&!HomesCommand.hasPermission(viewer, "homes.others.teleport")) {
                        messageManager.sendMessageFromConfig(viewer, "no-perm");
                        return;
                    }

                    homesManager.getHomeAsync(targetUuid, homeName).thenAccept(home -> {
                        if (!viewer.isOnline()) return;
                        FoliaManager.runAtEntity(viewer, () -> {
                            if (home == null) {
                                messageManager.sendMessageFromConfig(viewer, "usage.dont-exist", Map.of("name", homeName));
                                return;
                            }
                            int cooldown = plugin.getConfig().getInt("teleport-time");
                            boolean safeCheck = plugin.getConfig().getBoolean("check-for-safe-location",true);
                            if (viewer.hasPermission("ketchuphomes.admin") || viewer.hasPermission("ketchuphomes.cooldown.bypass")) {
                                cooldown = 0;
                            }
                            homesManager.teleportPlayer(viewer, home.getLocation(), cooldown,safeCheck);
                        });
                    });
                    return;

                case "close":
                    viewer.closeInventory();
                    return;

                case "delete":
                    if (!viewer.getUniqueId().equals(targetUuid)&&!HomesCommand.hasPermission(viewer, "homes.others.delete")) {
                        messageManager.sendMessageFromConfig(viewer, "no-perm");
                        return;
                    }
                    openConfirmDeleteGui(viewer, targetUuid, homeName, mainGuiConfig, confirmGuiConfig);
                    return;
            }
        }
    }

    private void handleConfirmAction(Player viewer, UUID targetUuid, List<String> actions, String homeName, GuiConfig mainGuiConfig, ConfirmGuiConfig confirmGuiConfig) {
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

    private void handleStaticAction(Player viewer, UUID targetUuid, List<String> homes, int currentPage,int maxPages, List<String> actions, GuiConfig guiConfig, ConfirmGuiConfig confirmGuiConfig) {
        if (actions == null) return;

        for (String action : actions) {
            switch (action.toLowerCase()) {
                case "close":
                    viewer.closeInventory();
                    return;
                case "next_page":

                    if (maxPages == 0) maxPages = 1;

                    if (currentPage + 1 < maxPages) {
                        buildAndOpenHomeGui(viewer, targetUuid, homes, currentPage + 1, guiConfig, confirmGuiConfig);
                    }
                    return;
                case "prev_page":
                    if (currentPage > 0) {
                        buildAndOpenHomeGui(viewer, targetUuid, homes, currentPage - 1, guiConfig, confirmGuiConfig);
                    }
                    return;
            }
        }
    }


}
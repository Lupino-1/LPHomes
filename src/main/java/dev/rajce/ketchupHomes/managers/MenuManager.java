package dev.rajce.ketchupHomes.managers;

import dev.rajce.ketchupHomes.configs.GuiConfig;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class MenuManager {

    private final MessageManager messageManager;

    public MenuManager(MessageManager messageManager) {
        this.messageManager = messageManager;
    }

    public void openHomeGui(Player player, GuiConfig guiConfig) {
        PaginatedGui gui = Gui.paginated()
                .title(Component.text(messageManager.translateLegacy(guiConfig.getTitle())))
                .rows(guiConfig.getRows())
                .create();

        guiConfig.getItems().forEach((key, itemCfg) -> {
            GuiItem item = ItemBuilder.from(Material.valueOf(itemCfg.getMaterial()))
                    .setName(messageManager.translateLegacy(itemCfg.getName()))
                    .setLore(messageManager.translateLore(itemCfg.getLore()))
                    .setSkullTexture("")
                    .asGuiItem(event -> {

                        handleAction(player, itemCfg.getAction(), key,gui);
                    });

            for(int i:itemCfg.getParsedSlots()){
                gui.setItem(i,item);
            }
            gui.setDefaultClickAction(event -> {
                event.setCancelled(true);

            });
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

package dev.rajce.ketchupHomes.configs;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.NameStrategy;
import eu.okaeri.configs.annotation.Names;
import lombok.*;

import java.util.*;

@Names(strategy = NameStrategy.HYPHEN_CASE)
@Getter @Setter
@EqualsAndHashCode(callSuper = false)
public class ConfirmGuiConfig extends OkaeriConfig {

    private String title = "&4Smazat domov %home%?";
    private int rows = 3;
    private Map<String, GuiItemConfig> items = new HashMap<>();

    public ConfirmGuiConfig() {
        GuiItemConfig background = new GuiItemConfig();
        background.setMaterial("BLACK_STAINED_GLASS_PANE");
        background.setName(" ");
        background.setSlots(List.of("0-9", "17-26"));
        background.setModelData(0);
        items.put("background", background);

        GuiItemConfig confirmButton = new GuiItemConfig();
        confirmButton.setMaterial("GREEN_STAINED_GLASS_PANE");
        confirmButton.setName("&a&l[ POTVRDIT ]");
        confirmButton.setSlots(List.of("10", "11", "12"));
        confirmButton.setLeftClickActions(List.of("confirm_delete"));
        confirmButton.setModelData(0);
        items.put("confirm-button", confirmButton);

        GuiItemConfig cancelButton = new GuiItemConfig();
        cancelButton.setMaterial("RED_STAINED_GLASS_PANE");
        cancelButton.setName("&c&l[ ZRUŠIT ]");
        cancelButton.setSlots(List.of("14", "15", "16"));
        cancelButton.setLeftClickActions(List.of("cancel_delete"));
        cancelButton.setModelData(0);
        items.put("cancel-button", cancelButton);
    }
}
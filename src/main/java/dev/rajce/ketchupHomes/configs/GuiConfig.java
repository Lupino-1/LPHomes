package dev.rajce.ketchupHomes.configs;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.NameStrategy;
import eu.okaeri.configs.annotation.Names;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Names(strategy = NameStrategy.HYPHEN_CASE)
@Getter @Setter
public class GuiConfig extends OkaeriConfig {

    private String title = "&8Seznam domovů";
    private int rows = 3;
    private Map<String, GuiItemConfig> items = new HashMap<>();

    public GuiConfig() {
        // Příklad defaultního itemu v configu
        GuiItemConfig background = new GuiItemConfig();
        background.setMaterial("GRAY_STAINED_GLASS_PANE");
        background.setName(" ");
        background.setSlots(List.of("0-8", "18-26")); // Horní a dolní řada
        background.setAction("none");
        items.put("background", background);
    }


}
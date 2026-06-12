package dev.rajce.ketchupHomes.configs;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.NameStrategy;
import eu.okaeri.configs.annotation.Names;
import lombok.*;

import java.util.*;

@Names(strategy = NameStrategy.HYPHEN_CASE)
@Getter @Setter
@EqualsAndHashCode(callSuper = false)
public class GuiConfig extends OkaeriConfig {

    private String title = "&8Tvoje domovy (Strana %current-page%/%max-page%)";
    private int rows = 4;
    private Map<String, GuiItemConfig> items = new HashMap<>();

    public GuiConfig() {
        GuiItemConfig background = new GuiItemConfig();
        background.setMaterial("GRAY_STAINED_GLASS_PANE");
        background.setName(" ");
        background.setSlots(List.of("0-8", "27-35"));
        background.setModelData(0);
        items.put("background", background);

        GuiItemConfig homeTemplate = new GuiItemConfig();
        homeTemplate.setMaterial("CYAN_BED");
        homeTemplate.setName("&b&lDomov: &f%home%");
        homeTemplate.setLore(List.of("&7Kliknutím se teleportuješ.", "&cPravým kliknutím domov smažeš."));
        homeTemplate.setSlots(List.of("9-26"));
        homeTemplate.setLeftClickActions(List.of("teleport"));
        homeTemplate.setRightClickActions(List.of("delete"));
        homeTemplate.setModelData(0);
        items.put("home-template", homeTemplate);

        GuiItemConfig prevPage = new GuiItemConfig();
        prevPage.setMaterial("ARROW");
        prevPage.setName("&a&l<- Předchozí strana");
        prevPage.setSlots(List.of("30"));
        prevPage.setLeftClickActions(List.of("prev_page"));
        prevPage.setModelData(0);
        items.put("previous-page-button", prevPage);

        GuiItemConfig nextPage = new GuiItemConfig();
        nextPage.setMaterial("ARROW");
        nextPage.setName("&a&lNásledující strana ->");
        nextPage.setSlots(List.of("32"));
        nextPage.setLeftClickActions(List.of("next_page"));
        nextPage.setModelData(0);
        items.put("next-page-button", nextPage);

        GuiItemConfig closeMenu = new GuiItemConfig();
        closeMenu.setMaterial("BARRIER");
        closeMenu.setName("&c&lZavřít menu");
        closeMenu.setSlots(List.of("31"));
        closeMenu.setLeftClickActions(List.of("close"));
        closeMenu.setModelData(0);
        items.put("close-button", closeMenu);
    }
}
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

    private String title = "&8Your Homes (Page %current-page%/%max-page%)";
    private int rows = 6;
    private Map<String, GuiItemConfig> items = new LinkedHashMap<>();

    public GuiConfig() {
        GuiItemConfig background = new GuiItemConfig();
        background.setMaterial("GRAY_STAINED_GLASS_PANE");
        background.setName(" ");
        background.setSlots(List.of("0-8", "45-53"));
        background.setModelData(0);
        items.put("background", background);

        GuiItemConfig homeTemplate = new GuiItemConfig();
        homeTemplate.setMaterial("CYAN_BED");
        homeTemplate.setName("&b&lHome: &f%home%");
        homeTemplate.setLore(List.of("&aLeft click for Teleport.", "&cRight click for delete."));
        homeTemplate.setLeftClickActions(List.of("teleport"));
        homeTemplate.setRightClickActions(List.of("delete"));
        homeTemplate.setModelData(0);
        items.put("home-template", homeTemplate);

        GuiItemConfig prevPage = new GuiItemConfig();
        prevPage.setMaterial("ARROW");
        prevPage.setName("&a&l<- Previous page");
        prevPage.setSlots(List.of("48"));
        prevPage.setLeftClickActions(List.of("prev_page"));
        prevPage.setModelData(0);
        items.put("previous-page-button", prevPage);

        GuiItemConfig nextPage = new GuiItemConfig();
        nextPage.setMaterial("ARROW");
        nextPage.setName("&a&lNext page ->");
        nextPage.setSlots(List.of("50"));
        nextPage.setLeftClickActions(List.of("next_page"));
        nextPage.setModelData(0);
        items.put("next-page-button", nextPage);

        GuiItemConfig closeMenu = new GuiItemConfig();
        closeMenu.setMaterial("BARRIER");
        closeMenu.setName("&c&lClose menu");
        closeMenu.setSlots(List.of("49"));
        closeMenu.setLeftClickActions(List.of("close"));
        closeMenu.setModelData(0);
        items.put("close-button", closeMenu);
    }
}
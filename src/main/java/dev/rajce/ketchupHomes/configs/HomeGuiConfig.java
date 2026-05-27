package dev.rajce.ketchupHomes.configs;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.NameStrategy;
import eu.okaeri.configs.annotation.Names;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Names(strategy = NameStrategy.HYPHEN_CASE)
@Getter @Setter
public class HomeGuiConfig extends OkaeriConfig {

    private String title = "&8Seznam domovů";
    private int rows = 3;
    private Map<String, GuiItemConfig> items = new HashMap<>();

    public HomeGuiConfig() {
        // Příklad defaultního itemu v configu
        GuiItemConfig background = new GuiItemConfig();
        background.setMaterial("GRAY_STAINED_GLASS_PANE");
        background.setName(" ");
        background.setSlots(List.of("0-8", "18-26")); // Horní a dolní řada
        background.setAction("none");
        items.put("background", background);
    }

    @Getter @Setter
    public static class GuiItemConfig extends OkaeriConfig {
        private String material = "STONE";
        private String name = "Položka";
        private List<String> lore = new ArrayList<>();
        private List<String> slots = new ArrayList<>(); // Podpora ["1", "3-5", "9"]
        private String action = "none";

        /**
         * Převede list stringů (včetně rozsahů jako 0-7) na čistý set Integerů.
         */
        public Set<Integer> getParsedSlots() {
            Set<Integer> parsedSlots = new HashSet<>();
            for (String entry : slots) {
                if (entry.contains("-")) {
                    String[] split = entry.split("-");
                    try {
                        int start = Integer.parseInt(split[0]);
                        int end = Integer.parseInt(split[1]);
                        for (int i = Math.min(start, end); i <= Math.max(start, end); i++) {
                            parsedSlots.add(i);
                        }
                    } catch (NumberFormatException ignored) {}
                } else {
                    try {
                        parsedSlots.add(Integer.parseInt(entry));
                    } catch (NumberFormatException ignored) {}
                }
            }
            return parsedSlots;
        }
    }
}
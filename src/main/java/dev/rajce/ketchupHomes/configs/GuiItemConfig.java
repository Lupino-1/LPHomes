package dev.rajce.ketchupHomes.configs;

import eu.okaeri.configs.OkaeriConfig;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class GuiItemConfig extends OkaeriConfig {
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
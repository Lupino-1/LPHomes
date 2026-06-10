package dev.rajce.ketchupHomes.configs;

import com.destroystokyo.paper.profile.PlayerProfile;
import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.NameStrategy;
import eu.okaeri.configs.annotation.Names;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;

@Names(strategy = NameStrategy.HYPHEN_CASE)
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class GuiItemConfig extends OkaeriConfig {
    private String material = "STONE";
    private String name = "Name";
    private int modelData = 0;
    private List<String> lore = new ArrayList<>();
    private List<String> slots = new ArrayList<>();
    private List<String> rightClickActions = new ArrayList<>();
    private List<String> leftClickActions = new ArrayList<>();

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
    public ItemStack parseItem(@NotNull String input) {
        String cleanedInput = input.trim();
        String lowerInput = cleanedInput.toLowerCase();

        if (lowerInput.startsWith("http://") || lowerInput.startsWith("https://")) {
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullMeta = (SkullMeta) skull.getItemMeta();

            if (skullMeta != null) {
                PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
                try {
                    profile.getTextures().setSkin(new URL(cleanedInput));
                    skullMeta.setOwnerProfile(profile);
                    skull.setItemMeta(skullMeta);
                    return skull;
                } catch (MalformedURLException e) {
                    Bukkit.getLogger().warning("[KetchupHomes] Invalid texture URL in config: " + cleanedInput);
                    return new ItemStack(Material.STONE);
                }
            }
        }

        try {
            Material material = Material.valueOf(cleanedInput.toUpperCase());
            return new ItemStack(material);
        } catch (IllegalArgumentException e) {
            Bukkit.getLogger().warning("[KetchupHomes] Invalid material name in config: " + cleanedInput);
            return new ItemStack(Material.STONE);
        }
    }
}
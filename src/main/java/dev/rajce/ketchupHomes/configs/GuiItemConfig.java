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

            return createSkull(cleanedInput);
        }

        try {
            Material material = Material.valueOf(cleanedInput.toUpperCase());
            return new ItemStack(material);
        } catch (IllegalArgumentException e) {
            Bukkit.getLogger().warning("[KetchupHomes] Invalid material name in config: " + cleanedInput);
            return new ItemStack(Material.STONE);
        }
    }
    private ItemStack createSkull(String url) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        if (meta == null) return item;

        try {
            UUID id = UUID.nameUUIDFromBytes(url.getBytes());
            org.bukkit.profile.PlayerProfile profile = Bukkit.createPlayerProfile(id);
            org.bukkit.profile.PlayerTextures textures = profile.getTextures();
            textures.setSkin(java.net.URI.create(url).toURL());
            profile.setTextures(textures);
            meta.setOwnerProfile(profile);
        } catch (Exception e) {
            Bukkit.getLogger().warning("Something went wrong with this url: " + url);
        }
        item.setItemMeta(meta);
        return item;
    }
}
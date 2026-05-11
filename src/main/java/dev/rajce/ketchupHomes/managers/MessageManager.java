package dev.rajce.ketchupHomes.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageManager {
    private final File messagesFile;
    private FileConfiguration messagesConfig;

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public MessageManager(JavaPlugin plugin) {
        messagesFile = new File(plugin.getDataFolder() , "messages.yml");

        if (!messagesFile.exists()) {
            try {
                messagesFile.getParentFile().mkdirs();
                plugin.saveResource("messages.yml", false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }


    public Component translateColors(String input) {
        if (input == null || input.isEmpty()) return Component.empty();
        String result = input;
        result = result.replaceAll("(?i)&x&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])", "<#$1$2$3$4$5$6>");
        result = result.replaceAll("&#([A-Fa-f0-9]{6})", "<#$1>");
        result = result.replaceAll("(?<!<)#([A-Fa-f0-9]{6})", "<#$1>");

        result = result.replaceAll("(?i)&0", "<black>");
        result = result.replaceAll("(?i)&1", "<dark_blue>");
        result = result.replaceAll("(?i)&2", "<dark_green>");
        result = result.replaceAll("(?i)&3", "<dark_aqua>");
        result = result.replaceAll("(?i)&4", "<dark_red>");
        result = result.replaceAll("(?i)&5", "<dark_purple>");
        result = result.replaceAll("(?i)&6", "<gold>");
        result = result.replaceAll("(?i)&7", "<gray>");
        result = result.replaceAll("(?i)&8", "<dark_gray>");
        result = result.replaceAll("(?i)&9", "<blue>");
        result = result.replaceAll("(?i)&a", "<green>");
        result = result.replaceAll("(?i)&b", "<aqua>");
        result = result.replaceAll("(?i)&c", "<red>");
        result = result.replaceAll("(?i)&d", "<light_purple>");
        result = result.replaceAll("(?i)&e", "<yellow>");
        result = result.replaceAll("(?i)&f", "<white>");
        result = result.replaceAll("(?i)&k", "<obfuscated>");
        result = result.replaceAll("(?i)&l", "<b>");
        result = result.replaceAll("(?i)&m", "<st>");
        result = result.replaceAll("(?i)&n", "<u>");
        result = result.replaceAll("(?i)&o", "<i>");
        result = result.replaceAll("(?i)&r", "<reset>");

        return MiniMessage.miniMessage().deserialize(result);
    }


    public String translateLegacy(String message) {
        if (message == null || message.isEmpty()) return "";


        return LegacyComponentSerializer.builder()
                .character('§')
                .hexColors()
                .useUnusualXRepeatedCharacterHexFormat()
                .build()
                .serialize(translateColors(message));
    }

    public String getPrefix() {

        return messagesConfig.getString("prefix", "");
    }

    public void sendMessageFromConfig(Player player, String path) {
        if (player == null || !player.isOnline()) return;
        String rawMessage = messagesConfig.getString(path);
        if (rawMessage != null) {
            // Používá novou metodu translateColors vracející Component
            player.sendMessage(translateColors(getPrefix() + rawMessage));
        }
    }

    public void sendActionBarFromConfig(Player player, String path) {
        if (player == null || !player.isOnline()) return;
        String rawMessage = messagesConfig.getString(path);
        if (rawMessage != null) {
            // Odeslání action baru jako Component
            player.sendActionBar(translateColors(getPrefix() + rawMessage));
        }
    }

    public void sendMessage(Player player, String message) {
        if (message == null) return;
        // sendMessage nyní přijímá Component z translateColors
        player.sendMessage(translateColors(message));
    }

    public void sendActionBar(Player player, String message) {
        if (message == null) return;
        // sendActionBar nyní přijímá Component z translateColors
        player.sendActionBar(translateColors(message));
    }

    public void sendMessage(CommandSender sender, String message) {
        if (message == null) return;
        // CommandSender na Paperu zvládne Component
        sender.sendMessage(translateColors(message));
    }

    public void broadcastMessage(String message) {
        if (message == null) return;
        // Bukkit.broadcast odesílá Component všem hráčům
        Bukkit.broadcast(translateColors(message));
    }

    public void sendMessageFromConfig(Player player, String path, Map<String, String> placeholders) {
        if (player == null || !player.isOnline()) return;
        String message = messagesConfig.getString(path);
        if (message != null) {
            message = replacePlaceholdersRaw(getPrefix() + message, placeholders);
            // Odeslání zprávy s prefixem a placeholdery jako Component
            player.sendMessage(translateColors(message));
        }
    }

    public void sendActionBarFromConfig(Player player, String path, Map<String, String> placeholders) {
        if (player == null || !player.isOnline()) return;
        String message = messagesConfig.getString(path);
        if (message != null) {
            message = replacePlaceholdersRaw(getPrefix() + message, placeholders);
            // Odeslání action baru jako Component
            player.sendActionBar(translateColors(message));
        }
    }

    // Pomocná metoda pro nahrazení placeholderů v surovém Stringu
    private String replacePlaceholdersRaw(String message, Map<String, String> placeholders) {
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("%" + entry.getKey() + "%", entry.getValue());
            }
        }
        return message;
    }

    public String createStringFromList(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) sb.append(" ");
        }
        // Vrací String s § kódy, protože metoda vrací typ String
        return translateLegacy(sb.toString());
    }

    public String getMessageString(String key, String def) {
        String message = messagesConfig.getString(key);
        // Vrací legacy String s § pro případy, kde je String vyžadován
        return (message != null) ? translateLegacy(message) : translateLegacy(def);
    }

    public String getMessage(String key) {
        String message = messagesConfig.getString(key);
        if (message == null) return null;
        // Vrací legacy String pro zpětnou kompatibilitu tvých vnitřních metod
        return translateLegacy(getPrefix() + message);
    }

    public String replacePlaceholders(String message, Map<String, String> placeholders) {
        if (message == null) return null;
        String replaced = replacePlaceholdersRaw(message, placeholders);
        // Vrací String s § kódy
        return translateLegacy(replaced);
    }
    public Component replacePlaceholdersAndColors(String message, Map<String, String> placeholders) {
        if (message == null) return null;
        String replaced = replacePlaceholdersRaw(message, placeholders);
        // Vrací String s § kódy
        return translateColors(replaced);
    }

    public List<String> translateLore(List<String> configLore) {
        List<String> lore = new ArrayList<>();
        if (configLore != null) {
            for (String line : configLore) {
                // Item lore vyžaduje String (§), proto translateLegacy
                lore.add(translateLegacy(line));
            }
        }
        return lore;
    }

    public List<String> replacePlaceholdersInLore(List<String> configLore, Map<String, String> map) {
        List<String> lore = new ArrayList<>();
        if (configLore != null) {
            for (String line : configLore) {
                // Placeholder nahrazení a následný převod na legacy String
                lore.add(translateLegacy(replacePlaceholdersRaw(line, map)));
            }
        }
        return lore;
    }

    public void removeColors(String message) {
        // Tato metoda byla v tvém kódu String, ale MiniMessage má vlastní stripování
        // Pokud ji nepotřebuješ pro specifický účel, MiniMessage.miniMessage().stripTags(msg) je lepší
    }

    public void loadMessagesConfig() {
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public void reloadMessages() {
        if (!messagesFile.exists()) {
            try {
                messagesFile.getParentFile().mkdirs();
                messagesFile.createNewFile();
                loadMessagesConfig();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            loadMessagesConfig();
        }
    }
}
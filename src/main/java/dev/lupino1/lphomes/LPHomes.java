package dev.lupino1.lphomes;

import dev.lupino1.lphomes.commands.DelHomeCommand;
import dev.lupino1.lphomes.commands.HomeCommand;
import dev.lupino1.lphomes.commands.HomesCommand;
import dev.lupino1.lphomes.commands.SetHomeCommand;
import dev.lupino1.lphomes.configs.ConfirmGuiConfig;
import dev.lupino1.lphomes.configs.GuiConfig;
import dev.lupino1.lphomes.folia.FoliaManager;
import dev.lupino1.lphomes.listeners.PlayerJoinListener;
import dev.lupino1.lphomes.listeners.PlayerLeaveListener;
import dev.lupino1.lphomes.managers.DatabaseManager;
import dev.lupino1.lphomes.managers.HomesManager;
import dev.lupino1.lphomes.managers.MenuManager;
import dev.lupino1.lphomes.managers.MessageManager;
import dev.lupino1.lphomes.tabcompleters.DelHomeCompleter;
import dev.lupino1.lphomes.tabcompleters.HomeCompleter;
import dev.lupino1.lphomes.tabcompleters.HomesCompleter;
import dev.lupino1.lphomes.tabcompleters.SetHomeCompleter;
import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.yaml.bukkit.YamlBukkitConfigurer;
import eu.okaeri.configs.yaml.bukkit.serdes.SerdesBukkit;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class LPHomes extends JavaPlugin {

    private HomesManager homesManager;
    private DatabaseManager databaseManager;
    @Getter
    private MessageManager messageManager;
    @Getter
    private MenuManager menuManager;
    @Getter
    private GuiConfig guiConfig;
    @Getter
    private ConfirmGuiConfig deleteConfirmConfig;

    @Override
    public void onEnable() {
        this.messageManager = new MessageManager(this);
        this.databaseManager = new DatabaseManager(this);
        this.homesManager = new HomesManager(this,databaseManager);
        this.menuManager = new MenuManager(messageManager,homesManager,this);
        FoliaManager.register(this);
        saveDefaultConfig();
        loadConfigs();

        getServer().getPluginManager().registerEvents(new PlayerLeaveListener(homesManager),this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(homesManager),this);

        getCommand("lphomes").setExecutor(new HomesCommand(this,homesManager));
        getCommand("home").setExecutor(new HomeCommand(this,homesManager));
        getCommand("sethome").setExecutor(new SetHomeCommand(this,homesManager));
        getCommand("delhome").setExecutor(new DelHomeCommand(this,homesManager));

        getCommand("lphomes").setTabCompleter(new HomesCompleter());
        getCommand("home").setTabCompleter(new HomeCompleter(homesManager));
        getCommand("sethome").setTabCompleter(new SetHomeCompleter());
        getCommand("delhome").setTabCompleter(new DelHomeCompleter(homesManager));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        databaseManager.close();
    }

    public void loadConfigs() {
        this.guiConfig = ConfigManager.create(GuiConfig.class, (it) -> {
            it.withConfigurer(new YamlBukkitConfigurer());
            it.withBindFile(new File(getDataFolder(), "gui/homes.yml"));
            it.withSerdesPack(new SerdesBukkit());
            it.saveDefaults();
            it.load(true);
        });


        this.deleteConfirmConfig = ConfigManager.create(ConfirmGuiConfig.class, (it) -> {
            it.withConfigurer(new YamlBukkitConfigurer());
            it.withBindFile(new File(getDataFolder(), "gui/del-confirm.yml"));
            it.withSerdesPack(new SerdesBukkit());
            it.saveDefaults();
            it.load(true);
        });
    }

    public void reloadGuiConfigs() {
        if (this.guiConfig != null) {
            this.guiConfig.load();
        }
        if (this.deleteConfirmConfig != null) {
            this.deleteConfirmConfig.load();
        }
    }

    public static LPHomes getInstance() {
        return getPlugin(LPHomes.class);
    }
}

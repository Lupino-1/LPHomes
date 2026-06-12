package dev.rajce.ketchupHomes;

import dev.rajce.ketchupHomes.commands.DelHomeCommand;
import dev.rajce.ketchupHomes.commands.HomeCommand;
import dev.rajce.ketchupHomes.commands.HomesCommand;
import dev.rajce.ketchupHomes.commands.SetHomeCommand;
import dev.rajce.ketchupHomes.configs.ConfirmGuiConfig;
import dev.rajce.ketchupHomes.configs.GuiConfig;
import dev.rajce.ketchupHomes.folia.FoliaManager;
import dev.rajce.ketchupHomes.listeners.PlayerJoinListener;
import dev.rajce.ketchupHomes.listeners.PlayerLeaveListener;
import dev.rajce.ketchupHomes.managers.DatabaseManager;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MenuManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import dev.rajce.ketchupHomes.tabcompleters.DelHomeCompleter;
import dev.rajce.ketchupHomes.tabcompleters.HomeCompleter;
import dev.rajce.ketchupHomes.tabcompleters.HomesCompleter;
import dev.rajce.ketchupHomes.tabcompleters.SetHomeCompleter;
import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.yaml.bukkit.YamlBukkitConfigurer;
import eu.okaeri.configs.yaml.bukkit.serdes.SerdesBukkit;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class KetchupHomes extends JavaPlugin {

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

        getCommand("ketchuphomes").setExecutor(new HomesCommand(this,homesManager));
        getCommand("home").setExecutor(new HomeCommand(this,homesManager));
        getCommand("sethome").setExecutor(new SetHomeCommand(this,homesManager));
        getCommand("delhome").setExecutor(new DelHomeCommand(this,homesManager));

        getCommand("ketchuphomes").setTabCompleter(new HomesCompleter());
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

    public static KetchupHomes getInstance(){
        return getInstance();
    }
}

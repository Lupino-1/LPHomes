package dev.rajce.ketchupHomes;

import dev.rajce.ketchupHomes.commands.DelHomeCommand;
import dev.rajce.ketchupHomes.commands.HomeCommand;
import dev.rajce.ketchupHomes.commands.HomesCommand;
import dev.rajce.ketchupHomes.commands.SetHomeCommand;
import dev.rajce.ketchupHomes.listeners.PlayerJoinListener;
import dev.rajce.ketchupHomes.listeners.PlayerLeaveListener;
import dev.rajce.ketchupHomes.managers.DatabaseManager;
import dev.rajce.ketchupHomes.managers.HomesManager;
import dev.rajce.ketchupHomes.managers.MessageManager;
import dev.rajce.ketchupHomes.models.Home;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class KetchupHomes extends JavaPlugin {

    private HomesManager homesManager;
    private DatabaseManager databaseManager;
    @Getter
    private MessageManager messageManager;


    @Override
    public void onEnable() {
        // Plugin startup logic
        this.messageManager = new MessageManager(this);
        this.databaseManager = new DatabaseManager(this);
        this.homesManager = new HomesManager(this,databaseManager);

        getServer().getPluginManager().registerEvents(new PlayerLeaveListener(homesManager),this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(homesManager),this);

        getCommand("ketchuphomes").setExecutor(new HomesCommand(this,homesManager));
        getCommand("home").setExecutor(new HomeCommand(this,homesManager));
        getCommand("sethome").setExecutor(new SetHomeCommand(this,homesManager));
        getCommand("delhome").setExecutor(new DelHomeCommand(this,homesManager));



    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        databaseManager.close();
    }

    public static KetchupHomes getInstance(){
        return getInstance();
    }
}

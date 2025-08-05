package dev.war.fetchwars;

import dev.war.fetchwars.commands.FetchWarsCommand;
import dev.war.fetchwars.commands.subcommands.gui.SetupListener;
import dev.war.fetchwars.config.ConfigManager;
import dev.war.fetchwars.game.GameManager;
import dev.war.fetchwars.game.Team;
import dev.war.fetchwars.listeners.GameListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class FetchWars extends JavaPlugin {
    private static FetchWars instance;
    private ConfigManager configManager;
    private FetchWarsCommand fetchWarsCommand;
    private Team teamManager;
    private GameManager game;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        instance = this;

        configManager = new ConfigManager(this);
        teamManager = new Team();
        fetchWarsCommand = new FetchWarsCommand(this);

        getServer().getPluginManager().registerEvents(new SetupListener(this), this);
        getServer().getPluginManager().registerEvents(new GameListener(this), this);

        getLogger().info("Fetch Wars iniciado.");
    }

    @Override
    public void onDisable() {
        if (game != null) {
            game.stopGame();
        }
    }

    public static FetchWars getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public Team getTeamManager() {
        return teamManager;
    }

    public GameManager getGame() {
        return game;
    }

    public void setGame(GameManager game) {
        this.game = game;
    }
}

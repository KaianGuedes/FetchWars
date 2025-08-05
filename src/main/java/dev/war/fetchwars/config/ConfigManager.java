package dev.war.fetchwars.config;

import dev.war.fetchwars.FetchWars;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class ConfigManager {

    private final FetchWars plugin;
    private FileConfiguration config;

    public ConfigManager(FetchWars plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    // --------------------
    // Items
    // --------------------
    public List<String> getItemList() {
        return config.getStringList("items");
    }

    public void setItemList(List<String> items) {
        config.set("items", items);
        plugin.saveConfig();
    }

    // --------------------
    // World Border Size
    // --------------------
    public int getWorldBorderSize() {
        return config.getInt("area.world_border_size", 500);
    }

    public void setWorldBorderSize(int size) {
        config.set("area.world_border_size", size);
        plugin.saveConfig();
    }

    // --------------------
    // New Area Radius
    // --------------------
    public int getNewAreaRadius() {
        return config.getInt("area.new_area_radius", 1000);
    }

    public void setNewAreaRadius(int radius) {
        config.set("area.new_area_radius", radius);
        plugin.saveConfig();
    }

    // --------------------
    // NPC Name
    // --------------------
    public String getNPCName() {
        return config.getString("npc.name", "&aDesafiante");
    }

    public void setNPCName(String name) {
        config.set("npc.name", name);
        plugin.saveConfig();
    }

    // --------------------
    // Game Mode
    // --------------------
    public Mode getMode() {
        String modeString = config.getString("game.mode", "BEST_OF");
        return Mode.fromString(modeString);
    }

    public void setMode(Mode mode) {
        config.set("game.mode", mode.name());
        plugin.saveConfig();
    }

    // --------------------
    // Best Of Amount
    // --------------------
    public int getBestOfAmount() {
        return config.getInt("game.best_of_amount", 3);
    }

    public void setBestOfAmount(int amount) {
        config.set("game.best_of_amount", amount);
        plugin.saveConfig();
    }

    // --------------------
    // Rounds Amount
    // --------------------
    public int getRoundsAmount() {
        return config.getInt("game.rounds_amount", 5);
    }

    public void setRoundsAmount(int amount) {
        config.set("game.rounds_amount", amount);
        plugin.saveConfig();
    }

    // --------------------
    // Damage Enabled
    // --------------------
    public boolean isDamageEnabled() {
        return config.getBoolean("game.damage_enabled", false);
    }

    public void setDamageEnabled(boolean enabled) {
        config.set("game.damage_enabled", enabled);
        plugin.saveConfig();
    }

    // --------------------
    // StartDelay
    // --------------------
    public int getStartDelay() {
        return config.getInt("game.start_delay", 10);
    }

    public void setStartDelay(int delay) {
        config.set("game.start_delay", delay);
        plugin.saveConfig();
    }

    // --------------------
    // Intermission
    // --------------------
    public int getIntermissionTime() {
        return config.getInt("game.intermission_time", 10);
    }

    public void setIntermissionTime(int time) {
        config.set("game.intermission_time", time);
        plugin.saveConfig();
    }
}

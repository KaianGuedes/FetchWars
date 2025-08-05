package dev.war.fetchwars.utils;

import com.google.gson.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.NamespacedKey;

import java.util.*;

public class PlayerDataPDC {

    private static final Gson gson = new GsonBuilder().create();

    private final PersistentDataContainer pdc;
    private final NamespacedKey dataKey;

    public PlayerDataPDC(Player player, Plugin plugin) {
        this.pdc = player.getPersistentDataContainer();
        this.dataKey = new NamespacedKey(plugin, "player_data_all");
    }

    private static class PlayerData {
        String worldName;
        double x, y, z;
        float yaw, pitch;

        int health;
        int foodLevel;
        float saturation;
        int level;
        float exp;

        List<Map<String, Object>> inventory;

        PlayerData(Player p) {
            Location loc = p.getLocation();
            this.worldName = loc.getWorld().getName();
            this.x = loc.getX();
            this.y = loc.getY();
            this.z = loc.getZ();
            this.yaw = loc.getYaw();
            this.pitch = loc.getPitch();

            this.health = (int) Math.ceil(p.getHealth());
            this.foodLevel = p.getFoodLevel();
            this.saturation = p.getSaturation();
            this.level = p.getLevel();
            this.exp = p.getExp();

            ItemStack[] contents = p.getInventory().getContents();
            this.inventory = new ArrayList<>();
            for (ItemStack item : contents) {
                this.inventory.add(item == null ? null : item.serialize());
            }
        }
    }

    public void saveAll(Player player) {
        PlayerData data = new PlayerData(player);
        String json = gson.toJson(data);
        pdc.set(dataKey, PersistentDataType.STRING, json);
    }

    public boolean loadAll(Player player) {
        if (!pdc.has(dataKey, PersistentDataType.STRING)) return false;
        String json = pdc.get(dataKey, PersistentDataType.STRING);

        try {
            PlayerData data = gson.fromJson(json, PlayerData.class);

            var world = Bukkit.getWorld(data.worldName);
            if (world == null) return false;
            Location loc = new Location(world, data.x, data.y, data.z, data.yaw, data.pitch);
            player.teleport(loc);

            player.setHealth(data.health);

            player.setFoodLevel(data.foodLevel);
            player.setSaturation(data.saturation);

            player.setLevel(data.level);
            player.setExp(data.exp);

            ItemStack[] contents = new ItemStack[data.inventory.size()];
            for (int i = 0; i < data.inventory.size(); i++) {
                Map<String, Object> map = data.inventory.get(i);
                if (map == null) {
                    contents[i] = null;
                } else {
                    contents[i] = ItemStack.deserialize(map);
                }
            }
            player.getInventory().setContents(contents);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void removeAll() {
        pdc.remove(dataKey);
    }
}

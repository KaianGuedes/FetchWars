package dev.war.fetchwars.game;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class NPC {
    private final Villager villager;
    private final NamespacedKey npcKey;

    public NPC(Plugin plugin, Location location, String name, String id) {
        this.npcKey = new NamespacedKey(plugin, "npc");

        this.villager = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER);
        villager.customName(Component.text(name));
        villager.setCustomNameVisible(true);
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setCollidable(false);
        villager.setSilent(true);
        villager.setGravity(false);

        villager.getPersistentDataContainer().set(npcKey, PersistentDataType.STRING, id);
    }

    public Villager getEntity() {
        return villager;
    }

    public void remove() {
        villager.remove();
    }

    public boolean isThis(Entity entity) {
        if (entity == null) return false;
        var container = entity.getPersistentDataContainer();
        String entityId = container.get(npcKey, PersistentDataType.STRING);
        return entityId != null && entityId.equals(getId());
    }

    public String getId() {
        return villager.getPersistentDataContainer().get(npcKey, PersistentDataType.STRING);
    }
}

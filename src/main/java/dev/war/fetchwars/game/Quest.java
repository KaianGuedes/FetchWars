package dev.war.fetchwars.game;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.config.ConfigManager;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Quest {

    private final ConfigManager configManager;
    private final Random random = new Random();
    private final List<Material> remainingItems = new ArrayList<>();

    public Quest(FetchWars plugin) {
        this.configManager = plugin.getConfigManager();
        refillItemPool();
    }

    public Material getRandomItem() {
        if (remainingItems.isEmpty()) {
            refillItemPool();
        }

        return remainingItems.remove(random.nextInt(remainingItems.size()));
    }

    private void refillItemPool() {
        List<String> items = configManager.getItemList();
        remainingItems.clear();

        if (items.isEmpty()) {
            throw new IllegalStateException("A lista de itens no config.yml está vazia.");
        }

        for (String itemName : items) {
            Material material = Material.matchMaterial(itemName.toUpperCase());

            if (material != null) {
                remainingItems.add(material);
            } else {
                FetchWars.getInstance().getLogger().info("Item inválido no config.yml: " + itemName);
            }
        }

        if (remainingItems.isEmpty()) {
            throw new IllegalStateException("Nenhum item válido foi encontrado no config.yml. Verifique a configuração.");
        }
    }

    public void resetPool() {
        refillItemPool();
    }

    public List<Material> getRemainingItems() {
        return new ArrayList<>(remainingItems);
    }
}

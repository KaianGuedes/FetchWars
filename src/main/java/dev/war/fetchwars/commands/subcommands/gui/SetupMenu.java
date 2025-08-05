package dev.war.fetchwars.commands.subcommands.gui;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.config.ConfigManager;
import dev.war.fetchwars.config.Mode;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class SetupMenu {

    private final ConfigManager configManager;

    public SetupMenu(FetchWars plugin) {
        this.configManager = plugin.getConfigManager();
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(
                new SetupInventoryHolder(),
                InventoryType.CHEST,
                Component.text("Setup da Partida").color(NamedTextColor.DARK_GRAY).decorate(TextDecoration.BOLD)
        );

        updateInventory(inv);
        player.openInventory(inv);
    }

    private void updateInventory(Inventory inv) {
        inv.setItem(9, createItem(Material.IRON_SWORD, "§aDano",
                "§7Ativar/Desativar dano",
                "§fStatus: " + (configManager.isDamageEnabled() ? "§aAtivado" : "§cDesativado")
        ));

        inv.setItem(10, createItem(Material.PAPER, "§aRounds Amount",
                "§7Quantidade de rounds",
                "§fValor atual: §a" + configManager.getRoundsAmount()
        ));

        inv.setItem(11, createItem(Material.EMERALD, "§aPoints to Win",
                "§7Pontos necessários para vencer",
                "§fValor atual: §a" + configManager.getBestOfAmount()
        ));

        inv.setItem(12, createItem(Material.NETHER_STAR, "§aGame Mode",
                "§7Alternar entre BEST_OF e ROUNDS",
                "§fModo atual: §a" + configManager.getMode().name()
        ));

        inv.setItem(14, createItem(Material.BARRIER, "§aWorld Border Size",
                "§7Tamanho da borda",
                "§fValor atual: §a" + configManager.getWorldBorderSize()
        ));

        inv.setItem(15, createItem(Material.GRASS_BLOCK, "§aNew Area Radius",
                "§7Distância entre novas áreas",
                "§fValor atual: §a" + configManager.getNewAreaRadius()
        ));

        inv.setItem(16, createItem(Material.CLOCK, "§aStart Delay",
                "§7Delay antes de começar (segundos)",
                "§fValor atual: §a" + configManager.getStartDelay()
        ));

        inv.setItem(17, createItem(Material.SUNFLOWER, "§aIntermission Time",
                "§7Tempo entre rounds (segundos)",
                "§fValor atual: §a" + configManager.getIntermissionTime()
        ));

        inv.setItem(22, createItem(Material.LIME_CONCRETE, "§a§lOK",
                "§7Salvar alterações"
        ));
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(name));
        meta.lore(Arrays.stream(lore)
                .map(s -> LegacyComponentSerializer.legacySection().deserialize(s))
                .toList()
        );

        item.setItemMeta(meta);
        return item;
    }

    public void handleClick(InventoryClickEvent e) {
        if (e.getCurrentItem() == null || e.getCurrentItem().getType() == Material.AIR) return;

        Player player = (Player) e.getWhoClicked();
        Inventory inv = e.getInventory();
        ItemStack clicked = e.getCurrentItem();

        switch (clicked.getType()) {
            case IRON_SWORD -> configManager.setDamageEnabled(!configManager.isDamageEnabled());

            case PAPER -> {
                NumberInputMenu.open(player, "Rounds Amount", configManager.getRoundsAmount(),
                        (value) -> {
                            configManager.setRoundsAmount(value);
                            open(player);
                        });
                return;
            }

            case EMERALD -> {
                NumberInputMenu.open(player, "Points to Win", configManager.getBestOfAmount(),
                        (value) -> {
                            configManager.setBestOfAmount(value);
                            open(player);
                        });
                return;
            }

            case NETHER_STAR -> {
                configManager.setMode(configManager.getMode() == Mode.BEST_OF ? Mode.ROUNDS : Mode.BEST_OF);
            }

            case BARRIER -> {
                NumberInputMenu.open(player, "World Border Size", configManager.getWorldBorderSize(),
                        (value) -> {
                            configManager.setWorldBorderSize(value);
                            open(player);
                        });
                return;
            }

            case GRASS_BLOCK -> {
                NumberInputMenu.open(player, "New Area Radius", configManager.getNewAreaRadius(),
                        (value) -> {
                            configManager.setNewAreaRadius(value);
                            open(player);
                        });
                return;
            }

            case CLOCK -> {
                NumberInputMenu.open(player, "Start Delay (seconds)", configManager.getStartDelay(),
                        (value) -> {
                            configManager.setStartDelay(value);
                            open(player);
                        });
                return;
            }

            case SUNFLOWER -> {
                NumberInputMenu.open(player, "Intermission Time (seconds)", configManager.getIntermissionTime(),
                        (value) -> {
                            configManager.setIntermissionTime(value);
                            open(player);
                        });
                return;
            }

            case LIME_CONCRETE -> {
                player.closeInventory();
                return;
            }
        }

        updateInventory(inv);
    }
}

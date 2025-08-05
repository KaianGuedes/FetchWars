package dev.war.fetchwars.commands.subcommands.gui;

import dev.war.fetchwars.FetchWars;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.function.Consumer;

public class NumberInputMenu {

    private static final NamespacedKey KEY = new NamespacedKey("fetchwars", "number_input_value");

    public static void open(Player player, String title, int current, Consumer<Integer> callback) {
        Inventory inv = Bukkit.createInventory(
                new NumberInputInventoryHolder(title, current, callback),
                InventoryType.CHEST,
                Component.text(title + ": " + current)
                        .color(NamedTextColor.DARK_GRAY)
                        .decorate(TextDecoration.BOLD)
        );

        inv.setItem(10, createButton(Material.RED_STAINED_GLASS_PANE, "§c-100", -100));
        inv.setItem(11, createButton(Material.RED_STAINED_GLASS_PANE, "§c-10", -10));
        inv.setItem(12, createButton(Material.RED_STAINED_GLASS_PANE, "§c-1", -1));

        inv.setItem(14, createButton(Material.LIME_STAINED_GLASS_PANE, "§a+1", 1));
        inv.setItem(15, createButton(Material.LIME_STAINED_GLASS_PANE, "§a+10", 10));
        inv.setItem(16, createButton(Material.LIME_STAINED_GLASS_PANE, "§a+100", 100));

        inv.setItem(22, createButton(Material.LIME_WOOL, "§aConfirmar", 0));

        player.openInventory(inv);
    }

    private static ItemStack createButton(Material material, String name, int value) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(name));

        meta.lore(List.of(
                Component.text("Clique para ajustar")
                        .color(NamedTextColor.GRAY)
        ));

        meta.getPersistentDataContainer().set(KEY, PersistentDataType.INTEGER, value);

        item.setItemMeta(meta);
        return item;
    }

    public static void handleClick(InventoryClickEvent e, FetchWars instance) {
        if (!(e.getInventory().getHolder() instanceof NumberInputInventoryHolder holder)) return;

        Player player = (Player) e.getWhoClicked();
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        ItemMeta meta = clicked.getItemMeta();
        if (meta == null) return;

        Integer value = meta.getPersistentDataContainer().get(KEY, PersistentDataType.INTEGER);
        if (value == null) return;

        int current = holder.current();
        Consumer<Integer> callback = holder.callback();

        if (clicked.getType() == Material.LIME_WOOL) {
            int finalValue = Math.max(1, current);
            callback.accept(finalValue);
            new SetupMenu(instance).open(player);
            player.sendMessage("§aValor definido para: §f" + finalValue);
            return;
        }

        current += value;
        current = Math.max(1, current);

        open(player, holder.title(), current, callback);
    }
}

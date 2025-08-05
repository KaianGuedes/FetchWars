package dev.war.fetchwars.commands.subcommands.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public record NumberInputInventoryHolder(String title, int current,
                                         Consumer<Integer> callback) implements InventoryHolder {

    @Override
    public @NotNull Inventory getInventory() {
        return null;
    }
}

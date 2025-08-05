package dev.war.fetchwars.commands.subcommands.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public record SetupInventoryHolder() implements InventoryHolder {

    @Override
    public @NotNull Inventory getInventory() {
        return null;
    }
}

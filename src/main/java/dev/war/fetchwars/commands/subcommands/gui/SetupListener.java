package dev.war.fetchwars.commands.subcommands.gui;

import dev.war.fetchwars.FetchWars;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class SetupListener implements Listener {

    private final FetchWars plugin;

    public SetupListener(FetchWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (e.getInventory().getHolder() instanceof SetupInventoryHolder) {
            e.setResult(Event.Result.DENY);
            new SetupMenu(plugin).handleClick(e);
            return;
        }

        if (e.getInventory().getHolder() instanceof NumberInputInventoryHolder) {
            e.setResult(Event.Result.DENY);
            NumberInputMenu.handleClick(e, plugin);
        }
    }
}

package dev.war.fetchwars.commands.subcommands;

import dev.war.fetchwars.FetchWars;
import org.bukkit.command.CommandSender;

public class ReloadConfigCommand implements SubCommand {

    private final FetchWars plugin;

    public ReloadConfigCommand(FetchWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        plugin.getConfigManager().reloadConfig();
        sender.sendMessage("§aConfigurações recarregadas.");
        return true;
    }
}

package dev.war.fetchwars.commands.subcommands;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.commands.subcommands.gui.SetupMenu;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetupCommand implements SubCommand {

    private final FetchWars plugin;

    public SetupCommand(FetchWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cApenas jogadores podem usar este comando.");
            return true;
        }

        new SetupMenu(plugin).open(player);
        return true;
    }
}

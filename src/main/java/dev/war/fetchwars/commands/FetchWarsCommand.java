package dev.war.fetchwars.commands;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.commands.subcommands.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.HashMap;
import java.util.Map;

public class FetchWarsCommand implements CommandExecutor {

    private final Map<String, SubCommand> subCommands = new HashMap<>();

    public FetchWarsCommand(FetchWars plugin) {
        subCommands.put("quest", new QuestCommand(plugin));
        subCommands.put("reloadconfig", new ReloadConfigCommand(plugin));
        subCommands.put("team", new TeamCommand(plugin));
        subCommands.put("setup", new SetupCommand(plugin));
        subCommands.put("start", new StartCommand(plugin));
        subCommands.put("stop", new StopCommand(plugin));

        plugin.getCommand("fw").setExecutor(this);
        plugin.getCommand("fw").setTabCompleter(new FetchWarsTabCompleter(subCommands));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§a§lFetch Wars §7- Comandos:");
            sender.sendMessage(" §a/fw quest <list|add|remove>");
            sender.sendMessage(" §a/fw reloadconfig");
            sender.sendMessage(" §a/fw team <create|delete|add|remove|list>");
            sender.sendMessage(" §a/fw <setup|start|stop>");
            return true;
        }

        SubCommand sub = subCommands.get(args[0].toLowerCase());
        if (sub != null) {
            return sub.execute(sender, args);
        }

        sender.sendMessage("§cComando desconhecido.");
        return true;
    }
}

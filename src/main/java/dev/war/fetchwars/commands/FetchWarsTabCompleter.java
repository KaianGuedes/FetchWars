package dev.war.fetchwars.commands;

import dev.war.fetchwars.commands.subcommands.SubCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.*;
import java.util.stream.Collectors;

public class FetchWarsTabCompleter implements TabCompleter {

    private final Map<String, SubCommand> subCommands;

    public FetchWarsTabCompleter(Map<String, SubCommand> subCommands) {
        this.subCommands = subCommands;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {

        if (args.length == 1) {
            return partial(args[0], subCommands.keySet());
        }

        if (args.length >= 2) {
            String sub = args[0].toLowerCase();

            if (sub.equals("quest")) {
                return switch (args.length) {
                    case 2 -> partial(args[1], List.of("list", "add", "remove"));
                    case 3 -> {
                        if (args[1].equalsIgnoreCase("add")) {
                            yield Arrays.stream(org.bukkit.Material.values())
                                    .map(Enum::name)
                                    .filter(s -> s.startsWith(args[2].toUpperCase()))
                                    .collect(Collectors.toList());
                        } else if (args[1].equalsIgnoreCase("remove")) {
                            yield Collections.emptyList();
                        }
                        yield Collections.emptyList();
                    }
                    default -> Collections.emptyList();
                };
            }
        }

        return Collections.emptyList();
    }

    private List<String> partial(String input, Collection<String> options) {
        String lower = input.toLowerCase();
        return options.stream().filter(opt -> opt.toLowerCase().startsWith(lower)).collect(Collectors.toList());
    }
}

package dev.war.fetchwars.commands.subcommands;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.config.ConfigManager;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;

import java.util.*;

public class QuestCommand implements SubCommand {

    private final ConfigManager configManager;

    public QuestCommand(FetchWars plugin) {
        this.configManager = plugin.getConfigManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUso correto: /fw quest <list|add|remove>");
            return true;
        }

        String sub = args[1].toLowerCase(Locale.ROOT);

        switch (sub) {
            case "list" -> {
                if (!sender.isOp()) {
                    sender.sendMessage("§cApenas operadores podem usar.");
                    return true;
                }

                List<String> items = configManager.getItemList();
                List<String> validItems = new ArrayList<>();
                List<String> invalidItems = new ArrayList<>();

                for (String item : items) {
                    if (Material.matchMaterial(item) != null) {
                        validItems.add(item);
                    } else {
                        invalidItems.add(item);
                    }
                }

                sender.sendMessage("§a§lItens disponíveis para quests:");

                if (validItems.isEmpty()) {
                    sender.sendMessage(" §eNenhum item válido configurado.");
                } else {
                    sender.sendMessage(" §aItens válidos:");
                    for (int i = 0; i < validItems.size(); i++) {
                        sender.sendMessage("  §7" + (i + 1) + ". §f" + validItems.get(i));
                    }
                }

                if (!invalidItems.isEmpty()) {
                    sender.sendMessage(" §cItens inválidos encontrados na configuração:");
                    for (int i = 0; i < invalidItems.size(); i++) {
                        sender.sendMessage("  §7" + (i + 1) + ". §f" + invalidItems.get(i));
                    }
                }

                return true;
            }


            case "add" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUso: /fw quest add <item>");
                    return true;
                }

                String item = args[2].toUpperCase();
                Material material = Material.matchMaterial(item);

                if (material == null) {
                    sender.sendMessage("§cItem inválido.");
                    return true;
                }

                List<String> items = configManager.getItemList();
                if (items.contains(material.name())) {
                    sender.sendMessage("§eO item já está na lista.");
                    return true;
                }

                items.add(material.name());
                configManager.setItemList(items);
                sender.sendMessage("§aItem §f" + material.name() + " §aadicionado.");
                return true;
            }

            case "remove" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUso: /fw quest remove <item>");
                    return true;
                }

                String item = args[2].toUpperCase();
                List<String> items = configManager.getItemList();

                if (!items.contains(item)) {
                    sender.sendMessage("§cItem não encontrado na lista.");
                    return true;
                }

                items.remove(item);
                configManager.setItemList(items);
                sender.sendMessage("§aItem §f" + item + " §aremovido.");
                return true;
            }

            default -> {
                sender.sendMessage("§cUso correto: /fw quest <list|add|remove>");
                return true;
            }
        }
    }
}

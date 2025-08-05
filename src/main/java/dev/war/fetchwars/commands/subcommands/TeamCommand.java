package dev.war.fetchwars.commands.subcommands;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.game.Team;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class TeamCommand implements SubCommand {

    private final Team teamManager;

    public TeamCommand(FetchWars plugin) {
        this.teamManager = plugin.getTeamManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendHelp(sender);
            return true;
        }

        String sub = args[1].toLowerCase(Locale.ROOT);

        switch (sub) {
            case "create" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUso: /fw team create <nome>");
                    return true;
                }

                String name = args[2];

                if (teamManager.teamExists(name)) {
                    sender.sendMessage("§cJá existe um time com esse nome.");
                    return true;
                }

                teamManager.createTeam(name);
                sender.sendMessage("§aTime §f" + name + " §acriado com sucesso.");
                return true;
            }

            case "delete" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUso: /fw team delete <nome>");
                    return true;
                }

                String name = args[2];

                if (!teamManager.teamExists(name)) {
                    sender.sendMessage("§cEsse time não existe.");
                    return true;
                }

                teamManager.deleteTeam(name);
                sender.sendMessage("§aTime §f" + name + " §adeletado.");
                return true;
            }

            case "add" -> {
                if (args.length < 4) {
                    sender.sendMessage("§cUso: /fw team add <time> <jogador>");
                    return true;
                }

                String teamName = args[2];
                String playerName = args[3];

                if (!teamManager.teamExists(teamName)) {
                    sender.sendMessage("§cO time não existe.");
                    return true;
                }

                OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
                teamManager.addPlayerToTeam(teamName, target.getUniqueId());
                sender.sendMessage("§aJogador §f" + playerName + " §aadicionado ao time §f" + teamName + "§a.");
                return true;
            }

            case "remove" -> {
                if (args.length < 4) {
                    sender.sendMessage("§cUso: /fw team remove <time> <jogador>");
                    return true;
                }

                String teamName = args[2];
                String playerName = args[3];

                if (!teamManager.teamExists(teamName)) {
                    sender.sendMessage("§cO time não existe.");
                    return true;
                }

                OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
                boolean removed = teamManager.removePlayerFromTeam(teamName, target.getUniqueId());

                if (removed) {
                    sender.sendMessage("§aJogador §f" + playerName + " §aremovido do time §f" + teamName + "§a.");
                } else {
                    sender.sendMessage("§eO jogador não estava no time.");
                }
                return true;
            }

            case "list" -> {
                if (teamManager.getTeams().isEmpty()) {
                    sender.sendMessage("§eNenhum time criado.");
                    return true;
                }

                sender.sendMessage("§a§lTimes cadastrados:");
                teamManager.getTeams().keySet().forEach(team ->
                        sender.sendMessage(" §f" + team + "§7: " + formatMembers(teamManager.getTeamMembers(team)))
                );
                return true;
            }

            default -> {
                sendHelp(sender);
                return true;
            }
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§a§lComandos de Team:");
        sender.sendMessage(" §a/fw team create <nome>");
        sender.sendMessage(" §a/fw team delete <nome>");
        sender.sendMessage(" §a/fw team add <time> <jogador>");
        sender.sendMessage(" §a/fw team remove <time> <jogador>");
        sender.sendMessage(" §a/fw team list");
    }

    private String formatMembers(Set<UUID> members) {
        if (members.isEmpty()) return "§7(nenhum)";
        StringBuilder sb = new StringBuilder();
        for (UUID uuid : members) {
            OfflinePlayer p = Bukkit.getOfflinePlayer(uuid);
            sb.append(p.getName() != null ? p.getName() : "Desconhecido").append(", ");
        }
        return sb.substring(0, sb.length() - 2);
    }
}

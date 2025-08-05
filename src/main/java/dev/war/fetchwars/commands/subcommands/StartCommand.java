package dev.war.fetchwars.commands.subcommands;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.game.GameManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.Set;

public class StartCommand implements SubCommand {

    private final FetchWars plugin;

    public StartCommand(FetchWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (plugin.getGame() != null) {
            sender.sendMessage("§cJá há uma partida em andamento.");
            return true;
        }

        boolean anyEmptyTeam = plugin.getTeamManager().getTeams().values().stream()
                .anyMatch(Set::isEmpty);

        if (anyEmptyTeam) {
            sender.sendMessage("§cTodas as equipes precisam ter pelo menos 1 jogador.");
            return true;
        }

        GameManager gameManager = new GameManager(plugin);
        plugin.setGame(gameManager);

        gameManager.startGame();

        Bukkit.broadcast(Component.text("§a§lFETCH WARS §fO jogo foi iniciado!"));
        return true;
    }
}

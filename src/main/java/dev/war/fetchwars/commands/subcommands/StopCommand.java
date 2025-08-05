package dev.war.fetchwars.commands.subcommands;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.game.GameManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

public class StopCommand implements SubCommand {

    private final FetchWars plugin;

    public StopCommand(FetchWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        GameManager game = plugin.getGame();
        if (game == null) {
            sender.sendMessage("§cNão há nenhuma partida em andamento.");
            return true;
        }
        if (!game.getCurrentRound().isOngoing()) {
            sender.sendMessage("§cVocê só pode parar DURANTE uma rodada (Se parar durante intermissão dá um problemão ainda nao arrumei isso rsrs).");
            return true;
        }
        game.stopGame();
        Bukkit.broadcast(Component.text("§cA partida de Fetch Wars foi cancelada!"));
        return true;
    }
}

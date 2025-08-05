package dev.war.fetchwars.listeners;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.game.GameManager;
import dev.war.fetchwars.game.GameState;
import dev.war.fetchwars.game.NPC;
import dev.war.fetchwars.game.Round;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class GameListener implements Listener {

    private final FetchWars plugin;

    public GameListener(FetchWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNPCInteract(PlayerInteractEntityEvent event) {
        GameManager game = plugin.getGame();
        if (game == null) return;

        Round round = game.getCurrentRound();
        if (round == null || !round.isOngoing()) return;

        Entity clicked = event.getRightClicked();
        NPC npc = round.getNPC();

        if (npc == null) return;
        if (!npc.isThis(clicked)) return;

        Player player = event.getPlayer();

        if (!game.getTeam().isInTeam(player)) return;

        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        Material currentQuest = round.getCurrentQuest();

        if (itemInHand.getType() == currentQuest) {
            player.playSound(event.getRightClicked().getLocation(), Sound.ENTITY_VILLAGER_CELEBRATE, 1.0f, 1.0f);
            player.getInventory().setItemInMainHand(null);
            String team = game.getTeam().getPlayerTeam(player);
            Bukkit.broadcast(Component.text("§aO jogador §b" + player.getName() + " §ado time §b" + team + " §aentregou o item!"));
            round.finishRound(team);
        } else {
            player.sendMessage(Component.text("§cVocê não possui o item necessário na mão!"));
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        GameManager game = plugin.getGame();
        if (game == null) return;

        if (!game.getTeam().isInTeam(player)) return;

        if (!game.getConfig().isDamageEnabled()) {
            event.setDamage(0);
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        GameManager game = plugin.getGame();
        if (game == null) return;

        if (!game.getTeam().isInTeam(event.getPlayer())) return;

        if (game.getGameState() != GameState.IN_ROUND) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        GameManager game = plugin.getGame();
        if (game == null) return;

        if (!game.getTeam().isInTeam(event.getPlayer())) return;

        if (game.getGameState() != GameState.IN_ROUND) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        GameManager game = plugin.getGame();
        if (game == null) return;

        if (!game.getTeam().isInTeam(event.getPlayer())) return;

        game.removePlayerFromGame(event.getPlayer());
    }
}

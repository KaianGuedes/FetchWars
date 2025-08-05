package dev.war.fetchwars.game;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Locale;

public class Round {
    private final GameManager game;

    private final int roundNumber;
    private RoundState state;
    private String winningTeam;
    private final Location center;
    private final Material currentQuest;

    private NPC npc;
    private BukkitRunnable actionBarTask;

    public Round(GameManager gameManager, int roundNumber) {
        this.roundNumber = roundNumber;
        this.state = RoundState.WAITING;
        this.winningTeam = null;
        this.game = gameManager;
        this.currentQuest = game.getQuest().getRandomItem();

        this.center = game.getSpiralPosition().getNextLocation(game.getGameWorld());
    }

    public void startRound() {
        preparePlayers();
        int intermissionTime = game.getConfig().getIntermissionTime();
        new BukkitRunnable() {
            int secondsLeft = intermissionTime;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    Bukkit.broadcast(Component.text("A partida de Fetch Wars começou!"));
                    setup();
                    cancel();
                    return;
                }

                game.getTeam().getOnlinePlayers().forEach(player ->
                        player.sendActionBar(Component.text("§ePróxima rodada em §c" + secondsLeft + " §esegundo(s)"))
                );

                secondsLeft--;
            }
        }.runTaskTimer(game.getPlugin(), 0L, 20L);
    }

    public void announceQuestItem(Material item) {
        String itemName = formatMaterialName(item);
        Bukkit.broadcast(
                Component.text("Quest: Pegue o item ", NamedTextColor.GOLD)
                        .append(Component.text(itemName, NamedTextColor.YELLOW))
        );
    }

    private String formatMaterialName(Material material) {
        String raw = material.name().toLowerCase(Locale.ROOT);
        String[] parts = raw.split("_");
        StringBuilder formatted = new StringBuilder();
        for (String part : parts) {
            formatted.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            formatted.append(part.substring(1));
            formatted.append(" ");
        }
        return formatted.toString().trim();
    }

    public void setup() {
        state = RoundState.ONGOING;
        game.setGameState(GameState.IN_ROUND);

        int size = game.getConfig().getWorldBorderSize();
        if (game.getGameWorld() != null) {
            var border = game.getGameWorld().getWorldBorder();
            border.setCenter(center);
            border.setSize(size);
        }

        this.npc = new NPC(
                game.getPlugin(),
                center,
                game.getConfig().getNPCName(),
                "fetch_npc_" + roundNumber
        );

        announceQuestItem(currentQuest);

        startActionBarTask();
    }

    private void startActionBarTask() {
        if (actionBarTask != null) {
            actionBarTask.cancel();
        }

        String itemName = formatMaterialName(currentQuest);
        Component actionBarMessage = Component.text("Quest atual: ", NamedTextColor.GOLD)
                .append(Component.text(itemName, NamedTextColor.YELLOW));

        actionBarTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!isOngoing()) {
                    this.cancel();
                    return;
                }

                game.getTeam().getOnlinePlayers().forEach(player ->
                        player.sendActionBar(actionBarMessage)
                );
            }
        };

        actionBarTask.runTaskTimer(game.getPlugin(), 0L, 20L);
    }

    public void preparePlayers() {
        game.getTeam().getOnlinePlayers().forEach(player -> {
            player.playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 1.0f);

            player.getInventory().clear();
            player.getInventory().setArmorContents(new ItemStack[4]);

            player.setHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue());
            player.setFoodLevel(20);
            player.setSaturation(20);
            player.setFireTicks(0);
            player.setFallDistance(0);
            player.setLevel(0);
            player.setExp(0);
            player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));

            player.setGameMode(GameMode.SURVIVAL);

            player.teleport(getCenter());

            player.sendMessage(Component.text("§aVocê foi preparado para a rodada!"));
        });
    }

    public void finishRound(String winningTeam) {
        npc.remove();
        if (actionBarTask != null) {
            actionBarTask.cancel();
        }
        this.state = RoundState.FINISHED;
        game.setGameState(GameState.ROUND_END);
        this.winningTeam = winningTeam;
        game.addWin(winningTeam);
        game.startNextRound();
    }

    public boolean isOngoing() {
        return state == RoundState.ONGOING;
    }

    public boolean isFinished() {
        return state == RoundState.FINISHED;
    }

    public boolean isWaiting() {
        return state == RoundState.WAITING;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public RoundState getState() {
        return state;
    }

    public String getWinningTeam() {
        return winningTeam;
    }

    public Material getCurrentQuest() {
        return currentQuest;
    }

    public NPC getNPC() {
        return npc;
    }

    public Location getCenter() {
        return center;
    }
}

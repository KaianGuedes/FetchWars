package dev.war.fetchwars.game;

import dev.war.fetchwars.FetchWars;
import dev.war.fetchwars.config.ConfigManager;
import dev.war.fetchwars.config.Mode;
import dev.war.fetchwars.utils.PlayerDataPDC;
import dev.war.fetchwars.utils.SpiralPosition;
import dev.war.fetchwars.utils.WorldUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class GameManager {
    private final FetchWars plugin;
    private final ConfigManager config;

    private final List<Round> rounds = new ArrayList<>();
    private int currentRoundIndex = -1;

    private final String worldName;
    private World gameWorld;

    private final Mode mode;
    private GameState gameState;
    private final Quest quest;

    private final Team team;
    private final Map<String, Integer> teamWins;

    private final SpiralPosition spiralPosition;

    public GameManager(FetchWars plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfigManager();
        this.mode = config.getMode();
        this.quest = new Quest(plugin);
        this.team = plugin.getTeamManager().snapshot();
        this.worldName = "fetchwars_" + UUID.randomUUID();
        this.spiralPosition = new SpiralPosition(config.getNewAreaRadius());
        this.teamWins = new HashMap<>();
    }

    public void savePlayerData(Player player) {
        PlayerDataPDC pdc = new PlayerDataPDC(player, plugin);
        pdc.saveAll(player);
    }

    public boolean loadPlayerData(Player player) {
        PlayerDataPDC pdc = new PlayerDataPDC(player, plugin);
        boolean success = pdc.loadAll(player);
        if (success) {
            pdc.removeAll();
        }
        return success;
    }

    public void startGame() {
        Bukkit.broadcast(Component.text("Iniciando uma partida de Fetch Wars"));
        Bukkit.broadcast(Component.text("§eCriando o mundo da partida..."));
        this.gameWorld = WorldUtils.createWorld(worldName);
        this.gameState = GameState.STARTING;

        team.getOnlinePlayers().forEach(this::savePlayerData);

        int delaySeconds = config.getStartDelay();

        new BukkitRunnable() {
            int secondsLeft = delaySeconds;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    Bukkit.broadcast(Component.text("A partida de Fetch Wars começou!"));
                    startNextRound();
                    cancel();
                    return;
                }

                team.getOnlinePlayers().forEach(player ->
                        player.sendActionBar(Component.text("§eFetch Wars começa em §c" + secondsLeft + " §esegundo(s)"))
                );

                secondsLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void finishGame() {
        String winner = getGameWinner();
        if (winner != null) {
            Bukkit.broadcast(Component.text("§eO Time §c" + winner + " §evenceu a partida!"));
        } else {
            Bukkit.broadcast(Component.text("§eA partida terminou empatada!"));
        }
        stopGame();
    }

    public void stopGame() {
        if (gameState == GameState.GAME_END) return;

        gameState = GameState.GAME_END;

        for (Player player : team.getOnlinePlayers()) {
            boolean restored = loadPlayerData(player);
            if (!restored) {
                player.teleport(Bukkit.getWorlds().getFirst().getSpawnLocation());
            }
        }

        rounds.clear();
        currentRoundIndex = -1;
        teamWins.clear();

        plugin.setGame(null);
    }

    public boolean startNextRound() {
        if (mode == Mode.BEST_OF) {
            int requiredWins = config.getBestOfAmount();
            for (int wins : teamWins.values()) {
                if (wins >= requiredWins) {
                    finishGame();
                    return false;
                }
            }
        }

        if (mode == Mode.ROUNDS) {
            int maxRounds = config.getRoundsAmount();
            if (currentRoundIndex + 1 >= maxRounds) {
                finishGame();
                return false;
            }
        }

        currentRoundIndex++;

        if (currentRoundIndex >= rounds.size()) {
            rounds.add(new Round(this, currentRoundIndex + 1));
        }

        Round round = getCurrentRound();
        if (round == null) {
            Bukkit.broadcast(Component.text("§cErro ao iniciar o round."));
            return false;
        }

        boolean isFirstRound = (currentRoundIndex == 0);

        if (isFirstRound) {
            Bukkit.broadcast(Component.text("§aPreparando o round §b#" + round.getRoundNumber() + "§a..."));
            round.startRound();
            return true;
        }

        int intermissionTime = config.getIntermissionTime();

        Bukkit.broadcast(Component.text("§ePróximo round §b#" + round.getRoundNumber() + " §ecomeça em §c" + intermissionTime + " segundos!"));

        gameState = GameState.INTERMISSION;
        new BukkitRunnable() {
            int secondsLeft = intermissionTime;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    Bukkit.broadcast(Component.text("§aPreparando o round §b#" + round.getRoundNumber() + "§a..."));

                    round.startRound();

                    cancel();
                    return;
                }

                team.getOnlinePlayers().forEach(player ->
                        player.sendActionBar(Component.text("§ePróximo round em §c" + secondsLeft + " §esegundo(s)"))
                );

                secondsLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        return true;
    }

    public void removePlayerFromGame(Player player) {
        team.removePlayerFromAllTeams(player);

        boolean restored = loadPlayerData(player);
        if (!restored) {
            player.teleport(Bukkit.getWorlds().getFirst().getSpawnLocation());
        }

        player.sendMessage("§eVocê foi removido da partida e retornou ao lobby.");
        Bukkit.broadcast(Component.text("§eJogador §c" + player.getName() + " §esaiu da partida."));
    }

    public String getGameWinner() {
        OptionalInt maxWins = teamWins.values().stream()
                .mapToInt(Integer::intValue)
                .max();

        if (maxWins.isEmpty()) {
            return null;
        }

        List<String> topTeams = teamWins.entrySet().stream()
                .filter(entry -> entry.getValue() == maxWins.getAsInt())
                .map(Map.Entry::getKey)
                .toList();

        return topTeams.size() == 1 ? topTeams.getFirst() : null;
    }

    public void addWin(String teamName) {
        teamWins.put(teamName, teamWins.getOrDefault(teamName, 0) + 1);
    }

    public Round getCurrentRound() {
        if (currentRoundIndex < 0 || currentRoundIndex >= rounds.size()) {
            return null;
        }
        return rounds.get(currentRoundIndex);
    }

    public ConfigManager getConfig() {
        return config;
    }

    public FetchWars getPlugin() {
        return plugin;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public Team getTeam() {
        return team;
    }

    public Quest getQuest() {
        return quest;
    }

    public World getGameWorld() {
        return gameWorld;
    }

    public SpiralPosition getSpiralPosition() {
        return spiralPosition;
    }
}

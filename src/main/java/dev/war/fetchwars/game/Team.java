package dev.war.fetchwars.game;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class Team {
    private final Map<String, Set<UUID>> teams = new HashMap<>();

    public void createTeam(String name) {
        if (teams.containsKey(name.toLowerCase())) {
            return;
        }
        teams.put(name.toLowerCase(), new HashSet<>());
    }

    public void deleteTeam(String name) {
        teams.remove(name.toLowerCase());
    }

    public void removePlayerFromAllTeams(UUID uuid) {
        for (Set<UUID> members : teams.values()) {
            members.remove(uuid);
        }
    }

    public void removePlayerFromAllTeams(Player player) {
        removePlayerFromAllTeams(player.getUniqueId());
    }


    public void addPlayerToTeam(String name, UUID uuid) {
        Set<UUID> team = teams.get(name.toLowerCase());
        if (team == null) {
            return;
        }
        team.add(uuid);
    }

    public boolean removePlayerFromTeam(String name, UUID uuid) {
        Set<UUID> team = teams.get(name.toLowerCase());
        if (team == null) {
            return false;
        }
        return team.remove(uuid);
    }

    public Map<String, Set<UUID>> getTeams() {
        return Collections.unmodifiableMap(teams);
    }

    public Set<UUID> getTeamMembers(String name) {
        return teams.getOrDefault(name.toLowerCase(), Collections.emptySet());
    }

    public boolean teamExists(String name) {
        return teams.containsKey(name.toLowerCase());
    }

    public Team snapshot() {
        Team snapshot = new Team();
        for (Map.Entry<String, Set<UUID>> entry : teams.entrySet()) {
            snapshot.teams.put(entry.getKey(), new HashSet<>(entry.getValue()));
        }
        return snapshot;
    }

    public Set<Player> getOnlinePlayers() {
        Set<Player> players = new HashSet<>();
        for (Set<UUID> uuids : teams.values()) {
            for (UUID uuid : uuids) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null && player.isOnline()) {
                    players.add(player);
                }
            }
        }
        return players;
    }

    public Set<Player> getOnlineTeamMembers(String name) {
        Set<Player> players = new HashSet<>();
        for (UUID uuid : getTeamMembers(name)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                players.add(player);
            }
        }
        return players;
    }

    public String getPlayerTeam(Player player) {
        UUID uuid = player.getUniqueId();
        for (Map.Entry<String, Set<UUID>> entry : teams.entrySet()) {
            if (entry.getValue().contains(uuid)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public boolean isInTeam(Player player) {
        UUID uuid = player.getUniqueId();
        for (Set<UUID> members : teams.values()) {
            if (members.contains(uuid)) {
                return true;
            }
        }
        return false;
    }

}

package com.randomteams;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.*;

public class TeamManager {
    public static final String[] TEAM_NAMES = {"Red", "Blue", "Green", "Yellow", "Grey", "Pink", "Orange", "Brown"};
    public static final ChatColor[] TEAM_COLORS = {
        ChatColor.RED, ChatColor.BLUE, ChatColor.GREEN, ChatColor.YELLOW,
        ChatColor.GRAY, ChatColor.LIGHT_PURPLE, ChatColor.GOLD, ChatColor.DARK_RED
    };
    private static final NamedTextColor[] ADVENTURE_COLORS = {
        NamedTextColor.RED, NamedTextColor.BLUE, NamedTextColor.GREEN, NamedTextColor.YELLOW,
        NamedTextColor.GRAY, NamedTextColor.LIGHT_PURPLE, NamedTextColor.GOLD, NamedTextColor.DARK_RED
    };
    private static final LegacyComponentSerializer SER = LegacyComponentSerializer.legacySection();

    private final RandomTeamsPlugin plugin;
    private boolean teamsActive = false;
    private final Set<UUID> recording = new HashSet<>();

    public TeamManager(RandomTeamsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isTeamsActive() {
        return teamsActive;
    }

    public void createTeams(int count) {
        cleanup();

        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(this::isExcluded);
        Collections.shuffle(players);

        for (int i = 0; i < count; i++) {
            Team team = board.registerNewTeam("rt_" + TEAM_NAMES[i]);
            team.color(ADVENTURE_COLORS[i]);
        }

        for (int i = 0; i < players.size(); i++) {
            Team team = board.getTeam("rt_" + TEAM_NAMES[i % count]);
            if (team != null) team.addEntry(players.get(i).getName());
        }

        teamsActive = true;
        announceTeams(count);
    }

    public void deleteTeams() {
        cleanup();
        teamsActive = false;
        broadcast(cfg("messages.ended", "&aAll teams have been deleted."));
    }

    public void assignNewPlayer(Player player) {
        if (!teamsActive) return;
        if (isExcluded(player)) return;
        if (isOnAnyTeam(player)) return;

        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        Team smallest = null;
        int smallestSize = Integer.MAX_VALUE;

        for (Team team : board.getTeams()) {
            if (!team.getName().startsWith("rt_")) continue;
            int size = team.getEntries().size();
            if (size < smallestSize) {
                smallestSize = size;
                smallest = team;
            }
        }

        if (smallest == null) return;

        smallest.addEntry(player.getName());
        String teamName = smallest.getName().substring(3);

        String raw = cfg("messages.player-assigned",
            "&e{player} &ajoined and has been placed in the &r{team}&a team!");
        raw = raw.replace("{player}", player.getName()).replace("{team}", teamName);
        broadcast(prefix() + " " + raw);
    }

    public Team getTeamForPlayer(Player player) {
        if (!teamsActive) return null;
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team team : board.getTeams()) {
            if (!team.getName().startsWith("rt_")) continue;
            if (team.hasEntry(player.getName())) return team;
        }
        return null;
    }

    public List<Team> getActiveTeams() {
        if (!teamsActive) return List.of();
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        List<Team> result = new ArrayList<>();
        for (String name : TEAM_NAMES) {
            Team team = board.getTeam("rt_" + name);
            if (team != null) result.add(team);
        }
        return result;
    }

    public static int teamIndex(String name) {
        for (int i = 0; i < TEAM_NAMES.length; i++) {
            if (TEAM_NAMES[i].equals(name)) return i;
        }
        return -1;
    }

    public boolean isOnAnyTeam(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team team : board.getTeams()) {
            if (!team.getName().startsWith("rt_")) continue;
            if (team.hasEntry(player.getName())) return true;
        }
        return false;
    }

    public String addPlayerToTeam(Player player, String teamName) {
        int idx = -1;
        for (int i = 0; i < TEAM_NAMES.length; i++) {
            if (TEAM_NAMES[i].equalsIgnoreCase(teamName)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) return "&cTeam not found: " + teamName;
        if (isExcluded(player)) return "&c" + player.getName() + " cannot be assigned to a team.";

        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = board.getTeam("rt_" + TEAM_NAMES[idx]);
        if (team == null) return "&cTeam " + TEAM_NAMES[idx] + " is not active.";

        removeFromCurrentTeam(player);
        team.addEntry(player.getName());
        return null;
    }

    public String removePlayerFromTeam(Player player) {
        if (!isOnAnyTeam(player)) return "&c" + player.getName() + " is not on a team.";
        removeFromCurrentTeam(player);
        return null;
    }

    public List<String> getTeamlessPlayers() {
        List<String> result = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isOnAnyTeam(player)) result.add(player.getName());
        }
        return result;
    }

    private void removeFromCurrentTeam(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team team : board.getTeams()) {
            if (!team.getName().startsWith("rt_")) continue;
            if (team.hasEntry(player.getName())) {
                team.removeEntry(player.getName());
                break;
            }
        }
    }

    public boolean toggleRecording(Player player) {
        UUID uuid = player.getUniqueId();
        if (recording.contains(uuid)) {
            recording.remove(uuid);
            player.playerListName(null);
            return false;
        }
        recording.add(uuid);
        player.playerListName(
            Component.text("📹 ", NamedTextColor.RED)
                .append(Component.text(player.getName(), NamedTextColor.WHITE))
        );
        return true;
    }

    public void clearRecording(Player player) {
        if (recording.remove(player.getUniqueId())) {
            player.playerListName(null);
        }
    }

    public void cleanup() {
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        board.getTeams().stream()
            .filter(t -> t.getName().startsWith("rt_"))
            .forEach(Team::unregister);
        teamsActive = false;
    }

    private boolean isExcluded(Player player) {
        return plugin.getConfig().getStringList("settings.excluded-players").stream()
            .anyMatch(name -> name.equalsIgnoreCase(player.getName()));
    }

    private void announceTeams(int count) {
        broadcast(prefix() + " " + cfg("messages.created", "&aTeams have been created!"));
        broadcast("");

        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        for (int i = 0; i < count; i++) {
            Team team = board.getTeam("rt_" + TEAM_NAMES[i]);
            if (team == null) continue;

            broadcast(TEAM_COLORS[i] + "=== " + TEAM_NAMES[i] + " Team ===");

            StringBuilder sb = new StringBuilder("  ");
            List<String> names = new ArrayList<>(team.getEntries());
            for (int j = 0; j < names.size(); j++) {
                if (j > 0) sb.append(ChatColor.GRAY).append(", ");
                sb.append(TEAM_COLORS[i]).append(names.get(j));
            }
            broadcast(sb.toString());
            broadcast("");
        }
    }

    private String prefix() {
        return cfg("messages.prefix", "&7[&6RandomTeams&7]");
    }

    private String cfg(String path, String def) {
        return ChatColor.translateAlternateColorCodes('&',
            plugin.getConfig().getString(path, def));
    }

    private void broadcast(String msg) {
        Bukkit.broadcast(SER.deserialize(msg));
    }
}

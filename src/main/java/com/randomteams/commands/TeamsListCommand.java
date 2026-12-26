package com.randomteams.commands;

import com.randomteams.TeamManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.scoreboard.Team;

import java.util.List;

public class TeamsListCommand implements CommandExecutor {
    private final TeamManager teamManager;

    public TeamsListCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!teamManager.isTeamsActive()) {
            sender.sendMessage(ChatColor.RED + "No teams are currently active.");
            return true;
        }

        List<Team> teams = teamManager.getActiveTeams();
        if (teams.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "No teams are currently active.");
            return true;
        }

        sender.sendMessage(ChatColor.GOLD + "=== Teams ===");
        for (Team team : teams) {
            String rawName = team.getName().substring(3);
            int idx = TeamManager.teamIndex(rawName);
            ChatColor color = idx >= 0 ? TeamManager.TEAM_COLORS[idx] : ChatColor.WHITE;

            String members = String.join(ChatColor.GRAY + ", ", team.getEntries());
            sender.sendMessage(color + rawName + ChatColor.GRAY + " (" + team.getEntries().size() + "): " + members);
        }

        List<String> teamless = teamManager.getTeamlessPlayers();
        if (!teamless.isEmpty()) {
            String joined = ChatColor.GRAY + String.join(ChatColor.GRAY + ", ", teamless);
            sender.sendMessage(ChatColor.DARK_GRAY + "Teamless: " + joined);
        }
        return true;
    }
}

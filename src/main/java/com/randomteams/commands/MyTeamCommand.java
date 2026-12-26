package com.randomteams.commands;

import com.randomteams.TeamManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;

public class MyTeamCommand implements CommandExecutor {
    private final TeamManager teamManager;

    public MyTeamCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (!teamManager.isTeamsActive()) {
            sender.sendMessage(ChatColor.RED + "No teams are currently active.");
            return true;
        }

        Team team = teamManager.getTeamForPlayer(player);
        if (team == null) {
            sender.sendMessage(ChatColor.RED + "You are not on a team.");
            return true;
        }

        String rawName = team.getName().substring(3);
        int idx = TeamManager.teamIndex(rawName);
        ChatColor color = idx >= 0 ? TeamManager.TEAM_COLORS[idx] : ChatColor.WHITE;

        sender.sendMessage(color + "Your team: " + rawName + ChatColor.GRAY + " (" + team.getEntries().size() + " members)");
        sender.sendMessage(color + "Members: " + ChatColor.GRAY + String.join(", ", team.getEntries()));
        return true;
    }
}

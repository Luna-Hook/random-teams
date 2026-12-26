package com.randomteams.commands;

import com.randomteams.TeamManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public class EndTeamsCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUGGESTIONS = List.of("--confirm");

    private final TeamManager teamManager;

    public EndTeamsCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!teamManager.isTeamsActive()) {
            sender.sendMessage(ChatColor.RED + "No teams are currently active.");
            return true;
        }

        if (args.length == 1 && args[0].equals("--confirm")) {
            teamManager.deleteTeams();
        } else {
            sender.sendMessage(ChatColor.RED + "Use /endteams --confirm to delete all teams.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return SUGGESTIONS;
        return List.of();
    }
}

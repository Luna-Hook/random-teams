package com.randomteams.commands;

import com.randomteams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.stream.IntStream;

public class RollTeamsCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUGGESTIONS = IntStream.rangeClosed(2, 8)
        .mapToObj(String::valueOf).toList();

    private final TeamManager teamManager;

    public RollTeamsCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /rollteams <2-8>");
            return true;
        }

        int count;
        try {
            count = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid number.");
            return true;
        }

        if (count < 2) {
            sender.sendMessage(ChatColor.RED + "Minimum team count is 2.");
            return true;
        }
        if (count > 8) {
            sender.sendMessage(ChatColor.RED + "Maximum team count is 8.");
            return true;
        }
        if (Bukkit.getOnlinePlayers().size() < count) {
            sender.sendMessage(ChatColor.RED + "Not enough players online. Need at least " + count + ".");
            return true;
        }

        teamManager.createTeams(count);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return SUGGESTIONS;
        return List.of();
    }
}

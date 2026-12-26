package com.randomteams.commands;

import com.randomteams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class AddToPlayerCommand implements CommandExecutor, TabCompleter {
    private final TeamManager teamManager;

    public AddToPlayerCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("randomteams.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /addtoplayer <player> <team>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found: " + args[0]);
            return true;
        }

        String err = teamManager.addPlayerToTeam(target, args[1]);
        if (err != null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', err));
            return true;
        }

        int idx = TeamManager.teamIndex(args[1]);
        String display = idx >= 0 ? TeamManager.TEAM_COLORS[idx] + TeamManager.TEAM_NAMES[idx] : args[1];
        sender.sendMessage(ChatColor.GREEN + target.getName() + " added to " + display + ChatColor.GREEN + ".");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        }
        if (args.length == 2) {
            return List.of(TeamManager.TEAM_NAMES);
        }
        return List.of();
    }
}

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

public class RemovePlayerCommand implements CommandExecutor, TabCompleter {
    private final TeamManager teamManager;

    public RemovePlayerCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("randomteams.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /removeplayer <player>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found: " + args[0]);
            return true;
        }

        if (!teamManager.isOnAnyTeam(target)) {
            sender.sendMessage(ChatColor.RED + target.getName() + " is not on a team.");
            return true;
        }

        String err = teamManager.removePlayerFromTeam(target);
        if (err != null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', err));
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + target.getName() + " removed from their team.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        }
        return List.of();
    }
}

package com.randomteams.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class RandomTeamsCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of("help", "version");

    private final JavaPlugin plugin;

    public RandomTeamsCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equals("help")) {
            sender.sendMessage(ChatColor.GOLD + "=== RandomTeams Commands ===");
            sender.sendMessage(ChatColor.YELLOW + "/rollteams <2-8>" + ChatColor.GRAY + " - Create random teams");
            sender.sendMessage(ChatColor.YELLOW + "/endteams [--confirm]" + ChatColor.GRAY + " - Delete all teams");
            sender.sendMessage(ChatColor.YELLOW + "/randomteams help" + ChatColor.GRAY + " - Show this help");
            sender.sendMessage(ChatColor.YELLOW + "/randomteams version" + ChatColor.GRAY + " - Show plugin version");
            return true;
        }

        if (args[0].equals("version")) {
            sender.sendMessage(ChatColor.GOLD + "Plugin version: " + plugin.getDescription().getVersion());
            return true;
        }

        sender.sendMessage(ChatColor.RED + "Usage: /randomteams <help|version>");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return SUBCOMMANDS;
        return List.of();
    }
}

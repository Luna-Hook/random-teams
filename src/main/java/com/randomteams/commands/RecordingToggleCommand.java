package com.randomteams.commands;

import com.randomteams.TeamManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RecordingToggleCommand implements CommandExecutor {
    private final TeamManager teamManager;

    public RecordingToggleCommand(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        teamManager.toggleRecording(player);
        return true;
    }
}

package com.randomteams;

import com.randomteams.commands.AddToPlayerCommand;
import com.randomteams.commands.EndTeamsCommand;
import com.randomteams.commands.MyTeamCommand;
import com.randomteams.commands.RandomTeamsCommand;
import com.randomteams.commands.RecordingToggleCommand;
import com.randomteams.commands.RemovePlayerCommand;
import com.randomteams.commands.RollTeamsCommand;
import com.randomteams.commands.TeamsListCommand;
import com.randomteams.listeners.PlayerJoinListener;
import org.bukkit.plugin.java.JavaPlugin;

public class RandomTeamsPlugin extends JavaPlugin {
    private TeamManager teamManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        teamManager = new TeamManager(this);
        teamManager.cleanup();

        var roll = new RollTeamsCommand(teamManager);
        getCommand("rollteams").setExecutor(roll);
        getCommand("rollteams").setTabCompleter(roll);
        var end = new EndTeamsCommand(teamManager);
        getCommand("endteams").setExecutor(end);
        getCommand("endteams").setTabCompleter(end);
        var rt = new RandomTeamsCommand(this);
        getCommand("randomteams").setExecutor(rt);
        getCommand("randomteams").setTabCompleter(rt);
        getCommand("recordingtoggle").setExecutor(new RecordingToggleCommand(teamManager));
        getCommand("myteam").setExecutor(new MyTeamCommand(teamManager));
        getCommand("teamslist").setExecutor(new TeamsListCommand(teamManager));
        var add = new AddToPlayerCommand(teamManager);
        getCommand("addtoplayer").setExecutor(add);
        getCommand("addtoplayer").setTabCompleter(add);
        var remove = new RemovePlayerCommand(teamManager);
        getCommand("removeplayer").setExecutor(remove);
        getCommand("removeplayer").setTabCompleter(remove);

        getServer().getPluginManager().registerEvents(new PlayerJoinListener(teamManager), this);

        getLogger().info("RandomTeams v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (teamManager != null) teamManager.cleanup();
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }
}

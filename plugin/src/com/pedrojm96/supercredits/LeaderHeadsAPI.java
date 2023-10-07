package com.pedrojm96.supercredits;

import java.util.Arrays;

import org.bukkit.entity.Player;

import me.robin.leaderheads.datacollectors.OnlineDataCollector;
import me.robin.leaderheads.objects.BoardType;

public class LeaderHeadsAPI extends OnlineDataCollector{
	

	private SuperCredits plugin;
	
	public LeaderHeadsAPI(SuperCredits plugin) {
        super("supercredits_credits", "SuperCredits", BoardType.DEFAULT, plugin.config.getString("prefix"),"screditstop" , Arrays.asList(null, "&l{name}", "&e{amount} ", null));
        this.plugin = plugin;
	}
	
    @Override
    public Double getScore(Player player) {
        // Return the score of this player.
        return  Double.valueOf(plugin.getAPI().getCacheValue(player));
    }
}
 
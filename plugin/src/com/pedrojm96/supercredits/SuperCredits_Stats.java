package com.pedrojm96.supercredits;

import java.util.Arrays;

import org.bukkit.entity.Player;

import com.pedrojm96.superstats.StatsHook;

public class SuperCredits_Stats  extends StatsHook{
	private SuperCredits plugin;
	
	public SuperCredits_Stats(SuperCredits plugin) {
		super(plugin.getInstance(),Arrays.asList("credits"));
		this.plugin = plugin;
	}

	@Override
	public String getPluginIde() {
		// TODO Auto-generated method stub
		return "supercredits";
	}

	@Override
	public String onStatsRequest(Player paramPlayer, String stats) {
		// TODO Auto-generated method stub
		
		if (paramPlayer == null) {
            return null;
        }
		
		if(stats.equals("credits")){
			return String.valueOf(plugin.getAPI().getCacheValue(paramPlayer));
		}
		
		return null;
	}
}

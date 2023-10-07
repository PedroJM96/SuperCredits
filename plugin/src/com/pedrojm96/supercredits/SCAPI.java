package com.pedrojm96.supercredits;

import java.util.HashMap;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.data.CoreSQL;



public class SCAPI {
	
	private CoreSQL data;
	
	
	public SCAPI(SuperCredits plugin) {
		this.data = plugin.coreData;
	}
	
	public HashMap<String, Integer> cache = new HashMap<String, Integer>();
	
	
	public void updateCacheValue(Player player) {
		if(cache.containsKey(player.getName().toLowerCase())) {
			int value = CoreUtils.toint(this.data.get(CoreSQL.WHERE("name:"+player.getName().toLowerCase()), "value"));
			cache.replace(player.getName().toLowerCase(), value);
			CreditsChangeEvent evt = new CreditsChangeEvent(player,value);
			Bukkit.getPluginManager().callEvent(evt); 
		}
	}
	
	
	public int addValue(Player player,int value) {
		int playerValue = this.getValue(player);
		int totalvalue = playerValue + value;
		data.update(CoreSQL.WHERE("name:"+player.getName().toLowerCase()), "value:"+totalvalue,"time:"+System.currentTimeMillis());
		if(cache.containsKey(player.getName().toLowerCase())) {
			cache.replace(player.getName().toLowerCase(), totalvalue);
		}
		CreditsChangeEvent evt = new CreditsChangeEvent(player,totalvalue);
		Bukkit.getPluginManager().callEvent(evt);  
		return totalvalue;
	}
	
	public int removeValue(Player player,int value) {
		int playerValue = this.getValue(player);
		int totalvalue = playerValue - value;
		data.update(CoreSQL.WHERE("name:"+player.getName().toLowerCase()), "value:"+totalvalue,"time:"+System.currentTimeMillis());
		if(cache.containsKey(player.getName().toLowerCase())) {
			cache.replace(player.getName().toLowerCase(), totalvalue);
		}
		
		CreditsChangeEvent evt = new CreditsChangeEvent(player,totalvalue);
		Bukkit.getPluginManager().callEvent(evt);
		
		return totalvalue;
	}
	

	public Integer getValue(Player player) {
		
		int value =  CoreUtils.toint(this.data.get(CoreSQL.WHERE("name:"+player.getName().toLowerCase()), "value"));
		
		if(cache.containsKey(player.getName().toLowerCase())) {
			cache.replace(player.getName().toLowerCase(), value);
		}
		
		return value;
	}
	
	
	public Integer getCacheValue(Player player) {
		if(cache.containsKey(player.getName().toLowerCase())) {
			return cache.get(player.getName().toLowerCase());
		}else {
			return 0;
		}
	}
	public void setValue(Player player,int value) {
		data.update(CoreSQL.WHERE("name:"+player.getName().toLowerCase()), "value:"+value,"time:"+System.currentTimeMillis());
		if(cache.containsKey(player.getName().toLowerCase())) {
			cache.replace(player.getName().toLowerCase(), value);
		}
		CreditsChangeEvent evt = new CreditsChangeEvent(player,value);
		Bukkit.getPluginManager().callEvent(evt); 
		
	}
	
	
	
	
	public void setValue(String playername,int value) {
		data.update(CoreSQL.WHERE("name:"+playername.toLowerCase()), "value:"+value,"time:"+System.currentTimeMillis());
		if(cache.containsKey(playername.toLowerCase())) {
			cache.replace(playername.toLowerCase(), value);
		}
		CreditsChangeEvent evt = new CreditsChangeEvent(playername,value);
		Bukkit.getPluginManager().callEvent(evt); 
	}
	
	
	public int addValue(String playername,int value) {
		
		int playerValue = this.getValue(playername);
		int totalvalue = playerValue + value;
		data.update(CoreSQL.WHERE("name:"+playername.toLowerCase()), "value:"+totalvalue,"time:"+System.currentTimeMillis());
		if(cache.containsKey(playername.toLowerCase())) {
			cache.replace(playername.toLowerCase(), totalvalue);
		}
		CreditsChangeEvent evt = new CreditsChangeEvent(playername,value);
		Bukkit.getPluginManager().callEvent(evt); 
		return totalvalue;
	}
	
	public int removeValue(String playername,int value) {
		int playerValue = this.getValue(playername);
		int totalvalue = playerValue - value;
		data.update(CoreSQL.WHERE("name:"+playername.toLowerCase()), "value:"+totalvalue,"time:"+System.currentTimeMillis());
		if(cache.containsKey(playername.toLowerCase())) {
			cache.replace(playername.toLowerCase(), totalvalue);
		}
		CreditsChangeEvent evt = new CreditsChangeEvent(playername,value);
		Bukkit.getPluginManager().callEvent(evt); 
		return totalvalue;
	}
	
	
	public Integer getValue(String playername) {
		
		int value = Integer.valueOf(this.data.get(CoreSQL.WHERE("name:"+playername.toLowerCase()), "value"));
		
		if(cache.containsKey(playername.toLowerCase())) {
			cache.replace(playername.toLowerCase(), value);
		}
		
		return value;
	}
	
}

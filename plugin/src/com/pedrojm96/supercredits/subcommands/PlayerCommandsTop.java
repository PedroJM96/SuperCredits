package com.pedrojm96.supercredits.subcommands;

import java.util.HashMap;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;




public class PlayerCommandsTop extends CoreSubCommand{

	private SuperCredits plugin;
	
	public PlayerCommandsTop(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register player sub-command: top");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		// TODO Auto-generated method stub
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		
		List<HashMap<String, String>> top = plugin.coreData.getAll("order by value DESC limit 10", "name","value");
		
		
		CoreColor.message(sender,"&9&m---------------------------------------------------");
		int c=0;
		for(HashMap<String, String> playertop : top) {
			c = c+1;
			CoreColor.message(sender, AllString.player_top_format.replaceAll("<#>", String.valueOf(c)).replaceAll("<playername>", playertop.get("name")).replaceAll("<value>", playertop.get("value")));
			
		}
		CoreColor.message(sender,"&9&m---------------------------------------------------");
		return true;
	}

	@Override
	public String getErrorNoPermission() {
		// TODO Auto-generated method stub
		return AllString.prefix + AllString.error_no_permission;
	}

	@Override
	public String getPerm() {
		// TODO Auto-generated method stub
		return "supercredits.player.top";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

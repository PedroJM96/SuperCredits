package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.data.CoreSQL;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;


public class AdminCommandsSet extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsSet(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: set");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		
		if(args.length <= 1) {
			CoreColor.message(sender, AllString.prefix+AllString.use_command_set);
			return true;
		}
		String playername = args[0].toLowerCase();
		if(!plugin.coreData.checkData(CoreSQL.WHERE("name:"+playername.toLowerCase()), "name")) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_register);
			return true;
		}
		String valorSetString = args[1];
		if(!CoreUtils.isint(valorSetString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_set);
			return true;
		}
		int valorSet = Integer.valueOf(valorSetString);
		
		
		if((Bukkit.getPlayerExact(playername) != null) && (Bukkit.getPlayerExact(playername).isOnline())) {
			plugin.getAPI().setValue(Bukkit.getPlayerExact(playername), valorSet);
		}else {
			plugin.getAPI().setValue(playername, valorSet);
		}
		
		String creditsnamesingular = plugin.config.getString("credits-name-singular");
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		CoreColor.message(sender,AllString.prefix + AllString.value_set.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(valorSet)).replaceAll("<cre>", (valorSet<=1?creditsnamesingular:creditsnameplural)));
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
		return "supercredits.admin.set";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

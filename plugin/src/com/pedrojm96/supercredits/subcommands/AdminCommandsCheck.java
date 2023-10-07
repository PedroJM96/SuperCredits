package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.data.CoreSQL;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;


public class AdminCommandsCheck extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsCheck(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: check");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		
		if(args.length <= 0) {
			CoreColor.message(sender, AllString.prefix+AllString.use_command_check);
			return true;
		}
		String playername = args[0].toLowerCase();
		if(!plugin.coreData.checkData(CoreSQL.WHERE("name:"+playername.toLowerCase()), "name")) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_register);
			return true;
		}
		
		int value = plugin.getAPI().getValue(playername);
		String creditsnamesingular = plugin.config.getString("credits-name-singular");
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		CoreColor.message(sender,AllString.prefix + AllString.check_value.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(value)).replaceAll("<cre>", (value<=1?creditsnamesingular:creditsnameplural)));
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
		return "supercredits.admin.check";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

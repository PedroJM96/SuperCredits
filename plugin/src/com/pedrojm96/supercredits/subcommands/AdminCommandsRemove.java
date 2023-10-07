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


public class AdminCommandsRemove extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsRemove(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: remove");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		
		if(args.length <= 1) {
			CoreColor.message(sender, AllString.prefix+AllString.use_command_remove);
			return true;
		}
		String playername = args[0].toLowerCase();
		if(!plugin.coreData.checkData(CoreSQL.WHERE("name:"+playername.toLowerCase()), "name")) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_register);
			return true;
		}
		String valorDebitarString = args[1];
		if(!CoreUtils.isint(valorDebitarString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_remove);
			return true;
		}
		int valorDebitar = Integer.valueOf(valorDebitarString);

		if((Bukkit.getPlayerExact(playername) != null) && (Bukkit.getPlayerExact(playername).isOnline())) {
			plugin.getAPI().removeValue(Bukkit.getPlayerExact(playername), valorDebitar);
		}else {
			plugin.getAPI().removeValue(playername, valorDebitar);
		}
		
		
		String creditsnamesingular = plugin.config.getString("credits-name-singular");
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		CoreColor.message(sender,AllString.prefix + AllString.value_remove.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(valorDebitar)).replaceAll("<cre>", (valorDebitar<=1?creditsnamesingular:creditsnameplural)));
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
		return "supercredits.admin.remove";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

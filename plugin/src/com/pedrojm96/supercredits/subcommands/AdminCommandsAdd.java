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


public class AdminCommandsAdd extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsAdd(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: add");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		
		if(args.length <= 1) {
			CoreColor.message(sender, AllString.prefix+AllString.use_command_add);
			return true;
		}
		String playername = args[0].toLowerCase();
		if(!plugin.coreData.checkData(CoreSQL.WHERE("name:"+playername.toLowerCase()), "name")) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_register);
			return true;
		}
		String valorPagarString = args[1];
		if(!CoreUtils.isint(valorPagarString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_add);
			return true;
		}
		int valorPagar = Integer.valueOf(valorPagarString);
		
		if(valorPagar<=0) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_add);
			return true;
		}

		if((Bukkit.getPlayerExact(playername) != null) && (Bukkit.getPlayerExact(playername).isOnline())) {
			plugin.getAPI().addValue(Bukkit.getPlayerExact(playername), valorPagar);
		}else {
			plugin.getAPI().addValue(playername, valorPagar);
		}

		String creditsnamesingular = plugin.config.getString("credits-name-singular");
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		CoreColor.message(sender,AllString.prefix + AllString.value_added.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(valorPagar)).replaceAll("<cre>", (valorPagar<=1?creditsnamesingular:creditsnameplural)));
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
		return "supercredits.admin.add";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		// TODO Auto-generated method stub
		return null;
	}

}

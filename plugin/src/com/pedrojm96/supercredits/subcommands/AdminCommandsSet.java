package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.command.CoreTabComplete;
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
		String valorSetString = args[1];
		if(!CoreUtils.isint(valorSetString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_set);
			return true;
		}
		int valorSet = Integer.valueOf(valorSetString);
		if (valorSet < 0) {
			CoreColor.message(sender, AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender, AllString.prefix + AllString.use_command_set);
			return true;
		}

		final org.bukkit.entity.Player onlineTarget = Bukkit.getPlayerExact(playername);
		final boolean isOnline = onlineTarget != null && onlineTarget.isOnline();
		final String creditsnamesingular = plugin.config.getString("credits-name-singular");
		final String creditsnameplural = plugin.config.getString("credits-name-plural");

		Bukkit.getScheduler().runTaskAsynchronously(plugin.getInstance(), () -> {
			if(!plugin.storage.existsByName(playername)) {
				Bukkit.getScheduler().runTask(plugin.getInstance(), () ->
						CoreColor.message(sender,AllString.prefix + AllString.error_no_register));
				return;
			}
			if(isOnline) {
				plugin.getAPI().setValue(onlineTarget, valorSet);
			}else {
				plugin.getAPI().setValue(playername, valorSet);
			}
			Bukkit.getScheduler().runTask(plugin.getInstance(), () ->
					CoreColor.message(sender,AllString.prefix + AllString.value_set.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(valorSet)).replaceAll("<cre>", (valorSet<=1?creditsnamesingular:creditsnameplural))));
		});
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
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		if (args != null && args.length == 1) {
			return CoreTabComplete.onlinePlayers(args[0]);
		}
		return list;
	}

}

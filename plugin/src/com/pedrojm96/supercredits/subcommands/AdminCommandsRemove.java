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
		String valorDebitarString = args[1];
		if(!CoreUtils.isint(valorDebitarString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_remove);
			return true;
		}
		int valorDebitar = Integer.valueOf(valorDebitarString);
		if (valorDebitar <= 0) {
			CoreColor.message(sender, AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender, AllString.prefix + AllString.use_command_remove);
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
				plugin.getAPI().removeValue(onlineTarget, valorDebitar);
			}else {
				plugin.getAPI().removeValue(playername, valorDebitar);
			}
			Bukkit.getScheduler().runTask(plugin.getInstance(), () ->
					CoreColor.message(sender,AllString.prefix + AllString.value_remove.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(valorDebitar)).replaceAll("<cre>", (valorDebitar<=1?creditsnamesingular:creditsnameplural))));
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
		return "supercredits.admin.remove";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		if (args != null && args.length == 1) {
			return CoreTabComplete.onlinePlayers(args[0]);
		}
		return list;
	}

}

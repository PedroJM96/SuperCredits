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
				plugin.getAPI().addValue(onlineTarget, valorPagar);
			}else {
				plugin.getAPI().addValue(playername, valorPagar);
			}
			Bukkit.getScheduler().runTask(plugin.getInstance(), () ->
					CoreColor.message(sender,AllString.prefix + AllString.value_added.replaceAll("<player>", playername).replaceAll("<value>", String.valueOf(valorPagar)).replaceAll("<cre>", (valorPagar<=1?creditsnamesingular:creditsnameplural))));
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
		return "supercredits.admin.add";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		if (args != null && args.length == 1) {
			return CoreTabComplete.onlinePlayers(args[0]);
		}
		return list;
	}

}

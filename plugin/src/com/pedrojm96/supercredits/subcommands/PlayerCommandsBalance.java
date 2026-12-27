package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;




public class PlayerCommandsBalance extends CoreSubCommand{

	private SuperCredits plugin;
	
	public PlayerCommandsBalance(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register player sub-command: balance");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		// TODO Auto-generated method stub
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		Player player = (Player) sender;
		plugin.getAPI().getBalanceAsync(player, balance -> {
			String creditsnameplural = plugin.config.getString("credits-name-plural");
			String creditsnamesingular = plugin.config.getString("credits-name-singular");
			CoreColor.message(player,AllString.prefix + AllString.player_balance.replaceAll("<value>", String.valueOf(balance)).replaceAll("<cre>", (balance<=1?creditsnamesingular:creditsnameplural)));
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
		return "supercredits.player.balance";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

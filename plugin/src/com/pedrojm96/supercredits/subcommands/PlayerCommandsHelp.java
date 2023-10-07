package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;




public class PlayerCommandsHelp extends CoreSubCommand{

	private SuperCredits plugin;
	
	public PlayerCommandsHelp(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register player sub-command: help");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		// TODO Auto-generated method stub
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		Player player = (Player) sender;
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		String comando = plugin.config.getString("command");
		CoreColor.message(sender,"&9&m---------------------------------------------------");
		CoreColor.message(player, AllString.help_command_balance.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_description_balance.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_command_pay.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_description_pay.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_command_top.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_description_top.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_command_shop.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_description_shop.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_command_shops.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
		CoreColor.message(player, AllString.help_description_shops.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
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
		return "supercredits.player.use";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

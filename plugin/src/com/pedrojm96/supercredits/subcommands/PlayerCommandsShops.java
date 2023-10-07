package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;




public class PlayerCommandsShops extends CoreSubCommand{

	private SuperCredits plugin;
	
	public PlayerCommandsShops(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register player sub-command: shops");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		// TODO Auto-generated method stub
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		CoreColor.message(sender, "&9&m---------------------------------------------------");
		for(String tienda : plugin.menus.keySet()) {
			CoreColor.message(sender,"&7[&9&l>&7] " +tienda);
		}
		CoreColor.message(sender, "&9&m---------------------------------------------------");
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
		return "supercredits.player.shops";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

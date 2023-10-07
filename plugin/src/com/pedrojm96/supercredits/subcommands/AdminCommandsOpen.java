package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.data.CoreSQL;
import com.pedrojm96.core.inventory.menu.CoreMenu;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;


public class AdminCommandsOpen extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsOpen(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: open");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		

		if(args.length <= 1) {
			CoreColor.message(sender, AllString.prefix+AllString.use_command_open);
			return true;
		}
		String playername = args[0].toLowerCase();
		if(!plugin.coreData.checkData(CoreSQL.WHERE("name:"+playername.toLowerCase()), "name")) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_register);
			return true;
		}
		
		if((Bukkit.getPlayerExact(playername) == null) || (!Bukkit.getPlayerExact(playername).isOnline())) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_online);
			return true;
		}
		String tienda = args[1];
		if(!plugin.menus.containsKey(tienda.toLowerCase())) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_shop);
			return true;
		}
		CoreMenu menu = plugin.menus.get(tienda.toLowerCase());

		Player player2 = Bukkit.getPlayerExact(playername);
		
		
		
		menu.open(player2);
		CoreColor.message(sender,AllString.prefix + AllString.open_shop.replaceAll("<player>", playername).replaceAll("<shop>", tienda.toLowerCase()));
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
		return "supercredits.admin.open";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		// TODO Auto-generated method stub
		if(args.length == 1) {
			return null;
		}else if(args.length == 2) {
			for(String menuname : plugin.menus.keySet()) {
				if(!args[1].isEmpty() || args[1]!=null) {
					if(menuname.startsWith(args[1]) ){
						list.add(menuname);
					}else {
						continue;
					}
				}else {
					list.add(menuname);
				}
				
			}
		}else {
			return list;
		}
		return (list.isEmpty() ? null: list);
	}

}

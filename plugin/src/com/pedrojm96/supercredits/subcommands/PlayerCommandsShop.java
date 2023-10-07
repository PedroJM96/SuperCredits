package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.inventory.menu.CoreMenu;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;




public class PlayerCommandsShop extends CoreSubCommand{

	private SuperCredits plugin;
	
	public PlayerCommandsShop(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register player sub-command: shop");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		// TODO Auto-generated method stub
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		if(args.length == 0) {
			String comando = plugin.config.getString("command");
			CoreColor.message(sender,AllString.prefix + AllString.use_command_shop.replaceAll("<cmd>", comando));
			return true;
		}
		
		String tienda = args[0];
		
		if(!plugin.menus.containsKey(tienda.toLowerCase())) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_shop);
			return true;
		}
		CoreMenu menu = plugin.menus.get(tienda.toLowerCase());
		
		if(!sender.hasPermission(menu.getPerm())) {
			CoreColor.message(sender,AllString.prefix + AllString.error_shop_no_permission);
			return true;
		}
		Player player = (Player) sender;
		
		
		
		menu.open(player);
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
		return "supercredits.player.shop";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		// TODO Auto-generated method stub
		if(args.length == 1) {
			for(String menuname : plugin.menus.keySet()) {
				if(!args[0].isEmpty() || args[0]!=null) {
					if(menuname.startsWith(args[0]) ){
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

package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.command.CoreTabComplete;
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
		
		String tienda = args[0].toLowerCase();
		
		if(!plugin.menus.containsKey(tienda)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_shop);
			return true;
		}
		CoreMenu menu = plugin.menus.get(tienda);
		Player player = (Player) sender;

		if (menu.getWorlds() != null) {
			boolean allowedWorld = false;
			for (String world : menu.getWorlds()) {
				if (world != null && world.equalsIgnoreCase(player.getWorld().getName())) {
					allowedWorld = true;
					break;
				}
			}
			if (!allowedWorld) {
				CoreColor.message(player, AllString.prefix + AllString.error_no_world);
				return true;
			}
		}

		if (menu.getPerm() != null && !menu.getPerm().isEmpty() && !sender.hasPermission(menu.getPerm())) {
			CoreColor.message(sender,AllString.prefix + AllString.error_shop_no_permission);
			return true;
		}

		if (menu.getSound() != null) {
			player.playSound(player.getLocation(), menu.getSound(), 1.0F, 1.0F);
		}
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
		if (args != null && args.length == 1) {
			return CoreTabComplete.filterPrefix(plugin.menus.keySet(), args[0]);
		}
		return list;
	}

}

package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.command.CoreTabComplete;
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
		String tienda = args[1];
		final Player player2 = Bukkit.getPlayerExact(playername);
		final boolean isOnline = player2 != null && player2.isOnline();
		final CoreMenu menu = plugin.menus.get(tienda.toLowerCase());

		Bukkit.getScheduler().runTaskAsynchronously(plugin.getInstance(), () -> {
			if(!plugin.storage.existsByName(playername)) {
				Bukkit.getScheduler().runTask(plugin.getInstance(), () ->
						CoreColor.message(sender,AllString.prefix + AllString.error_no_register));
				return;
			}
			Bukkit.getScheduler().runTask(plugin.getInstance(), () -> {
				if(!isOnline || !player2.isOnline()) {
					CoreColor.message(sender,AllString.prefix + AllString.error_no_online);
					return;
				}
				if(menu == null) {
					CoreColor.message(sender,AllString.prefix + AllString.error_no_shop);
					return;
				}
				menu.open(player2);
				CoreColor.message(sender,AllString.prefix + AllString.open_shop.replaceAll("<player>", playername).replaceAll("<shop>", tienda.toLowerCase()));
			});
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
		return "supercredits.admin.open";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		if (args == null) {
			return list;
		}
		if (args.length == 1) {
			return CoreTabComplete.onlinePlayers(args[0]);
		} else if (args.length == 2) {
			return CoreTabComplete.filterPrefix(plugin.menus.keySet(), args[1]);
		}
		return list;
	}

}

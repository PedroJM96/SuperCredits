package com.pedrojm96.supercredits.subCommand;

import java.util.List;

import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreConfig;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;



public class AdminCommandsReload extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsReload(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: reload");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		plugin.config = new CoreConfig(plugin,"config",plugin.log,plugin.getResource("config.yml"),true);
		plugin.log.seDebug(plugin.config.getBoolean("debug"));
		plugin.loadMessages();
		AllString.load(plugin.config, plugin.configMessages);
		plugin.configShops = new CoreConfig(plugin,"shops",plugin.log,plugin.getResource("shops.yml"),false);
		plugin.loadMenus();
		plugin.configMysteryBox = new CoreConfig(plugin,"mysterybox",plugin.log,plugin.getResource("mysterybox.yml"),false);
		CoreColor.message(sender,AllString.prefix + AllString.config_loaded);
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
		return "supercredits.admin.reload";
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

package com.pedrojm96.supercredits.subcommands;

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
		plugin.config = new CoreConfig(plugin.getInstance(),"config",plugin.log,plugin.getInstance().getResource("config.yml"),true);
		plugin.log.seDebug(plugin.config.getBoolean("debug"));
		plugin.loadMessages();
		AllString.load(plugin.config, plugin.configMessages);
		plugin.configShops = new CoreConfig(plugin.getInstance(),"shops",plugin.log,plugin.getInstance().getResource("shops.yml"),false);
		plugin.loadMenus();
		plugin.configMysteryBox = new CoreConfig(plugin.getInstance(),"mysterybox",plugin.log,plugin.getInstance().getResource("mysterybox.yml"),false);
		plugin.loadMysteryBoxes();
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

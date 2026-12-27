package com.pedrojm96.supercredits;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CorePluginCommand;





public class PlayerCommand extends CorePluginCommand{

	
	private SuperCredits plugin;
	
	private String command;
	
	private List<String> aliases = new ArrayList<String>();
	

    @Override
	public String getPerm() {
		// TODO Auto-generated method stub
		return "supercredits.player.use";
	}
	
	public PlayerCommand(String command,List<String> aliases, SuperCredits plugin){
		plugin.log.info("Register main player command: "+plugin.config.getString("command"));
		this.plugin = plugin;
		this.command = command;
		this.aliases = aliases;
	}
	

	@Override
	public String getErrorNoPermission() {
		// TODO Auto-generated method stub
		return AllString.prefix + AllString.error_no_permission;
	}

	@Override
	public List<String> getAliases() {
		// TODO Auto-generated method stub
		return this.aliases;
	}

	@Override
	public String getDescription() {
		// TODO Auto-generated method stub
		return "Player "+this.command+" commands.";
	}

	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return this.command;
	}

	@Override
	public String getUsage() {
		// TODO Auto-generated method stub
		return "/"+this.command;
	}

	@Override
	public boolean onCommand(CommandSender sender, String arg1, String[] args) {
		if (!(sender instanceof Player)) {
			CoreColor.message(sender, AllString.prefix + AllString.error_no_console);
			return true;
		}
		Player player = (Player) sender;
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		if (args.length == 0){
			plugin.getAPI().getBalanceAsync(player, balance -> {
				String creditsnamesingular = plugin.config.getString("credits-name-singular");
				CoreColor.message(player,AllString.prefix + AllString.player_balance.replaceAll("<value>", String.valueOf(balance)).replaceAll("<cre>", (balance<=1?creditsnamesingular:creditsnameplural)));
			});
    	}else {
    		String comando = plugin.config.getString("command");
    		CoreColor.message(sender,"&9&m---------------------------------------------------");
    		CoreColor.message(player,AllString.prefix + AllString.help_command_balance.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_description_balance.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_command_pay.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_description_pay.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_command_top.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_description_top.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_command_shop.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_description_shop.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_command_shops.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(player,AllString.prefix + AllString.help_description_shops.replaceAll("<cmd>", comando).replaceAll("<cre>", creditsnameplural));
    		CoreColor.message(sender,"&9&m---------------------------------------------------");
    	}
		return true;
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return arg1;
	}
}

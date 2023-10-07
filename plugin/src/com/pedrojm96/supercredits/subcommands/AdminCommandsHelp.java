package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;


public class AdminCommandsHelp extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsHelp(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: help");
	}
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		
	
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		CoreColor.message(sender,"&9&m---------------------------------------------------");
		CoreColor.message(sender, AllString.help_command_add.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_add.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_command_remove.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_remove.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_command_set.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_set.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_command_open.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_open.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_command_check.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_check.replaceAll("<cre>", creditsnameplural));
		
		CoreColor.message(sender, AllString.help_command_mysterybox_create.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_mysterybox_create.replaceAll("<cre>", creditsnameplural));
		
		CoreColor.message(sender, AllString.help_command_mysterybox_remove.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_mysterybox_remove.replaceAll("<cre>", creditsnameplural));
		
		CoreColor.message(sender, AllString.help_command_reload.replaceAll("<cre>", creditsnameplural));
		CoreColor.message(sender, AllString.help_description_reload.replaceAll("<cre>", creditsnameplural));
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
		return null;
	}

	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

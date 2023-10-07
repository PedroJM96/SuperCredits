package com.pedrojm96.supercredits;

import java.util.Arrays;
import java.util.List;

import org.bukkit.command.CommandSender;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.command.CorePluginCommand;



public class AdminCommand extends CorePluginCommand{

	public AdminCommand(SuperCredits plugin){
		plugin.log.info("Register main admin command: supercredits");
	}
	
	
	@Override
	public boolean onCommand(CommandSender sender, String command, String[] args) {
		// TODO Auto-generated method stub
		CoreColor.message(sender, AllString.prefix+AllString.use_admin_command);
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
		return "supercredits.admin";
	}


	@Override
	public List<String> getAliases() {
		// TODO Auto-generated method stub
		return Arrays.asList("supercreditos","sc");
	}


	@Override
	public String getDescription() {
		// TODO Auto-generated method stub
		return "Main admin SuperCredits commands.";
	}


	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return "supercredits";
	}


	@Override
	public String getUsage() {
		// TODO Auto-generated method stub
		return "/supercredits";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return arg1;
	}

}

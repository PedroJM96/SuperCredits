package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.data.CoreSQL;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;




public class PlayerCommandsPay extends CoreSubCommand{

	private SuperCredits plugin;
	
	public PlayerCommandsPay(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register player sub-command pay");
	}
	
	
	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		// TODO Auto-generated method stub
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		String cmd = plugin.config.getString("command");
		if(args.length <= 1) {
			CoreColor.message(sender,AllString.prefix + AllString.use_command_pay.replaceAll("<cmd>", cmd));
			return true;
		}
		String player2name = args[0];
		
		if(!plugin.coreData.checkData(CoreSQL.WHERE("name:"+player2name.toLowerCase()), "name")) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_register+player2name);
			return true;
		}
		
		if((Bukkit.getPlayerExact(player2name) == null) || (!Bukkit.getPlayerExact(player2name).isOnline())) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_online);
			return true;
		}
		
		
		String valorPagarString = args[1];
		if(!CoreUtils.isint(valorPagarString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_pay.replaceAll("<cmd>", cmd));
			return true;
		}
		Player player1 = (Player) sender;
		
		int valorPagar = Integer.valueOf(valorPagarString);
		
		if(valorPagar<=0) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_pay.replaceAll("<cmd>", cmd));
			return true;
		}
		
		int player1Value = plugin.getAPI().getValue(player1.getName());
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		if(player1Value<valorPagar) {
			CoreColor.message(sender,AllString.prefix + AllString.error_pay_no_value.replaceAll("<cre>", creditsnameplural));
			return true;
		}
		String creditsnamesingular = plugin.config.getString("credits-name-singular");
		if((Bukkit.getPlayerExact(player2name) != null) || (Bukkit.getPlayerExact(player2name).isOnline())) {
			Player player2 = Bukkit.getPlayerExact(player2name);
			plugin.getAPI().addValue(player2, valorPagar);
			CoreColor.message(player2,AllString.prefix + AllString.value_pay.replaceAll("<player>", player1.getName()).replaceAll("<value>", String.valueOf(valorPagar)).replaceAll("<cre>", (valorPagar<=1?creditsnamesingular:creditsnameplural)));
		}else {
			plugin.getAPI().addValue(player2name, valorPagar);
			
		}
		
		plugin.getAPI().removeValue(player1, valorPagar);
		
		CoreColor.message(player1,AllString.prefix + AllString.value_added.replaceAll("<player>", player2name).replaceAll("<value>", String.valueOf(valorPagar)).replaceAll("<cre>", (valorPagar<=1?creditsnamesingular:creditsnameplural)));
		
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
		return "supercredits.player.pay";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		// TODO Auto-generated method stub
		return null;
	}

}

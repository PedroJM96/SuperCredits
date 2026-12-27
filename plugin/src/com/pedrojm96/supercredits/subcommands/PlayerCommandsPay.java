package com.pedrojm96.supercredits.subcommands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.command.CoreTabComplete;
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
		String valorPagarString = args[1];
		if(!CoreUtils.isint(valorPagarString)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_pay.replaceAll("<cmd>", cmd));
			return true;
		}
		Player player1 = (Player) sender;

		if (player1.getName().equalsIgnoreCase(player2name)) {
			CoreColor.message(sender, AllString.prefix + AllString.use_command_pay.replaceAll("<cmd>", cmd));
			return true;
		}
		
		int valorPagar = Integer.valueOf(valorPagarString);
		
		if(valorPagar<=0) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_numb);
			CoreColor.message(sender,AllString.prefix + AllString.use_command_pay.replaceAll("<cmd>", cmd));
			return true;
		}
		
		String creditsnameplural = plugin.config.getString("credits-name-plural");
		String creditsnamesingular = plugin.config.getString("credits-name-singular");
		plugin.getAPI().payAsync(player1, player2name, valorPagar, status -> {
			switch(status) {
			case TARGET_NOT_REGISTERED:
				CoreColor.message(sender,AllString.prefix + AllString.error_no_register+player2name);
				break;
			case TARGET_OFFLINE:
				CoreColor.message(sender,AllString.prefix + AllString.error_no_online);
				break;
			case INSUFFICIENT_FUNDS:
				CoreColor.message(sender,AllString.prefix + AllString.error_pay_no_value.replaceAll("<cre>", creditsnameplural));
				break;
			case SUCCESS:
				Player player2 = Bukkit.getPlayerExact(player2name);
				if(player2 != null && player2.isOnline()) {
					CoreColor.message(player2,AllString.prefix + AllString.value_pay.replaceAll("<player>", player1.getName()).replaceAll("<value>", String.valueOf(valorPagar)).replaceAll("<cre>", (valorPagar<=1?creditsnamesingular:creditsnameplural)));
				}
				CoreColor.message(player1,AllString.prefix + AllString.value_added.replaceAll("<player>", player2name).replaceAll("<value>", String.valueOf(valorPagar)).replaceAll("<cre>", (valorPagar<=1?creditsnamesingular:creditsnameplural)));
				break;
			default:
				break;
			}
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
		return "supercredits.player.pay";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> arg1, String[] arg2) {
		if (arg2 != null && arg2.length == 1) {
			return CoreTabComplete.onlinePlayers(arg2[0]);
		}
		return arg1;
	}

}

package com.pedrojm96.supercredits.subcommands;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.command.CoreSubCommand;
import com.pedrojm96.core.command.CoreTabComplete;
import com.pedrojm96.core.effect.CoreParticleCompat;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;


public class AdminCommandsMysteryBox extends CoreSubCommand{

	
	private SuperCredits plugin;
	
	public AdminCommandsMysteryBox(SuperCredits plugin) {
		this.plugin = plugin;
		this.plugin.log.info("Register admin sub-command: mysterybox");
	}
	

	@Override
	public boolean onSubCommand(CommandSender sender, String[] args) {
		if (!(sender instanceof Player)) {
			CoreColor.message(sender,AllString.prefix + AllString.error_no_console);
       	 	return true;
		}
		if(args.length <= 0) {
			CoreColor.message(sender, AllString.prefix+AllString.use_command_mysterybox_create);
			CoreColor.message(sender, AllString.prefix+AllString.use_command_mysterybox_remove);
			return true;
		}
		Player player = (Player)sender;
		if(args[0].equalsIgnoreCase("create")) {
			if(args.length <= 1) {
				CoreColor.message(sender, AllString.prefix+AllString.use_command_mysterybox_create);
				return true;
			}
			
			if (player.getLocation().subtract(0.0D, 1.0D, 0.0D).getBlock().getType() == Material.AIR) {
				CoreColor.message(sender, AllString.prefix+AllString.error_no_chest);
				return true;
			}
			Material bl = player.getLocation().getBlock().getType();
			if(!(bl == Material.CHEST || bl == Material.ENDER_CHEST || bl == Material.TRAPPED_CHEST)) {
				CoreColor.message(sender, AllString.prefix+AllString.error_no_chest);
				return true;
			}
			String name = String.valueOf(args[1]).toLowerCase();
			
			
			Location local = new Location(player.getLocation().getWorld(), player.getLocation().getBlockX(), player.getLocation().getBlockY(), player.getLocation().getBlockZ());
			if(plugin.configMysteryBox.isSet("locations") && plugin.configMysteryBox.getConfigurationSection("locations") != null) {
				ConfigurationSection section = plugin.configMysteryBox.getConfigurationSection("locations");
				Set<String> key = section.getKeys(false);
				boolean aready= false;
				for (String nodo : key){
					if(name.equals(nodo)) {
						 aready = true;
						 break;
					}  
				}
				if(aready){
					CoreColor.message(sender, AllString.prefix+AllString.error_already_mysterybox_name);
					return true;
				}
				
				boolean aready2= false;
				for (String nodo : key){
					Location loc = new Location(Bukkit.getServer().getWorld(plugin.configMysteryBox.getString("locations." + nodo + ".world")), plugin.configMysteryBox.getInt("locations." + nodo + ".x"), plugin.configMysteryBox.getInt("locations." + nodo + ".y"), plugin.configMysteryBox.getInt("locations." + nodo + ".z"));
					 if (local.equals(loc)){
						 aready2 = true;
						 break;
					 }
					  
				}
				if(aready2){
					CoreColor.message(sender, AllString.prefix+AllString.error_already_mysterybox);
					return true;
				}
				plugin.configMysteryBox.set("locations." + name +".world", local.getWorld().getName());
				plugin.configMysteryBox.set("locations." +name +".x", Integer.valueOf((int) local.getBlockX()));
				plugin.configMysteryBox.set("locations." +name +".y", Integer.valueOf((int) local.getBlockY()));
				plugin.configMysteryBox.set("locations." +name +".z", Integer.valueOf((int) local.getBlockZ()));
				
				plugin.configMysteryBox.silenSave();
				plugin.loc.put(name, local);
				plugin.runblockid.put(name, Arrays.asList(CoreParticleCompat.playCircle(plugin.getInstance(), local, 2, 10, "PORTAL"), CoreParticleCompat.playCircle(plugin.getInstance(), local, 1.5, 10, "LAVA")));
				ArmorStand as = (ArmorStand)player.getWorld().spawnEntity(local.clone().add(0.5D, -0.7D, 0.5D), EntityType.ARMOR_STAND);
				as.setGravity(false);
				if(plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")){
					as.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram"), player));
					as.setCustomNameVisible(true);
				}
				as.setVisible(false);
				CoreColor.message(sender, AllString.prefix+AllString.mysterybox_created);
				return true;
			}
			
			plugin.configMysteryBox.set("locations." + name +".world", local.getWorld().getName());
			plugin.configMysteryBox.set("locations." +name +".x", Integer.valueOf((int) local.getBlockX()));
			plugin.configMysteryBox.set("locations." +name +".y", Integer.valueOf((int) local.getBlockY()));
			plugin.configMysteryBox.set("locations." +name +".z", Integer.valueOf((int) local.getBlockZ()));
			
			plugin.configMysteryBox.silenSave();
			plugin.loc.put(name, local);
			plugin.runblockid.put(name, Arrays.asList(CoreParticleCompat.playCircle(plugin.getInstance(), local, 2, 10, "PORTAL"), CoreParticleCompat.playCircle(plugin.getInstance(), local, 1.5, 10, "LAVA")));
			ArmorStand as = (ArmorStand)player.getWorld().spawnEntity(local.clone().add(0.5D, -0.7D, 0.5D), EntityType.ARMOR_STAND);
			as.setGravity(false);
			if(plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")){
				as.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram"), player));
				as.setCustomNameVisible(true);
			}
			as.setVisible(false);
			CoreColor.message(sender, AllString.prefix+AllString.mysterybox_created);
			return true;
		}
		
		if(args[0].equalsIgnoreCase("remove")) {
			if(args.length <= 1) {
				CoreColor.message(sender, AllString.prefix+AllString.use_command_mysterybox_remove);
				return true;
			}
			String name = String.valueOf(args[1]).toLowerCase();
			if(plugin.configMysteryBox.contains("locations." +name)){
				plugin.configMysteryBox.setNull("locations." +name);
				plugin.configMysteryBox.silenSave();
				Location savedLoc = plugin.loc.remove(name);
				if (savedLoc != null && savedLoc.getWorld() != null) {
					for(Entity et: savedLoc.getChunk().getEntities()){
						if(et.getLocation().equals(savedLoc.clone().add(0.5D, -0.7D, 0.5D))){
							et.remove();
						}
					}
				}
				List<Integer> taskIds = plugin.runblockid.remove(name);
				if (taskIds != null) {
					for(Integer ide : taskIds) {
						if (ide != null) {
							CoreParticleCompat.cancel(ide.intValue());
						}
					}
				}
				CoreColor.message(sender, AllString.prefix+AllString.mysterybox_remove);
			}else{
				CoreColor.message(sender, AllString.prefix+AllString.error_no_mysterybox);
			}
			return true;
		}
		CoreColor.message(sender, AllString.prefix+AllString.use_command_mysterybox_create);
		CoreColor.message(sender, AllString.prefix+AllString.use_command_mysterybox_remove);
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
		return "supercredits.admin.mysterybox";
	}


	@Override
	public List<String> onCustomTabComplete(CommandSender arg0, List<String> list, String[] args) {
		if (args == null) {
			return list;
		}
		if (args.length == 1) {
			return CoreTabComplete.filterPrefix(Arrays.asList("create", "remove"), args[0]);
		} else if (args.length == 2) {
			if (args[0] != null && args[0].equalsIgnoreCase("remove")) {
				ConfigurationSection locSection = plugin.configMysteryBox.getConfigurationSection("locations");
				if (locSection == null) {
					return list;
				}
				return CoreTabComplete.filterPrefix(locSection.getKeys(false), args[1]);
			}
			return list;
		}
		return list;
	}

}

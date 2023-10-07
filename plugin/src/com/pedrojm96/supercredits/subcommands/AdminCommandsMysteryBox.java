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
import com.pedrojm96.core.effect.CoreBlockParticles;
import com.pedrojm96.supercredits.AllString;
import com.pedrojm96.supercredits.SuperCredits;

import xyz.xenondevs.particle.ParticleEffect;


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
						 aready = true;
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
				plugin.runblockid.put(name, Arrays.asList(CoreBlockParticles.playCircle(local, 2, 10, ParticleEffect.PORTAL, plugin.getInstance()),CoreBlockParticles.playCircle(local, 1.5, 10, ParticleEffect.LAVA, plugin.getInstance())));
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
			plugin.runblockid.put(name, Arrays.asList(CoreBlockParticles.playCircle(local, 2, 10,ParticleEffect.PORTAL, plugin.getInstance()),CoreBlockParticles.playCircle(local, 1.5, 10, ParticleEffect.LAVA, plugin.getInstance())));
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
				for(Entity et: plugin.loc.get(name).getChunk().getEntities()){
					if(et.getLocation().equals(plugin.loc.get(name).clone().add(0.5D, -0.7D, 0.5D))){
						et.remove();
					}
				}
				plugin.loc.remove(name);
				for(Integer ide : plugin.runblockid.get(name)) {
					if (ide != null) {
				    	Bukkit.getScheduler().cancelTask(ide.intValue());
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
		// TODO Auto-generated method stub
		if(args.length == 1) {
			if(!args[0].isEmpty() || args[0]!=null) {
				if("create".startsWith(args[0])) {
					list.add("create");
				}
				if("remove".startsWith(args[0])) {
					list.add("remove");
				}
			}else {
				list.add("create");
				list.add("remove");
			}
			return list;
		}else if(args.length == 2) {
			if(args[0].equalsIgnoreCase("create")) {
				return list;
			}else if(args[0].equalsIgnoreCase("remove")) {
				
				Set<String> k =  plugin.configMysteryBox.getConfigurationSection("locations").getKeys(false);
				if (k == null || k.isEmpty()||k.size()== 0){
					return list;
				} 
				for(String s : k) {
					if(!args[1].isEmpty() || args[1]!=null) {
						if(s.startsWith(args[1]) ){
							list.add(s);
						}else {
							continue;
						}
					}else {
						list.add(s);
					}
				}
				return list;
			}else {
				return list;
			}
			
		}
		return list;
	}

}

package com.pedrojm96.supercredits;

import java.lang.reflect.Field;
import java.util.Base64;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.pedrojm96.core.CoreMaterial;
import com.pedrojm96.core.CoreVariables;


public class OpeningEffects {
	
	
	@SuppressWarnings("deprecation")
	public static void OpenLava(Location location,Player player,String name, SuperCredits plugin) {
		for(Entity entida: location.getChunk().getEntities()) {
			if(entida.getType().equals(EntityType.ARMOR_STAND) && misteryLocationEquals(entida.getLocation(),location.clone().add(0.5D, -0.7D, 0.5D)) ) {
				ArmorStand entidaLocal = (ArmorStand) entida;
				entidaLocal.teleport(location.clone().add(0.5D, -0.7D, 0.5D));
				entidaLocal.setGravity(false);
				if(plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")){
					entidaLocal.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram-open"), player));
					entidaLocal.setCustomNameVisible(true);
				}
				entidaLocal.setHelmet(createfloa(plugin));
				new OpenLavaRun(plugin,location,entidaLocal,player,name).runTaskTimer(plugin.getInstance(), 0L, 1L);
			}
			break;
		}
	}
	
	
	@SuppressWarnings("deprecation")
	public static void OpenDefault(Location location,Player player,String name, SuperCredits plugin) {
		for(Entity entida: location.getChunk().getEntities()) {
			
			if(entida.getType().equals(EntityType.ARMOR_STAND) && misteryLocationEquals(entida.getLocation(),location.clone().add(0.5D, -0.7D, 0.5D)) ) {
				
				ArmorStand entidaLocal = (ArmorStand) entida;
				
				entidaLocal.teleport(location.clone().add(0.5D, 3.65D, 0.5D));
				entidaLocal.setGravity(false);
				if(plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")){
					entidaLocal.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram-open"), player));
					entidaLocal.setCustomNameVisible(true);
				}
				entidaLocal.setHelmet(createfloa(plugin));
				new OpenDefaultRun(plugin,location,entidaLocal,player,name).runTaskTimer(plugin.getInstance(), 0L, 1L);
				break;
			}
			
		}
	}
	
	
	public static boolean misteryLocationEquals(Location loc_box , Location loc_click) {
		if(  (loc_box.getX() == loc_click.getX()) && (loc_box.getZ() == loc_click.getZ())   ) {
			return true;
		}else {
			return false;
		}
	}
	
	
	
	@SuppressWarnings("deprecation")
	public static ItemStack createfloa(SuperCredits plugin){
		if(plugin.configMysteryBox.getBoolean("mysterybox-skin.enable")){
			
			
			
			ItemStack w = new ItemStack(CoreMaterial.getMaterial("PLAYER_HEAD","SKULL_ITEM"),1,(short)3);
			SkullMeta skullMeta = (SkullMeta) w.getItemMeta();
			String skin = plugin.configMysteryBox.getString("mysterybox-skin.skin");
			if(skin.contains("url:")){
				String localString = skin;
	    		String url = localString.split("url:")[1].trim();
	    	
	    		GameProfile profile = new GameProfile(UUID.randomUUID(), null);
	            byte[] encodedData = Base64.getEncoder().encode(String.format("{textures:{SKIN:{url:\"%s\"}}}", url).getBytes());
	            profile.getProperties().put("textures", new Property("textures", new String(encodedData)));
	            Field profileField = null;
	            try {
	                profileField = skullMeta.getClass().getDeclaredField("profile");
	               
	            } catch (NoSuchFieldException el) {
	                el.printStackTrace();
	            }
	            profileField.setAccessible(true);
	            try {
					profileField.set(skullMeta, profile);
				} catch (IllegalArgumentException | IllegalAccessException e) {
					
					e.printStackTrace();
				}
			}else if(skin.contains("textures:")) {
				 String localString = skin;
				 String textures = localString.split("textures:")[1].trim();
				 GameProfile profile = new GameProfile(UUID.randomUUID(), null);
		            
				 profile.getProperties().put("textures", new Property("textures", new String(textures)));
				 Field profileField = null;
				 try {
					 profileField = skullMeta.getClass().getDeclaredField("profile");
					 profileField.setAccessible(true);
					 profileField.set(skullMeta, profile);
				 } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e1) {
		                e1.printStackTrace();
				 }
			}else{
				skullMeta.setOwner(skin);
			}
			w.setItemMeta(skullMeta);
			return w;
		}
		
		ItemStack i = new ItemStack(Material.ENDER_CHEST,1,(short)0);
		return i;
	}
	
	
}

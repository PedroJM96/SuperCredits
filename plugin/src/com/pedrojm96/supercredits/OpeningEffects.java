package com.pedrojm96.supercredits;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.inventory.CoreSkullCompat;

public class OpeningEffects {

	public static void OpenLava(Location location, Player player, String name, SuperCredits plugin) {
		for (Entity entida : location.getChunk().getEntities()) {
			if (entida.getType().equals(EntityType.ARMOR_STAND)
					&& misteryLocationEquals(entida.getLocation(), location.clone().add(0.5D, -0.7D, 0.5D))) {
				ArmorStand entidaLocal = (ArmorStand) entida;
				entidaLocal.teleport(location.clone().add(0.5D, -0.7D, 0.5D));
				entidaLocal.setGravity(false);
				if (plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")) {
					entidaLocal.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram-open"), player));
					entidaLocal.setCustomNameVisible(true);
				}
				entidaLocal.setHelmet(createfloa(plugin));
				new OpenLavaRun(plugin, location, entidaLocal, player, name).runTaskTimer(plugin.getInstance(), 0L, 1L);
				break;
			}
		}
	}

	public static void OpenDefault(Location location, Player player, String name, SuperCredits plugin) {
		for (Entity entida : location.getChunk().getEntities()) {
			if (entida.getType().equals(EntityType.ARMOR_STAND)
					&& misteryLocationEquals(entida.getLocation(), location.clone().add(0.5D, -0.7D, 0.5D))) {
				ArmorStand entidaLocal = (ArmorStand) entida;
				entidaLocal.teleport(location.clone().add(0.5D, 3.65D, 0.5D));
				entidaLocal.setGravity(false);
				if (plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")) {
					entidaLocal.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram-open"), player));
					entidaLocal.setCustomNameVisible(true);
				}
				entidaLocal.setHelmet(createfloa(plugin));
				new OpenDefaultRun(plugin, location, entidaLocal, player, name).runTaskTimer(plugin.getInstance(), 0L, 1L);
				break;
			}
		}
	}

	public static boolean misteryLocationEquals(Location loc_box, Location loc_click) {
		return (loc_box.getX() == loc_click.getX()) && (loc_box.getZ() == loc_click.getZ());
	}

	public static ItemStack createfloa(SuperCredits plugin) {
		if (!plugin.configMysteryBox.getBoolean("mysterybox-skin.enable")) {
			return new ItemStack(Material.ENDER_CHEST, 1);
		}
		return CoreSkullCompat.createSkull(plugin.configMysteryBox.getString("mysterybox-skin.skin"), plugin.loader);
	}
}

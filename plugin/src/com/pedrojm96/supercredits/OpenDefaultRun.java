package com.pedrojm96.supercredits;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.effect.CoreFirework;
import com.pedrojm96.core.effect.CoreParticleCompat;
import com.pedrojm96.core.effect.CoreSoundCompat;

public class OpenDefaultRun extends BukkitRunnable {

	private int step = 0;
	private int times = 0;
	private int time2 = 0;

	private final ArmorStand armor_stand;
	private final Location origenlocation;
	private final String name;
	private final Player player;
	private final SuperCredits plugin;

	public OpenDefaultRun(SuperCredits plugin, Location location, ArmorStand armor_stand, Player player, String name) {
		this.plugin = plugin;
		this.armor_stand = armor_stand;
		this.origenlocation = location;
		this.name = name;
		this.player = player;
	}

	private void playSound(String soundName, float volume, float pitch) {
		Sound sound = CoreSoundCompat.resolve(soundName);
		if (sound != null) {
			this.armor_stand.getWorld().playSound(this.armor_stand.getLocation(), sound, volume, pitch);
		}
	}

	@Override
	public void run() {
		if (!this.plugin.rum.containsKey(this.name)) {
			if (this.plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")) {
				this.armor_stand.setCustomName(CoreColor.colorCodes(this.plugin.configMysteryBox.getString("mysterybox-hologram")));
				this.armor_stand.setCustomNameVisible(true);
			}
			this.armor_stand.setHelmet(new ItemStack(Material.AIR));
			this.armor_stand.teleport(this.origenlocation.clone().add(0.5D, -0.7D, 0.5D));
			cancel();
			return;
		}

		// Falling animation
		if (this.step <= 60) {
			CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "ENCHANTMENT_TABLE", 1, 0, 0, 0, 2);
			CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "REDSTONE", 1, 0, 0, 0, 2);
			ParticleAnimation.NOTE.Spiral(this.armor_stand.getEyeLocation(), this.time2);

			this.armor_stand.teleport(this.armor_stand.getLocation().subtract(0.0D, 0.07D, 0.0D));
			if (this.time2 == 0) {
				this.time2 = 16;
			}
			this.time2 -= 1;
		}

		// Falling sounds
		if (this.step <= 90) {
			if (this.times == 4) {
				playSound("NOTE_BASS_GUITAR", 1.0F, 0.7F);
			}
			if (this.times == 8) {
				playSound("NOTE_BASS_GUITAR", 1.0F, 0.7F);
				playSound("NOTE_STICKS", 1.0F, 1.0F);
				this.times = 0;
			}
		}

		// Touchdown sound sequence
		if (this.step == 70) {
			new BukkitRunnable() {
				int step3 = 0;
				float pitch = 1.0F;

				@Override
				public void run() {
					this.step3 += 1;
					this.pitch = (float) (this.pitch + 0.03D);
					if (this.step3 <= 8) {
						playSound("FIREWORK_TWINKLE2", 1.0F, this.pitch);
					} else {
						cancel();
					}
				}
			}.runTaskTimer(this.plugin.getInstance(), 0L, 3L);
		}

		// Explosion
		if (this.step == 120) {
			CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "SMOKE_LARGE", 1, 0, 0, 0, 5);
			for (int i = 0; i < 15; i++) {
				CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "EXPLOSION_NORMAL", 1, 0, 0, 0, 5);
				CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "LAVA", 1, 0, 0, 0, 5);
			}
			playSound("EXPLODE", 1.0F, 1.0F);
		}

		// Post-explosion firework
		if (this.step == 160) {
			playSound("CHICKEN_EGG_POP", 1.0F, 1.0F);
			final Firework localFirework = CoreFirework.spawnRandom(this.armor_stand.getLocation().add(0.0D, 1.0D, 0.0D));
			if (localFirework != null) {
				this.plugin.getInstance().getServer().getScheduler().scheduleSyncDelayedTask(this.plugin.getInstance(), () -> {
					localFirework.detonate();
				}, 2L);
			}
		}

		// Trailing particles before finishing
		if (this.step >= 160) {
			CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "EXPLOSION_NORMAL", 1, 0, 0, 0, 5);
			CoreParticleCompat.spawn(this.armor_stand.getEyeLocation(), "CRIT", 1, 0, 0, 0, 2);
		}

		// Finish animation
		if (this.step >= 200) {
			if (this.plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")) {
				this.armor_stand.setCustomName(CoreVariables.replace(this.plugin.configMysteryBox.getString("mysterybox-hologram"), this.player));
				this.armor_stand.setCustomNameVisible(true);
			}
			this.armor_stand.setHelmet(new ItemStack(Material.AIR));
			this.armor_stand.teleport(this.origenlocation.clone().add(0.5D, -0.7D, 0.5D));
			this.plugin.rum.remove(this.name);

			playSound("SUCCESSFUL_HIT", 1.0F, 1.0F);

			Utils.getRewar(this.player, this.plugin);
			Utils.forFirework(this.player, this.plugin.getInstance());
			cancel();
		}

		this.step += 1;
		this.times += 1;
	}
}

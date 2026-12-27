package com.pedrojm96.supercredits;

import java.util.List;
import java.util.Random;
import java.util.Set;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.command.CoreExecuteComands;
import com.pedrojm96.core.effect.CoreFirework;
import com.pedrojm96.core.effect.CoreTitles;

public class Utils {

	public static BukkitTask rundatasql(SuperCredits plugin) {
		return new BukkitRunnable() {
			@Override
			public void run() {
				plugin.getAPI().refreshCachedPlayersFromStorage();
			}
		}.runTaskTimerAsynchronously(plugin.getInstance(), 5000L, 5000L);
	}

	public static void fireword(Player p) {
		if (p != null) {
			CoreFirework.spawnRandom(p.getLocation());
		}
	}

	public static void forFirework(final Player p, JavaPlugin plugin) {
		for (int i = 0; i < 5; i++) {
			int m = i * 10;
			plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> fireword(p), m);
		}
	}

	public static void executeCommands(Player p, List<String> c, SuperCredits plugin) {
		if ((c != null) && (c.size() > 0)) {
			for (String s : c) {
				CoreExecuteComands co = new CoreExecuteComands(p, s, plugin.getInstance(), AllString.prefix);
				co.execute();
			}
		}
	}

	public static void getRewar(Player p, SuperCredits plugin) {
		if (!plugin.configMysteryBox.isSet("reward")) {
			return;
		}
		ConfigurationSection section = plugin.configMysteryBox.getConfigurationSection("reward");
		Set<String> key = section.getKeys(false);
		int chances = 0;
		for (String nodo : key) {
			ConfigurationSection nodos = section.getConfigurationSection(nodo);
			chances = chances + nodos.getInt("chance");
		}
		Random rnd = new Random();
		int ram = (int) (rnd.nextDouble() * chances + 0);
		int antc = 0;
		int inic = 0;
		for (String nodo : key) {
			ConfigurationSection nodos = section.getConfigurationSection(nodo);
			antc = antc + nodos.getInt("chance");
			if ((ram >= inic) && (ram < antc)) {
				if ((nodos.isSet("commands")) && (nodos.isList("commands"))) {
					List<String> cs = nodos.getStringList("commands");
					executeCommands(p, cs, plugin);
					String rw = nodos.getString("name");
					CoreTitles.sendTitles(p, 20, 50, 20,
							CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-title").replaceAll("<reward>", rw), p),
							CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-subtitle"), p));
				}
				break;
			}
			inic = inic + nodos.getInt("chance");
		}
	}
}

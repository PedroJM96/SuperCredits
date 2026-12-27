package com.pedrojm96.supercredits.hook;

import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;

import com.pedrojm96.supercredits.SuperCredits;
import com.pedrojm96.supercredits.SuperCreditsVaul;

import net.milkbowl.vault.economy.Economy;

/**
 * Isolated bridge for registering SuperCredits as a Vault {@link Economy} provider.
 * Keeps direct Vault imports out of {@link SuperCredits} so servers without Vault
 * never fail with {@link NoClassDefFoundError}.
 */
public final class VaultEconomyBridge {

	private static SuperCreditsVaul registeredProvider;

	private VaultEconomyBridge() {
	}

	public static void registerEconomy(SuperCredits plugin) {
		SuperCreditsVaul provider = new SuperCreditsVaul(plugin);
		Bukkit.getServicesManager().register(Economy.class, provider, plugin.getInstance(), ServicePriority.Low);
		registeredProvider = provider;
	}

	public static void unregisterEconomy() {
		if (registeredProvider != null) {
			Bukkit.getServicesManager().unregister(Economy.class, registeredProvider);
			registeredProvider = null;
		}
	}
}

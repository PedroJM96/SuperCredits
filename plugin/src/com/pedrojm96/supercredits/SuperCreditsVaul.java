package com.pedrojm96.supercredits;

import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;

public class SuperCreditsVaul implements Economy {

	private final SuperCredits plugin;

	public SuperCreditsVaul(SuperCredits plugin) {
		this.plugin = plugin;
	}

	private static boolean isValidPlayer(OfflinePlayer player) {
		return player != null && player.getName() != null && !player.getName().trim().isEmpty();
	}

	@Override
	public EconomyResponse bankBalance(String arg0) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse bankDeposit(String arg0, double arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse bankHas(String arg0, double arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse bankWithdraw(String arg0, double arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse createBank(String arg0, String arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse createBank(String arg0, OfflinePlayer arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean createPlayerAccount(String playerName) {
		if (playerName == null || playerName.trim().isEmpty()) {
			return false;
		}
		Player online = Bukkit.getPlayerExact(playerName);
		if (online != null) {
			return createPlayerAccount(online);
		}
		if (this.plugin.storage.existsByName(playerName)) {
			return true;
		}
		OfflinePlayer offline = Bukkit.getOfflinePlayer(playerName);
		if (offline == null || offline.getUniqueId() == null) {
			return false;
		}
		this.plugin.storage.loadOrCreateAccount(
				offline.getUniqueId(),
				playerName,
				this.plugin.config.getInt("default-balance"));
		return true;
	}

	@Override
	public boolean createPlayerAccount(OfflinePlayer player) {
		if (!isValidPlayer(player) || player.getUniqueId() == null) {
			return false;
		}
		if (this.plugin.getAPI().isCached(player.getUniqueId())) {
			return true;
		}
		int balance = this.plugin.storage.loadOrCreateAccount(
				player.getUniqueId(),
				player.getName(),
				this.plugin.config.getInt("default-balance"));
		if (player.isOnline()) {
			this.plugin.getAPI().cache.put(player.getUniqueId(), balance);
		}
		return true;
	}

	@Override
	public boolean createPlayerAccount(String arg0, String arg1) {
		return createPlayerAccount(arg0);
	}

	@Override
	public boolean createPlayerAccount(OfflinePlayer arg0, String arg1) {
		return createPlayerAccount(arg0);
	}

	@Override
	public String currencyNamePlural() {
		return this.plugin.config.getString("credits-name-plural");
	}

	@Override
	public String currencyNameSingular() {
		return this.plugin.config.getString("credits-name-singular");
	}

	@Override
	public EconomyResponse deleteBank(String arg0) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse depositPlayer(String playerName, double amount) {
		if (playerName == null || playerName.trim().isEmpty()) {
			return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.FAILURE, "Invalid player name.");
		}
		if (amount < 0.0D) {
			return new EconomyResponse(0.0D, getBalance(playerName), EconomyResponse.ResponseType.FAILURE, "Cannot deposit negative amounts.");
		}
		int credits = (int) amount;
		Player online = Bukkit.getPlayerExact(playerName);
		int newBalance = (online != null && online.isOnline())
				? this.plugin.getAPI().addValue(online, credits)
				: this.plugin.getAPI().addValue(playerName, credits);
		return new EconomyResponse(credits, newBalance, EconomyResponse.ResponseType.SUCCESS, null);
	}

	@Override
	public EconomyResponse depositPlayer(OfflinePlayer player, double amount) {
		if (!isValidPlayer(player)) {
			return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.FAILURE, "Invalid player.");
		}
		return depositPlayer(player.getName(), amount);
	}

	@Override
	public EconomyResponse depositPlayer(String playerName, String worldName, double amount) {
		return depositPlayer(playerName, amount);
	}

	@Override
	public EconomyResponse depositPlayer(OfflinePlayer player, String worldName, double amount) {
		return depositPlayer(player, amount);
	}

	@Override
	public String format(double amount) {
		int points = (int) amount;
		return points + " " + (points == 1 ? currencyNameSingular() : currencyNamePlural());
	}

	@Override
	public int fractionalDigits() {
		return 0;
	}

	@Override
	public double getBalance(String playerName) {
		if (playerName == null || playerName.trim().isEmpty()) {
			return 0.0D;
		}
		if (this.plugin.getAPI().isCached(playerName)) {
			return this.plugin.getAPI().getCacheValue(playerName);
		}
		return this.plugin.getAPI().getValue(playerName);
	}

	@Override
	public double getBalance(OfflinePlayer player) {
		if (!isValidPlayer(player)) {
			return 0.0D;
		}
		if (player.getUniqueId() != null && this.plugin.getAPI().isCached(player.getUniqueId())) {
			return this.plugin.getAPI().getCacheValue(player.getUniqueId());
		}
		return getBalance(player.getName());
	}

	@Override
	public double getBalance(String playerName, String worldName) {
		return getBalance(playerName);
	}

	@Override
	public double getBalance(OfflinePlayer player, String worldName) {
		return getBalance(player);
	}

	@Override
	public List<String> getBanks() {
		return Collections.emptyList();
	}

	@Override
	public String getName() {
		return this.plugin.getInstance().getName();
	}

	@Override
	public boolean has(String playerName, double amount) {
		if (playerName == null || playerName.trim().isEmpty() || amount < 0.0D) {
			return false;
		}
		return getBalance(playerName) >= amount;
	}

	@Override
	public boolean has(OfflinePlayer player, double amount) {
		if (!isValidPlayer(player) || amount < 0.0D) {
			return false;
		}
		return getBalance(player) >= amount;
	}

	@Override
	public boolean has(String playerName, String worldName, double amount) {
		return has(playerName, amount);
	}

	@Override
	public boolean has(OfflinePlayer player, String worldName, double amount) {
		return has(player, amount);
	}

	@Override
	public boolean hasAccount(String playerName) {
		if (playerName == null || playerName.trim().isEmpty()) {
			return false;
		}
		if (this.plugin.getAPI().isCached(playerName)) {
			return true;
		}
		return this.plugin.storage.existsByName(playerName);
	}

	@Override
	public boolean hasAccount(OfflinePlayer player) {
		if (!isValidPlayer(player)) {
			return false;
		}
		if (player.getUniqueId() != null && this.plugin.getAPI().isCached(player.getUniqueId())) {
			return true;
		}
		return hasAccount(player.getName());
	}

	@Override
	public boolean hasAccount(String playerName, String worldName) {
		return hasAccount(playerName);
	}

	@Override
	public boolean hasAccount(OfflinePlayer player, String worldName) {
		return hasAccount(player);
	}

	@Override
	public boolean hasBankSupport() {
		return false;
	}

	@Override
	public EconomyResponse isBankMember(String arg0, String arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse isBankMember(String arg0, OfflinePlayer arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse isBankOwner(String arg0, String arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public EconomyResponse isBankOwner(String arg0, OfflinePlayer arg1) {
		return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
	}

	@Override
	public boolean isEnabled() {
		return this.plugin.getInstance().isEnabled();
	}

	@Override
	public EconomyResponse withdrawPlayer(String playerName, double amount) {
		if (playerName == null || playerName.trim().isEmpty()) {
			return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.FAILURE, "Invalid player name.");
		}
		if (amount < 0.0D) {
			return new EconomyResponse(0.0D, getBalance(playerName), EconomyResponse.ResponseType.FAILURE, "Cannot withdraw negative amounts.");
		}
		int credits = (int) amount;
		Player online = Bukkit.getPlayerExact(playerName);
		if (online != null && online.isOnline() && this.plugin.getAPI().isCached(online.getUniqueId())) {
			if (!this.plugin.getAPI().trySpend(online, credits)) {
				return new EconomyResponse(0.0D, this.plugin.getAPI().getCacheValue(online), EconomyResponse.ResponseType.FAILURE, "Insufficient funds.");
			}
			return new EconomyResponse(credits, this.plugin.getAPI().getCacheValue(online), EconomyResponse.ResponseType.SUCCESS, null);
		}
		int current = (int) getBalance(playerName);
		if (current < credits) {
			return new EconomyResponse(0.0D, current, EconomyResponse.ResponseType.FAILURE, "Insufficient funds.");
		}
		int newBalance = this.plugin.getAPI().removeValue(playerName, credits);
		return new EconomyResponse(credits, newBalance, EconomyResponse.ResponseType.SUCCESS, null);
	}

	@Override
	public EconomyResponse withdrawPlayer(OfflinePlayer player, double amount) {
		if (!isValidPlayer(player)) {
			return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.FAILURE, "Invalid player.");
		}
		return withdrawPlayer(player.getName(), amount);
	}

	@Override
	public EconomyResponse withdrawPlayer(String playerName, String worldName, double amount) {
		return withdrawPlayer(playerName, amount);
	}

	@Override
	public EconomyResponse withdrawPlayer(OfflinePlayer player, String worldName, double amount) {
		return withdrawPlayer(player, amount);
	}
}

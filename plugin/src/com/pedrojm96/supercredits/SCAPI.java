package com.pedrojm96.supercredits;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.cache.CoreAsyncTtlCache;
import com.pedrojm96.supercredits.storage.CreditsStorage;
import com.pedrojm96.supercredits.storage.TopEntry;

public class SCAPI {

	public enum PayStatus {
		SUCCESS,
		TARGET_NOT_REGISTERED,
		TARGET_OFFLINE,
		INSUFFICIENT_FUNDS
	}

	private static final long TOP_CACHE_TTL_MS = 45_000L;

	private final SuperCredits plugin;
	private final CreditsStorage storage;

	public final ConcurrentHashMap<UUID, Integer> cache = new ConcurrentHashMap<UUID, Integer>();
	private final ConcurrentHashMap<String, UUID> nameToUuid = new ConcurrentHashMap<String, UUID>();
	private final Set<UUID> onlineUuids = ConcurrentHashMap.newKeySet();

	private final CoreAsyncTtlCache<List<TopEntry>> topCache;

	public SCAPI(SuperCredits plugin) {
		this.plugin = plugin;
		this.storage = plugin.storage;
		this.topCache = new CoreAsyncTtlCache<List<TopEntry>>(
				plugin.getInstance(),
				TOP_CACHE_TTL_MS,
				() -> Collections.unmodifiableList(this.storage.getTop(10)));
	}

	private static String normalizeName(String playername) {
		return playername == null ? "" : playername.trim().toLowerCase(Locale.ROOT);
	}

	private void runOnMainThread(Runnable task) {
		CoreUtils.runSync(this.plugin.getInstance(), task);
	}

	private void fireCreditsChangeEvent(UUID uuid, String fallbackName, int newBalance) {
		runOnMainThread(() -> {
			Player online = (uuid != null) ? Bukkit.getPlayer(uuid) : Bukkit.getPlayerExact(fallbackName);
			CreditsChangeEvent evt = (online != null)
					? new CreditsChangeEvent(online, newBalance)
					: new CreditsChangeEvent(fallbackName != null ? fallbackName : "", newBalance);
			Bukkit.getPluginManager().callEvent(evt);
		});
	}

	private UUID resolveCachedUuid(String playername) {
		String key = normalizeName(playername);
		if (key.isEmpty()) {
			return null;
		}
		UUID uuid = this.nameToUuid.get(key);
		if (uuid != null) {
			return uuid;
		}
		Player online = Bukkit.getPlayerExact(playername);
		if (online != null) {
			UUID onlineId = online.getUniqueId();
			this.nameToUuid.put(key, onlineId);
			return onlineId;
		}
		return null;
	}

	public boolean isCached(UUID uuid) {
		return uuid != null && this.cache.containsKey(uuid);
	}

	public boolean isCached(String playername) {
		UUID uuid = resolveCachedUuid(playername);
		return uuid != null && this.cache.containsKey(uuid);
	}

	public Integer getCacheValue(UUID uuid) {
		if (uuid == null) {
			return 0;
		}
		Integer value = this.cache.get(uuid);
		return value != null ? value : 0;
	}

	public Integer getCacheValue(String playername) {
		return getCacheValue(resolveCachedUuid(playername));
	}

	public void loadPlayerAsync(Player player) {
		if (player == null) {
			return;
		}
		final UUID uuid = player.getUniqueId();
		final String name = player.getName();
		final String normalized = normalizeName(name);
		final int defaultBalance = this.plugin.config.getInt("default-balance");
		this.onlineUuids.add(uuid);
		this.nameToUuid.put(normalized, uuid);

		Bukkit.getScheduler().runTaskAsynchronously(this.plugin.getInstance(), () -> {
			int balance = this.storage.loadOrCreateAccount(uuid, name, defaultBalance);
			if (this.onlineUuids.contains(uuid)) {
				this.cache.put(uuid, balance);
				this.nameToUuid.put(normalized, uuid);
			}
		});
	}

	public void unloadPlayer(Player player) {
		if (player == null) {
			return;
		}
		UUID uuid = player.getUniqueId();
		this.onlineUuids.remove(uuid);
		this.cache.remove(uuid);
		this.nameToUuid.remove(normalizeName(player.getName()), uuid);
	}

	public void refreshCachedPlayersFromStorage() {
		List<UUID> snapshot = new ArrayList<UUID>(this.cache.keySet());
		for (UUID uuid : snapshot) {
			if (!this.cache.containsKey(uuid)) {
				continue;
			}
			Integer newBalance = this.storage.getBalanceByUuid(uuid);
			if (newBalance == null) {
				continue;
			}
			Integer previous = this.cache.replace(uuid, newBalance);
			if (previous != null && !previous.equals(newBalance)) {
				fireCreditsChangeEvent(uuid, null, newBalance.intValue());
			}
		}
	}

	public void updateCacheValue(Player player) {
		if (player == null) {
			return;
		}
		UUID uuid = player.getUniqueId();
		if (!this.cache.containsKey(uuid)) {
			return;
		}
		Integer value = this.storage.getBalanceByUuid(uuid);
		if (value != null) {
			this.cache.replace(uuid, value);
			fireCreditsChangeEvent(uuid, player.getName(), value.intValue());
		}
	}

	public int addValue(Player player, int value) {
		UUID uuid = player.getUniqueId();
		this.nameToUuid.put(normalizeName(player.getName()), uuid);
		int totalvalue = this.storage.addBalanceByUuid(uuid, value);
		this.cache.replace(uuid, totalvalue);
		fireCreditsChangeEvent(uuid, player.getName(), totalvalue);
		return totalvalue;
	}

	public int removeValue(Player player, int value) {
		UUID uuid = player.getUniqueId();
		this.nameToUuid.put(normalizeName(player.getName()), uuid);
		int totalvalue = this.storage.removeBalanceByUuid(uuid, value);
		this.cache.replace(uuid, totalvalue);
		fireCreditsChangeEvent(uuid, player.getName(), totalvalue);
		return totalvalue;
	}

	public Integer getValue(Player player) {
		UUID uuid = player.getUniqueId();
		this.nameToUuid.put(normalizeName(player.getName()), uuid);
		Integer value = this.storage.getBalanceByUuid(uuid);
		int result = value != null ? value.intValue() : 0;
		this.cache.replace(uuid, result);
		return result;
	}

	public Integer getCacheValue(Player player) {
		if (player == null) {
			return 0;
		}
		return getCacheValue(player.getUniqueId());
	}

	public void setValue(Player player, int value) {
		UUID uuid = player.getUniqueId();
		this.nameToUuid.put(normalizeName(player.getName()), uuid);
		this.storage.setBalanceByUuid(uuid, value);
		this.cache.replace(uuid, value);
		fireCreditsChangeEvent(uuid, player.getName(), value);
	}

	public void setValue(String playername, int value) {
		String normalized = normalizeName(playername);
		UUID uuid = resolveCachedUuid(normalized);
		if (uuid != null) {
			this.storage.setBalanceByUuid(uuid, value);
			this.cache.replace(uuid, value);
		} else {
			this.storage.setBalanceByName(normalized, value);
		}
		fireCreditsChangeEvent(uuid, normalized, value);
	}

	public int addValue(String playername, int value) {
		String normalized = normalizeName(playername);
		UUID uuid = resolveCachedUuid(normalized);
		int totalvalue;
		if (uuid != null) {
			totalvalue = this.storage.addBalanceByUuid(uuid, value);
			this.cache.replace(uuid, totalvalue);
		} else {
			totalvalue = this.storage.addBalanceByName(normalized, value);
		}
		fireCreditsChangeEvent(uuid, normalized, totalvalue);
		return totalvalue;
	}

	public int removeValue(String playername, int value) {
		String normalized = normalizeName(playername);
		UUID uuid = resolveCachedUuid(normalized);
		int totalvalue;
		if (uuid != null) {
			totalvalue = this.storage.removeBalanceByUuid(uuid, value);
			this.cache.replace(uuid, totalvalue);
		} else {
			totalvalue = this.storage.removeBalanceByName(normalized, value);
		}
		fireCreditsChangeEvent(uuid, normalized, totalvalue);
		return totalvalue;
	}

	public Integer getValue(String playername) {
		String normalized = normalizeName(playername);
		UUID uuid = resolveCachedUuid(normalized);
		Integer value = (uuid != null)
				? this.storage.getBalanceByUuid(uuid)
				: this.storage.getBalanceByName(normalized);
		int result = value != null ? value.intValue() : 0;
		if (uuid != null) {
			this.cache.replace(uuid, result);
		}
		return result;
	}

	/**
	 * Atomically deducts credits in the in-memory cache immediately and persists asynchronously in SQL.
	 */
	public boolean trySpend(Player player, int price) {
		if (player == null) {
			return false;
		}
		if (price <= 0) {
			return true;
		}
		final UUID uuid = player.getUniqueId();
		final String name = player.getName();
		final boolean[] ok = { false };
		final int[] updatedBalance = { 0 };

		this.cache.compute(uuid, (id, current) -> {
			if (current == null || current.intValue() < price) {
				ok[0] = false;
				return current;
			}
			int next = current.intValue() - price;
			ok[0] = true;
			updatedBalance[0] = next;
			return next;
		});

		if (!ok[0]) {
			return false;
		}

		fireCreditsChangeEvent(uuid, name, updatedBalance[0]);

		Bukkit.getScheduler().runTaskAsynchronously(this.plugin.getInstance(), () -> {
			Integer dbBalance = this.storage.withdrawIfEnoughByUuid(uuid, price);
			if (dbBalance != null) {
				this.cache.replace(uuid, dbBalance);
			} else {
				Integer actual = this.storage.getBalanceByUuid(uuid);
				if (actual != null) {
					this.cache.replace(uuid, actual);
					fireCreditsChangeEvent(uuid, name, actual.intValue());
				}
			}
		});
		return true;
	}

	public void getBalanceAsync(Player player, Consumer<Integer> callback) {
		if (player == null || callback == null) {
			return;
		}
		final UUID uuid = player.getUniqueId();
		Integer cached = this.cache.get(uuid);
		if (cached != null) {
			runOnMainThread(() -> callback.accept(cached));
			return;
		}
		Bukkit.getScheduler().runTaskAsynchronously(this.plugin.getInstance(), () -> {
			Integer dbValue = this.storage.getBalanceByUuid(uuid);
			int result = dbValue != null ? dbValue.intValue() : 0;
			if (this.onlineUuids.contains(uuid)) {
				this.cache.put(uuid, result);
			}
			runOnMainThread(() -> callback.accept(result));
		});
	}

	public List<TopEntry> getTopCachedSnapshot(int limit) {
		List<TopEntry> snapshot = this.topCache.getOrDefault(Collections.emptyList());
		if (limit > 0 && limit < snapshot.size()) {
			return snapshot.subList(0, limit);
		}
		return snapshot;
	}

	public int getOfflineOrCachedBalance(UUID uuid, String fallbackName) {
		if (uuid != null) {
			Integer cached = this.cache.get(uuid);
			if (cached != null) {
				return cached.intValue();
			}
			Integer byUuid = this.storage.getBalanceByUuid(uuid);
			if (byUuid != null) {
				return byUuid.intValue();
			}
		}
		if (fallbackName != null && !fallbackName.trim().isEmpty()) {
			Integer byName = this.storage.getBalanceByName(fallbackName);
			if (byName != null) {
				return byName.intValue();
			}
		}
		return 0;
	}

	public void getTopAsync(int limit, Consumer<List<TopEntry>> callback) {
		if (callback == null) {
			return;
		}
		if (limit == 10) {
			this.topCache.getAsync(result -> callback.accept(result != null ? result : Collections.emptyList()));
			return;
		}
		Bukkit.getScheduler().runTaskAsynchronously(this.plugin.getInstance(), () -> {
			List<TopEntry> result = Collections.unmodifiableList(this.storage.getTop(limit));
			CoreUtils.runSync(this.plugin.getInstance(), () -> callback.accept(result));
		});
	}

	public void payAsync(Player sender, String targetName, int amount, Consumer<PayStatus> callback) {
		if (sender == null || targetName == null || amount <= 0 || callback == null) {
			return;
		}
		final UUID senderUuid = sender.getUniqueId();
		final String senderName = sender.getName();
		final String targetLower = normalizeName(targetName);

		final Player onlineTarget = Bukkit.getPlayerExact(targetName);
		final boolean targetOnline = onlineTarget != null && onlineTarget.isOnline();
		final UUID targetUuid = targetOnline ? onlineTarget.getUniqueId() : null;
		final String resolvedTargetName = targetOnline ? onlineTarget.getName() : targetName;

		final boolean[] reserved = { false };
		final boolean[] insufficient = { false };
		this.cache.computeIfPresent(senderUuid, (id, current) -> {
			if (current.intValue() < amount) {
				insufficient[0] = true;
				return current;
			}
			reserved[0] = true;
			return current.intValue() - amount;
		});

		if (insufficient[0]) {
			runOnMainThread(() -> callback.accept(PayStatus.INSUFFICIENT_FUNDS));
			return;
		}

		Bukkit.getScheduler().runTaskAsynchronously(this.plugin.getInstance(), () -> {
			boolean senderDebitedInDb = false;
			try {
				if (!this.storage.existsByName(targetLower)) {
					refundSenderReservation(senderUuid, amount, reserved[0]);
					runOnMainThread(() -> callback.accept(PayStatus.TARGET_NOT_REGISTERED));
					return;
				}
				if (!targetOnline || targetUuid == null) {
					refundSenderReservation(senderUuid, amount, reserved[0]);
					runOnMainThread(() -> callback.accept(PayStatus.TARGET_OFFLINE));
					return;
				}

				Integer senderNewBalance = this.storage.withdrawIfEnoughByUuid(senderUuid, amount);
				if (senderNewBalance == null) {
					Integer real = this.storage.getBalanceByUuid(senderUuid);
					if (real != null) {
						this.cache.replace(senderUuid, real);
					} else {
						refundSenderReservation(senderUuid, amount, reserved[0]);
					}
					runOnMainThread(() -> callback.accept(PayStatus.INSUFFICIENT_FUNDS));
					return;
				}
				senderDebitedInDb = true;

				int targetNewBalance = this.storage.addBalanceByUuid(targetUuid, amount);
				this.cache.replace(senderUuid, senderNewBalance);
				this.cache.replace(targetUuid, targetNewBalance);

				fireCreditsChangeEvent(senderUuid, senderName, senderNewBalance.intValue());
				fireCreditsChangeEvent(targetUuid, resolvedTargetName, targetNewBalance);
				runOnMainThread(() -> callback.accept(PayStatus.SUCCESS));
			} catch (RuntimeException e) {
				if (!senderDebitedInDb) {
					refundSenderReservation(senderUuid, amount, reserved[0]);
				}
				this.plugin.getLog().error("Failed to process credits transfer from " + senderName + " to " + targetName, e);
				runOnMainThread(() -> callback.accept(PayStatus.INSUFFICIENT_FUNDS));
			}
		});
	}

	private void refundSenderReservation(UUID senderUuid, int amount, boolean reserved) {
		if (reserved) {
			this.cache.computeIfPresent(senderUuid, (id, current) -> current.intValue() + amount);
		}
	}
}

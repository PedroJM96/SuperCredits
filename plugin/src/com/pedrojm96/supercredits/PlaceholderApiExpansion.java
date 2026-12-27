package com.pedrojm96.supercredits;

import java.util.List;
import java.util.Locale;

import org.bukkit.OfflinePlayer;

import com.pedrojm96.core.CoreNumberFormat;
import com.pedrojm96.supercredits.storage.TopEntry;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;

/**
 * PlaceholderAPI 2.11.6 expansion for SuperCredits.
 */
public class PlaceholderApiExpansion extends PlaceholderExpansion {

	private final SuperCredits plugin;

	public PlaceholderApiExpansion(SuperCredits plugin) {
		this.plugin = plugin;
	}

	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public boolean canRegister() {
		return true;
	}

	@Override
	public String getAuthor() {
		return String.join(", ", this.plugin.getInstance().getDescription().getAuthors());
	}

	@Override
	public String getIdentifier() {
		return "supercredits";
	}

	@Override
	public String getVersion() {
		return this.plugin.getInstance().getDescription().getVersion();
	}

	@Override
	public String onRequest(OfflinePlayer player, String params) {
		if (params == null || params.isEmpty()) {
			return null;
		}
		String lower = params.toLowerCase(Locale.ROOT);

		if (lower.startsWith("top_name_")) {
			int rank = parseTopRank(lower.substring("top_name_".length()));
			if (rank < 1 || rank > 10) {
				return null;
			}
			List<TopEntry> top = this.plugin.getAPI().getTopCachedSnapshot(10);
			return rank <= top.size() ? top.get(rank - 1).getName() : "";
		}

		if (lower.startsWith("top_value_")) {
			int rank = parseTopRank(lower.substring("top_value_".length()));
			if (rank < 1 || rank > 10) {
				return null;
			}
			List<TopEntry> top = this.plugin.getAPI().getTopCachedSnapshot(10);
			return rank <= top.size() ? String.valueOf(top.get(rank - 1).getValue()) : "0";
		}

		if (player == null) {
			return "";
		}

		if (lower.equals("credits") || lower.equals("value")) {
			return String.valueOf(resolveBalance(player));
		}

		if (lower.equals("credits-format")) {
			return CoreNumberFormat.formatNumber((long) resolveBalance(player));
		}

		if (lower.equals("credits_short")) {
			return CoreNumberFormat.formatNumberShort((long) resolveBalance(player));
		}

		return null;
	}

	private int resolveBalance(OfflinePlayer player) {
		return this.plugin.getAPI().getOfflineOrCachedBalance(player.getUniqueId(), player.getName());
	}

	private static int parseTopRank(String raw) {
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException ignored) {
			return -1;
		}
	}
}
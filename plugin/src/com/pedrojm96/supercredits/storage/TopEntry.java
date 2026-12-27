package com.pedrojm96.supercredits.storage;

/**
 * Immutable leaderboard entry for top credits queries.
 */
public final class TopEntry {

	private final String name;
	private final String uuid;
	private final int value;

	public TopEntry(String name, String uuid, int value) {
		this.name = name != null ? name : "";
		this.uuid = uuid != null ? uuid : "";
		this.value = value;
	}

	public String getName() {
		return this.name;
	}

	public String getUuid() {
		return this.uuid;
	}

	public int getValue() {
		return this.value;
	}
}

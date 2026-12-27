package com.pedrojm96.supercredits.storage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.data.CoreSQL;

/**
 * CreditsStorage implementation backed by CoreLibBukkit 2.1.4's parameterized CoreSQL API
 * (PreparedStatement + try-with-resources, HikariCP for MySQL, ReentrantLock + WAL for SQLite).
 */
public class SqlCreditsStorage implements CreditsStorage {

	private final CoreLog log;
	private final CoreSQL coreData;
	private final String table;
	private final boolean mysql;

	public SqlCreditsStorage(CoreLog log, CoreSQL coreData, String table, boolean mysql) {
		this.log = log;
		this.coreData = coreData;
		this.table = CoreSQL.validateTableName(table);
		this.mysql = mysql;
	}

	public CoreSQL getCoreSQL() {
		return this.coreData;
	}

	private static String normalizeName(String name) {
		return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
	}

	@Override
	public boolean isMySQL() {
		return this.mysql;
	}

	@Override
	public boolean initialize() {
		if (!this.coreData.checkStorage()) {
			this.coreData.build("name varchar(40)", "uuid varchar(40)", "value int(11)", "time bigint(20)");
		}
		try {
			Boolean accessible = this.coreData.query(
					"SELECT 1 FROM " + this.table + " LIMIT 1",
					rs -> Boolean.TRUE);
			if (!Boolean.TRUE.equals(accessible)) {
				return false;
			}
			ensureIndexes();
			return true;
		} catch (SQLException e) {
			this.log.error("Failed to initialize database table '" + this.table + "'.", e);
			return false;
		}
	}

	private void ensureIndexes() {
		String uuidIndex = "idx_" + this.table + "_uuid";
		String nameIndex = "idx_" + this.table + "_name";
		String valueIndex = "idx_" + this.table + "_value";

		this.coreData.ensureIndexWithFallback(uuidIndex, uuidIndex + "_nu", "uuid");
		this.coreData.ensureIndex(nameIndex, "name", false);
		this.coreData.ensureIndex(valueIndex, "value", false);
	}

	@Override
	public boolean existsByUuid(UUID uuid) {
		if (uuid == null) {
			return false;
		}
		return this.coreData.checkData(CoreSQL.where("uuid", uuid.toString()), "uuid");
	}

	@Override
	public boolean existsByName(String name) {
		String normalized = normalizeName(name);
		if (normalized.isEmpty()) {
			return false;
		}
		return this.coreData.checkData(CoreSQL.where("name", normalized), "name");
	}

	@Override
	public UUID findUuidByName(String name) {
		String normalized = normalizeName(name);
		if (normalized.isEmpty()) {
			return null;
		}
		final String sql = "SELECT uuid FROM " + this.table + " WHERE name = ? LIMIT 1";
		try {
			return this.coreData.query(sql, rs -> {
				if (rs.next()) {
					String raw = rs.getString("uuid");
					if (raw != null && !raw.isEmpty()) {
						try {
							return UUID.fromString(raw);
						} catch (IllegalArgumentException ignored) {
							return null;
						}
					}
				}
				return null;
			}, normalized);
		} catch (SQLException e) {
			this.log.error("SQL error in findUuidByName for " + normalized, e);
			return null;
		}
	}

	@Override
	public int loadOrCreateAccount(UUID uuid, String name, int defaultBalance) {
		if (uuid == null) {
			return defaultBalance;
		}
		final String uuidStr = uuid.toString();
		final String normalized = normalizeName(name);
		final long now = System.currentTimeMillis();

		final String selectByUuid = "SELECT name, value FROM " + this.table + " WHERE uuid = ? LIMIT 1";
		final String updateNameByUuid = "UPDATE " + this.table + " SET name = ?, time = ? WHERE uuid = ?";
		final String selectByName = "SELECT uuid, value FROM " + this.table + " WHERE name = ? LIMIT 1";
		final String updateUuidByName = "UPDATE " + this.table + " SET uuid = ?, time = ? WHERE name = ?";
		final String insertSql = "INSERT INTO " + this.table + " (name, uuid, value, time) VALUES (?, ?, ?, ?)";

		try {
			Object[] byUuid = this.coreData.query(selectByUuid, rs -> {
				if (rs.next()) {
					return new Object[] { rs.getString("name"), Integer.valueOf(rs.getInt("value")) };
				}
				return null;
			}, uuidStr);

			if (byUuid != null) {
				String existingName = (String) byUuid[0];
				int value = ((Integer) byUuid[1]).intValue();
				if (!normalized.equals(existingName)) {
					this.coreData.executeUpdate(updateNameByUuid, normalized, now, uuidStr);
				}
				return value;
			}

			if (!normalized.isEmpty()) {
				Object[] byName = this.coreData.query(selectByName, rs -> {
					if (rs.next()) {
						return new Object[] { rs.getString("uuid"), Integer.valueOf(rs.getInt("value")) };
					}
					return null;
				}, normalized);

				if (byName != null) {
					String existingUuid = (String) byName[0];
					int value = ((Integer) byName[1]).intValue();
					if (!uuidStr.equals(existingUuid)) {
						this.coreData.executeUpdate(updateUuidByName, uuidStr, now, normalized);
					}
					return value;
				}
			}

			this.coreData.executeUpdate(insertSql, normalized, uuidStr, defaultBalance, now);
			return defaultBalance;
		} catch (SQLException e) {
			this.log.error("SQL error in loadOrCreateAccount for " + normalized + " (" + uuidStr + ")", e);
			return defaultBalance;
		}
	}

	@Override
	public Integer getBalanceByUuid(UUID uuid) {
		if (uuid == null) {
			return null;
		}
		final String sql = "SELECT value FROM " + this.table + " WHERE uuid = ? LIMIT 1";
		try {
			return this.coreData.query(sql,
					rs -> rs.next() ? Integer.valueOf(rs.getInt("value")) : null,
					uuid.toString());
		} catch (SQLException e) {
			this.log.error("SQL error in getBalanceByUuid for " + uuid, e);
			return null;
		}
	}

	@Override
	public Integer getBalanceByName(String name) {
		String normalized = normalizeName(name);
		if (normalized.isEmpty()) {
			return null;
		}
		final String sql = "SELECT value FROM " + this.table + " WHERE name = ? LIMIT 1";
		try {
			return this.coreData.query(sql,
					rs -> rs.next() ? Integer.valueOf(rs.getInt("value")) : null,
					normalized);
		} catch (SQLException e) {
			this.log.error("SQL error in getBalanceByName for " + normalized, e);
			return null;
		}
	}

	@Override
	public boolean setBalanceByUuid(UUID uuid, int value) {
		if (uuid == null) {
			return false;
		}
		final String sql = "UPDATE " + this.table + " SET value = ?, time = ? WHERE uuid = ?";
		try {
			return this.coreData.executeUpdate(sql, value, System.currentTimeMillis(), uuid.toString()) > 0;
		} catch (SQLException e) {
			this.log.error("SQL error in setBalanceByUuid for " + uuid, e);
			return false;
		}
	}

	@Override
	public boolean setBalanceByName(String name, int value) {
		String normalized = normalizeName(name);
		if (normalized.isEmpty()) {
			return false;
		}
		final String sql = "UPDATE " + this.table + " SET value = ?, time = ? WHERE name = ?";
		try {
			return this.coreData.executeUpdate(sql, value, System.currentTimeMillis(), normalized) > 0;
		} catch (SQLException e) {
			this.log.error("SQL error in setBalanceByName for " + normalized, e);
			return false;
		}
	}

	@Override
	public int addBalanceByUuid(UUID uuid, int amount) {
		if (uuid == null) {
			return 0;
		}
		final String sql = "UPDATE " + this.table + " SET value = value + ?, time = ? WHERE uuid = ?";
		try {
			this.coreData.executeUpdate(sql, amount, System.currentTimeMillis(), uuid.toString());
			Integer balance = getBalanceByUuid(uuid);
			return balance != null ? balance.intValue() : 0;
		} catch (SQLException e) {
			this.log.error("SQL error in addBalanceByUuid for " + uuid, e);
			return 0;
		}
	}

	@Override
	public int addBalanceByName(String name, int amount) {
		String normalized = normalizeName(name);
		if (normalized.isEmpty()) {
			return 0;
		}
		final String sql = "UPDATE " + this.table + " SET value = value + ?, time = ? WHERE name = ?";
		try {
			this.coreData.executeUpdate(sql, amount, System.currentTimeMillis(), normalized);
			Integer balance = getBalanceByName(normalized);
			return balance != null ? balance.intValue() : 0;
		} catch (SQLException e) {
			this.log.error("SQL error in addBalanceByName for " + normalized, e);
			return 0;
		}
	}

	@Override
	public int removeBalanceByUuid(UUID uuid, int amount) {
		if (uuid == null) {
			return 0;
		}
		final String sql = "UPDATE " + this.table + " SET value = value - ?, time = ? WHERE uuid = ?";
		try {
			this.coreData.executeUpdate(sql, amount, System.currentTimeMillis(), uuid.toString());
			Integer balance = getBalanceByUuid(uuid);
			return balance != null ? balance.intValue() : 0;
		} catch (SQLException e) {
			this.log.error("SQL error in removeBalanceByUuid for " + uuid, e);
			return 0;
		}
	}

	@Override
	public int removeBalanceByName(String name, int amount) {
		String normalized = normalizeName(name);
		if (normalized.isEmpty()) {
			return 0;
		}
		final String sql = "UPDATE " + this.table + " SET value = value - ?, time = ? WHERE name = ?";
		try {
			this.coreData.executeUpdate(sql, amount, System.currentTimeMillis(), normalized);
			Integer balance = getBalanceByName(normalized);
			return balance != null ? balance.intValue() : 0;
		} catch (SQLException e) {
			this.log.error("SQL error in removeBalanceByName for " + normalized, e);
			return 0;
		}
	}

	@Override
	public Integer withdrawIfEnoughByUuid(UUID uuid, int amount) {
		if (uuid == null) {
			return null;
		}
		final String uuidStr = uuid.toString();
		final String sql = "UPDATE " + this.table + " SET value = value - ?, time = ? WHERE uuid = ? AND value >= ?";
		try {
			int updated = this.coreData.executeUpdate(sql, amount, System.currentTimeMillis(), uuidStr, amount);
			if (updated <= 0) {
				return null;
			}
			Integer balance = getBalanceByUuid(uuid);
			return balance != null ? balance : Integer.valueOf(0);
		} catch (SQLException e) {
			this.log.error("SQL error in withdrawIfEnoughByUuid for " + uuidStr, e);
			return null;
		}
	}

	@Override
	public List<TopEntry> getTop(int limit) {
		int safeLimit = Math.max(1, limit);
		final String sql = "SELECT name, uuid, value FROM " + this.table + " ORDER BY value DESC LIMIT ?";
		try {
			return this.coreData.query(sql, rs -> {
				List<TopEntry> entries = new ArrayList<TopEntry>();
				while (rs.next()) {
					entries.add(new TopEntry(
							rs.getString("name"),
							rs.getString("uuid"),
							rs.getInt("value")));
				}
				return entries;
			}, safeLimit);
		} catch (SQLException e) {
			this.log.error("SQL error in getTop(" + safeLimit + ")", e);
			return Collections.emptyList();
		}
	}

	@Override
	public void close() {
		if (this.coreData != null) {
			this.coreData.close();
		}
	}
}

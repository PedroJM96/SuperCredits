package com.pedrojm96.supercredits.storage;

import java.util.List;
import java.util.UUID;

/**
 * Safe persistence abstraction for SuperCredits player balances.
 */
public interface CreditsStorage {

	boolean initialize();

	boolean isMySQL();

	boolean existsByUuid(UUID uuid);

	boolean existsByName(String name);

	UUID findUuidByName(String name);

	int loadOrCreateAccount(UUID uuid, String name, int defaultBalance);

	Integer getBalanceByUuid(UUID uuid);

	Integer getBalanceByName(String name);

	boolean setBalanceByUuid(UUID uuid, int value);

	boolean setBalanceByName(String name, int value);

	int addBalanceByUuid(UUID uuid, int amount);

	int addBalanceByName(String name, int amount);

	int removeBalanceByUuid(UUID uuid, int amount);

	int removeBalanceByName(String name, int amount);

	Integer withdrawIfEnoughByUuid(UUID uuid, int amount);

	List<TopEntry> getTop(int limit);

	void close();
}

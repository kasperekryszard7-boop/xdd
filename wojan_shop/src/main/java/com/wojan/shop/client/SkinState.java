package com.wojan.shop.client;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Klient: ktorzy gracze maja wlaczony skin Wojan (zwykla klasa, bezpieczna tez na serwerze). */
public class SkinState {
	private static final Set<UUID> ON = new HashSet<>();

	public static synchronized void set(UUID id, boolean on) {
		if (on)
			ON.add(id);
		else
			ON.remove(id);
	}

	public static synchronized boolean has(UUID id) {
		return ON.contains(id);
	}

	public static synchronized void clear() {
		ON.clear();
	}
}

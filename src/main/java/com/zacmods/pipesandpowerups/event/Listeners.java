package com.zacmods.pipesandpowerups.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A list of callbacks for one game event. Shaped like Fabric API's Event: {@code register(listener)}. */
public final class Listeners<T> {
	private final List<T> listeners = new CopyOnWriteArrayList<>();

	public void register(T listener) {
		listeners.add(listener);
	}

	List<T> all() {
		return listeners;
	}
}

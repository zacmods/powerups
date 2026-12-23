package com.zacmods.pipesandpowerups.event;

import net.minecraft.server.MinecraftServer;

/** Server start/stop callbacks. Fired by {@link NeoForgeEvents}. */
public final class ServerLifecycleEvents {
	public static final Listeners<ServerStopped> SERVER_STOPPED = new Listeners<>();

	private ServerLifecycleEvents() {
	}

	@FunctionalInterface
	public interface ServerStopped {
		void onServerStopped(MinecraftServer server);
	}
}

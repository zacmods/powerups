package com.zacmods.pipesandpowerups.event;

import net.minecraft.server.MinecraftServer;

/** Runs at the end of every server tick. Fired by {@link NeoForgeEvents}. */
public final class ServerTickEvents {
	public static final Listeners<EndTick> END_SERVER_TICK = new Listeners<>();

	private ServerTickEvents() {
	}

	@FunctionalInterface
	public interface EndTick {
		void onEndTick(MinecraftServer server);
	}
}

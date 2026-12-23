package com.zacmods.pipesandpowerups.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

/** Player join/leave, respawn and death callbacks. Fired by {@link NeoForgeEvents}. */
public final class ServerPlayerEvents {
	/** A player left the server. */
	public static final Listeners<Leave> LEAVE = new Listeners<>();

	/** A player respawned. {@code alive} is true when coming back from the End, false after dying. */
	public static final Listeners<AfterRespawn> AFTER_RESPAWN = new Listeners<>();

	/** A player is about to die. Return false to keep them alive (then heal them yourself). */
	public static final Listeners<AllowDeath> ALLOW_DEATH = new Listeners<>();

	private ServerPlayerEvents() {
	}

	@FunctionalInterface
	public interface Leave {
		void onLeave(ServerPlayer player);
	}

	@FunctionalInterface
	public interface AfterRespawn {
		void afterRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive);
	}

	@FunctionalInterface
	public interface AllowDeath {
		/** {@code damageAmount} is always 0 on NeoForge, which doesn't report it at this point. */
		boolean allowDeath(ServerPlayer player, DamageSource damageSource, float damageAmount);
	}
}

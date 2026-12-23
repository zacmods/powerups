package com.zacmods.pipesandpowerups.event;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The bridge between NeoForge's events and the mod's own event lists (ServerTickEvents, UseBlockCallback...).
 * The handlers register to those lists exactly like they would with Fabric API, so their code is the same
 * in the Fabric and NeoForge versions. Only this file knows about NeoForge.
 */
public final class NeoForgeEvents {
	/** The player object from before a respawn, kept for the moment between Clone and Respawn. */
	private static final Map<UUID, ServerPlayer> OLD_PLAYERS = new ConcurrentHashMap<>();

	private NeoForgeEvents() {
	}

	public static void register(IEventBus gameBus) {
		gameBus.addListener(ServerTickEvent.Post.class, event -> {
			for (ServerTickEvents.EndTick listener : ServerTickEvents.END_SERVER_TICK.all()) {
				listener.onEndTick(event.getServer());
			}
		});

		gameBus.addListener(ServerStoppedEvent.class, event -> {
			OLD_PLAYERS.clear();

			for (ServerLifecycleEvents.ServerStopped listener : ServerLifecycleEvents.SERVER_STOPPED.all()) {
				listener.onServerStopped(event.getServer());
			}
		});

		// (Before 26.4 these player events hand out a plain Player, hence the instanceof checks.)
		gameBus.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
			if (!(event.getEntity() instanceof ServerPlayer player)) {
				return;
			}

			OLD_PLAYERS.remove(player.getUUID());

			for (ServerPlayerEvents.Leave listener : ServerPlayerEvents.LEAVE.all()) {
				listener.onLeave(player);
			}
		});

		gameBus.addListener(PlayerEvent.Clone.class, event -> {
			if (event.getOriginal() instanceof ServerPlayer oldPlayer) {
				OLD_PLAYERS.put(event.getEntity().getUUID(), oldPlayer);
			}
		});

		gameBus.addListener(PlayerEvent.PlayerRespawnEvent.class, event -> {
			if (!(event.getEntity() instanceof ServerPlayer newPlayer)) {
				return;
			}

			ServerPlayer oldPlayer = OLD_PLAYERS.remove(newPlayer.getUUID());

			for (ServerPlayerEvents.AfterRespawn listener : ServerPlayerEvents.AFTER_RESPAWN.all()) {
				listener.afterRespawn(oldPlayer != null ? oldPlayer : newPlayer, newPlayer, event.isEndConquered());
			}
		});

		gameBus.addListener(LivingDeathEvent.class, event -> {
			if (!(event.getEntity() instanceof ServerPlayer player)) {
				return;
			}

			for (ServerPlayerEvents.AllowDeath listener : ServerPlayerEvents.ALLOW_DEATH.all()) {
				if (!listener.allowDeath(player, event.getSource(), 0.0F)) {
					event.setCanceled(true);
					return;
				}
			}
		});

		gameBus.addListener(LivingIncomingDamageEvent.class, event -> {
			for (ServerLivingEntityEvents.AllowDamage listener : ServerLivingEntityEvents.ALLOW_DAMAGE.all()) {
				if (!listener.allowDamage(event.getEntity(), event.getSource(), event.getAmount())) {
					event.setCanceled(true);
					return;
				}
			}
		});

		gameBus.addListener(LivingDamageEvent.Post.class, event -> {
			for (ServerLivingEntityEvents.AfterDamage listener : ServerLivingEntityEvents.AFTER_DAMAGE.all()) {
				listener.afterDamage(event.getEntity(), event.getSource(), event.getOriginalDamage(), event.getInflictedDamage(), event.getBlockedDamage() > 0.0F);
			}
		});

		gameBus.addListener(PlayerInteractEvent.RightClickBlock.class, event -> {
			for (UseBlockCallback listener : UseBlockCallback.EVENT.all()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());

				if (result != InteractionResult.PASS) {
					event.setCancellationResult(result);
					event.setCanceled(true);
					return;
				}
			}
		});

		gameBus.addListener(PlayerInteractEvent.LeftClickBlock.class, event -> {
			// Only the first click, like Fabric's AttackBlockCallback (not every tick of holding the button).
			if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
				return;
			}

			Direction face = event.getFace() != null ? event.getFace() : Direction.UP;

			for (AttackBlockCallback listener : AttackBlockCallback.EVENT.all()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getPos(), face);

				if (result != InteractionResult.PASS) {
					event.setCanceled(true);
					return;
				}
			}
		});
	}
}

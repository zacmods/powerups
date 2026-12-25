package com.zacmods.pipesandpowerups.event;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/**
 * The bridge between Forge's events and the mod's own event lists (ServerTickEvents, UseBlockCallback...).
 * The handlers register to those lists exactly like they would with Fabric API, so their code is the same
 * in the Fabric, NeoForge and Forge versions. Only this file knows about Forge's events.
 *
 * On Forge a listener of a cancellable event returns true to cancel it.
 */
public final class ForgeEvents {
	/** The player object from before a respawn, kept for the moment between Clone and Respawn. */
	private static final Map<UUID, ServerPlayer> OLD_PLAYERS = new ConcurrentHashMap<>();

	private ForgeEvents() {
	}

	public static void register() {
		TickEvent.ServerTickEvent.Post.BUS.addListener(event -> {
			for (ServerTickEvents.EndTick listener : ServerTickEvents.END_SERVER_TICK.all()) {
				listener.onEndTick(event.getServer());
			}
		});

		ServerStoppedEvent.BUS.addListener(event -> {
			OLD_PLAYERS.clear();

			for (ServerLifecycleEvents.ServerStopped listener : ServerLifecycleEvents.SERVER_STOPPED.all()) {
				listener.onServerStopped(event.getServer());
			}
		});

		// Forge's player events hand out a plain Player, hence the instanceof checks.
		PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
			if (!(event.getEntity() instanceof ServerPlayer player)) {
				return;
			}

			OLD_PLAYERS.remove(player.getUUID());

			for (ServerPlayerEvents.Leave listener : ServerPlayerEvents.LEAVE.all()) {
				listener.onLeave(player);
			}
		});

		PlayerEvent.Clone.BUS.addListener(event -> {
			if (event.getOriginal() instanceof ServerPlayer oldPlayer) {
				OLD_PLAYERS.put(event.getEntity().getUUID(), oldPlayer);
			}
		});

		PlayerEvent.PlayerRespawnEvent.BUS.addListener(event -> {
			if (!(event.getEntity() instanceof ServerPlayer newPlayer)) {
				return;
			}

			ServerPlayer oldPlayer = OLD_PLAYERS.remove(newPlayer.getUUID());

			for (ServerPlayerEvents.AfterRespawn listener : ServerPlayerEvents.AFTER_RESPAWN.all()) {
				listener.afterRespawn(oldPlayer != null ? oldPlayer : newPlayer, newPlayer, event.isEndConquered());
			}
		});

		LivingDeathEvent.BUS.addListener(event -> {
			if (!(event.getEntity() instanceof ServerPlayer player)) {
				return false;
			}

			for (ServerPlayerEvents.AllowDeath listener : ServerPlayerEvents.ALLOW_DEATH.all()) {
				if (!listener.allowDeath(player, event.getSource(), 0.0F)) {
					return true;
				}
			}

			return false;
		});

		// Fired at the very start of every hit on the server, for players and all other living things.
		LivingAttackEvent.BUS.addListener(event -> {
			for (ServerLivingEntityEvents.AllowDamage listener : ServerLivingEntityEvents.ALLOW_DAMAGE.all()) {
				if (!listener.allowDamage(event.getEntity(), event.getSource(), event.getAmount())) {
					return true;
				}
			}

			return false;
		});

		// Fired just before the health goes down, with the damage left after armor and absorption.
		// This listener runs after every other one, and only if nothing cancelled the damage.
		LivingDamageEvent.BUS.addListener((LivingDamageEvent event, boolean cancelled) -> {
			if (cancelled) {
				return;
			}

			float damage = event.getAmount();

			for (ServerLivingEntityEvents.AfterDamage listener : ServerLivingEntityEvents.AFTER_DAMAGE.all()) {
				listener.afterDamage(event.getEntity(), event.getSource(), damage, damage, false);
			}
		});

		PlayerInteractEvent.RightClickBlock.BUS.addListener(event -> {
			for (UseBlockCallback listener : UseBlockCallback.EVENT.all()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());

				if (result != InteractionResult.PASS) {
					event.setCancellationResult(result);
					return true;
				}
			}

			return false;
		});

		PlayerInteractEvent.LeftClickBlock.BUS.addListener(event -> {
			// Only the first click, like Fabric's AttackBlockCallback (not every tick of holding the button).
			if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
				return false;
			}

			Direction face = event.getFace() != null ? event.getFace() : Direction.UP;

			for (AttackBlockCallback listener : AttackBlockCallback.EVENT.all()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getPos(), face);

				if (result != InteractionResult.PASS) {
					return true;
				}
			}

			return false;
		});
	}
}

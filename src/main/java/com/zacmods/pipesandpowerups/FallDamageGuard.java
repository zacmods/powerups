package com.zacmods.pipesandpowerups;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

/** Turns off fall damage for a short time after springboard launches and ground pounds. */
public final class FallDamageGuard {
	private static final Map<UUID, Long> PROTECTED_UNTIL = new HashMap<>();

	private FallDamageGuard() {
	}

	/** No fall damage for this player for the next {@code ticks} ticks (20 ticks = 1 second). */
	public static void protect(ServerPlayer player, int ticks) {
		PROTECTED_UNTIL.put(player.getUUID(), player.level().getGameTime() + ticks);
	}

	public static void register() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (!(entity instanceof ServerPlayer player) || !source.is(DamageTypeTags.IS_FALL)) {
				return true;
			}

			// Landing on a springboard is always safe.
			BlockPos below = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 0.2, player.getZ());
			if (player.level().getBlockState(below).is(ModBlocks.SPRINGBOARD)) {
				return false;
			}

			Long until = PROTECTED_UNTIL.get(player.getUUID());
			return until == null || player.level().getGameTime() > until;
		});

		ServerPlayerEvents.LEAVE.register(player -> PROTECTED_UNTIL.remove(player.getUUID()));
	}
}

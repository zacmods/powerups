package com.zacmods.pipesandpowerups;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

/**
 * Whether a player is allowed to smash a block with a head bonk, ground pound or Mega.
 * Follows the same rules as mining it by hand: not in Adventure mode, not inside spawn protection
 * or outside the world border, and not where a land-claim mod says no.
 */
public final class BreakRules {
	private BreakRules() {
	}

	public static boolean canBreak(ServerLevel level, Player player, BlockPos pos) {
		if (!player.mayBuild() || !level.mayInteract(player, pos)) {
			return false;
		}

		BlockState state = level.getBlockState(pos);
		return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, level.getBlockEntity(pos));
	}
}

package com.zacmods.pipesandpowerups;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;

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

		// Ask other mods (land claims and so on) the same way the game does when a block is mined.
		return !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, level.getBlockState(pos), player));
	}
}

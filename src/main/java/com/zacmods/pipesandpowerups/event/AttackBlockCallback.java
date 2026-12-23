package com.zacmods.pipesandpowerups.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A player started punching a block (on both the client and the server).
 * Return PASS to let them mine it, anything else to stop the mining. Fired by {@link NeoForgeEvents}.
 */
@FunctionalInterface
public interface AttackBlockCallback {
	Listeners<AttackBlockCallback> EVENT = new Listeners<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction);
}

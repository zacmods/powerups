package com.zacmods.pipesandpowerups.event;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A player right-clicked a block (on both the client and the server).
 * Return PASS to let the game carry on, anything else to stop it there. Fired by {@link NeoForgeEvents}.
 */
@FunctionalInterface
public interface UseBlockCallback {
	Listeners<UseBlockCallback> EVENT = new Listeners<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand, BlockHitResult hitResult);
}

package com.zacmods.pipesandpowerups;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import com.zacmods.pipesandpowerups.block.BeanstalkBlock;
import com.zacmods.pipesandpowerups.block.CoinBlock;
import com.zacmods.pipesandpowerups.block.HiddenBlock;
import com.zacmods.pipesandpowerups.block.QuestionBlock;

/** One place that knows what happens when each kind of prize block gets hit. */
public final class BlockHits {
	private BlockHits() {
	}

	/** Blocks you can punch or right-click to hit (hidden blocks can only be found by jumping). */
	public static boolean isPunchable(BlockState state) {
		return state.is(ModBlocks.QUESTION_BLOCK) || state.is(ModBlocks.COIN_BLOCK) || state.is(ModBlocks.BEANSTALK_BLOCK);
	}

	/** Hits the prize block at {@code pos}, if there is one. Returns true if something was hit. */
	public static boolean hit(ServerLevel level, BlockPos pos, Entity hitter) {
		BlockState state = level.getBlockState(pos);

		if (state.is(ModBlocks.QUESTION_BLOCK)) {
			QuestionBlock.hit(level, pos, hitter);
		} else if (state.is(ModBlocks.COIN_BLOCK)) {
			CoinBlock.hit(level, pos, hitter);
		} else if (state.is(ModBlocks.HIDDEN_BLOCK)) {
			HiddenBlock.hit(level, pos, hitter);
		} else if (state.is(ModBlocks.BEANSTALK_BLOCK)) {
			BeanstalkBlock.hit(level, pos);
		} else {
			return false;
		}

		return true;
	}
}

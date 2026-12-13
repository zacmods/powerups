package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import com.zacmods.pipesandpowerups.BeanstalkGrower;
import com.zacmods.pipesandpowerups.ModBlocks;
import com.zacmods.pipesandpowerups.ModSounds;

/**
 * Looks exactly like a question block. Hit it and it turns into a beanstalk that reaches down
 * to the ground and grows high into the sky, where a cloud island with prize blocks appears.
 */
public class BeanstalkBlock extends Block {
	public BeanstalkBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level instanceof ServerLevel serverLevel) {
			hit(serverLevel, pos);
		}

		return InteractionResult.SUCCESS;
	}

	public static void hit(ServerLevel level, BlockPos pos) {
		if (!level.getBlockState(pos).is(ModBlocks.BEANSTALK_BLOCK)) {
			return;
		}

		BlockState stalk = ModBlocks.BEANSTALK.defaultBlockState();
		level.setBlock(pos, stalk, Block.UPDATE_ALL);

		// Reach down to the ground so you can grab on right away.
		BlockPos down = pos.below();
		for (int i = 0; i < 8 && level.getBlockState(down).isAir(); i++) {
			level.setBlock(down, stalk, Block.UPDATE_ALL);
			down = down.below();
		}

		level.playSound(null, pos, ModSounds.BEANSTALK, SoundSource.BLOCKS, 1.0F, 1.0F);
		BeanstalkGrower.start(level, pos.above());
	}
}

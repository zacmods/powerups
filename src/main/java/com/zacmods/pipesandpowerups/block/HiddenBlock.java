package com.zacmods.pipesandpowerups.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.zacmods.pipesandpowerups.ModSounds;
import com.zacmods.pipesandpowerups.ModBlocks;
import com.zacmods.pipesandpowerups.QuestionBlockRewards;

/**
 * An invisible block you can walk and fall straight through. Jump into it from below and it
 * appears as an Empty Block and pops out a prize. Every so often it gives off a tiny sparkle,
 * which is the only clue that it's there.
 */
public class HiddenBlock extends Block {
	public HiddenBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	// Client-side sparkle. (No @Override on purpose: if a future Minecraft version renames this,
	// the mod still builds and only the sparkle goes away.)
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(40) == 0) {
			level.addParticle(ParticleTypes.END_ROD,
					pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(),
					0.0, 0.0, 0.0);
		}
	}

	public static void hit(ServerLevel level, BlockPos pos, Entity hitter) {
		if (!level.getBlockState(pos).is(ModBlocks.HIDDEN_BLOCK)) {
			return;
		}

		level.setBlock(pos, ModBlocks.EMPTY_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		level.playSound(null, pos, ModSounds.REVEAL, SoundSource.BLOCKS, 1.0F, 1.0F);
		QuestionBlock.popPrize(level, pos, hitter, QuestionBlockRewards.rollHidden(level.getRandom()));
	}
}

package com.zacmods.pipesandpowerups;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import com.zacmods.pipesandpowerups.block.BeanstalkBlock;
import com.zacmods.pipesandpowerups.block.BeanstalkPlantBlock;
import com.zacmods.pipesandpowerups.block.CoinBlock;
import com.zacmods.pipesandpowerups.block.FlagBlock;
import com.zacmods.pipesandpowerups.block.FlagpoleBlock;
import com.zacmods.pipesandpowerups.block.HiddenBlock;
import com.zacmods.pipesandpowerups.block.SpringboardBlock;
import com.zacmods.pipesandpowerups.block.QuestionBlock;
import com.zacmods.pipesandpowerups.block.WarpPipeOpeningBlock;

public final class ModBlocks {
	/**
	 * Blocks waiting for their item. Forge registers all blocks before any item, so the items are made
	 * later, in {@link #registerItems()}. (Declared first so it exists before the blocks below are made.)
	 */
	private static final List<Block> NEEDS_ITEM = new ArrayList<>();

	/** The glowing "?" block. Hit it (jump into it from below, punch it or right-click it) for a prize. */
	public static final Block QUESTION_BLOCK = register(
			"question_block",
			QuestionBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.GOLD)
					.strength(1.5F)
					.sound(BlockSoundSets.METAL)
					.lightLevel(state -> 6)
	);

	/** What a question block turns into after it has been hit. */
	public static final Block EMPTY_BLOCK = register(
			"empty_block",
			Block::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_BROWN)
					.strength(1.5F)
					.sound(BlockSoundSets.METAL)
	);

	/** Bricks you can smash by jumping into them from below, but only while you are full size. */
	public static final Block BONK_BRICKS = register(
			"bonk_bricks",
			Block::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_ORANGE)
					.strength(1.5F)
					.sound(BlockSoundSets.STONE)
	);

	/** Looks like Bonk Bricks, but every hit pops out an emerald (8 in total). */
	public static final Block COIN_BLOCK = register(
			"coin_block",
			CoinBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_ORANGE)
					.strength(1.5F)
					.sound(BlockSoundSets.STONE)
	);

	/** Invisible until you jump into it from below. Holds the best prizes. */
	public static final Block HIDDEN_BLOCK = register(
			"hidden_block",
			HiddenBlock::new,
			BlockBehaviour.Properties.of()
					.strength(1.5F)
					.noOcclusion()
	);

	/** Step on it to be launched into the air. Crouch to stand on it without bouncing. */
	public static final Block SPRINGBOARD = register(
			"springboard",
			SpringboardBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_RED)
					.strength(1.5F)
					.sound(BlockSoundSets.METAL)
	);

	/** Looks exactly like a question block, but grows a beanstalk up to a cloud island when hit. */
	public static final Block BEANSTALK_BLOCK = register(
			"beanstalk_block",
			BeanstalkBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.GOLD)
					.strength(1.5F)
					.sound(BlockSoundSets.METAL)
					.lightLevel(state -> 6)
	);

	/** A climbable beanstalk you can walk through, like a ladder in the middle of the air. */
	public static final Block BEANSTALK = register(
			"beanstalk",
			BeanstalkPlantBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.PLANT)
					.strength(0.2F)
					.noCollision()
					.noOcclusion()
					.sound(BlockSoundSets.GRASS)
	);

	/** Soft white cloud you can walk on. */
	public static final Block CLOUD = register(
			"cloud",
			Block::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.SNOW)
					.strength(0.3F)
					.sound(BlockSoundSets.WOOL)
	);

	/** A thin flagpole. Jump onto it to win emeralds (if it has a flag that's not at the bottom yet). */
	public static final Block FLAGPOLE = register(
			"flagpole",
			FlagpoleBlock::pole,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.METAL)
					.strength(2.0F)
					.noOcclusion()
					.sound(BlockSoundSets.METAL)
	);

	/** The gold ball on top of a flagpole. Grabbing it is worth a 1-Up! */
	public static final Block FLAGPOLE_TOP = register(
			"flagpole_top",
			FlagpoleBlock::ball,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.GOLD)
					.strength(2.0F)
					.noOcclusion()
					.sound(BlockSoundSets.METAL)
	);

	/** The flag. Place it by clicking the side of a flagpole. */
	public static final Block FLAG = register(
			"flag",
			FlagBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_GREEN)
					.strength(0.5F)
					.noCollision()
					.noOcclusion()
					.sound(BlockSoundSets.WOOL)
	);

	/** The green body of a warp pipe. Works vertically and sideways, like logs. */
	public static final Block WARP_PIPE = register(
			"warp_pipe",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_GREEN)
					.strength(2.0F)
					.sound(BlockSoundSets.METAL)
	);

	/** The end of a warp pipe. Crouch on it (or in front of it, for sideways pipes) to travel through the pipe. */
	public static final Block WARP_PIPE_OPENING = register(
			"warp_pipe_opening",
			WarpPipeOpeningBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_GREEN)
					.strength(2.0F)
					.sound(BlockSoundSets.METAL)
	);

	private ModBlocks() {
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, PipesAndPowerUps.id(name));
		Block block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
		NEEDS_ITEM.add(block);
		return block;
	}

	public static void initialize() {
		// Loading this class runs the static registrations above.
	}

	/** Called while Forge registers items: gives every block above its item. */
	public static void registerItems() {
		for (Block block : NEEDS_ITEM) {
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(block));
			BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
			Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
		}

		NEEDS_ITEM.clear();
	}
}

package com.zacmods.pipesandpowerups;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import com.zacmods.pipesandpowerups.world.FlagpoleFeature;
import com.zacmods.pipesandpowerups.world.QuestionBlockFeature;
import com.zacmods.pipesandpowerups.world.WarpPipeFeature;

/**
 * Adds question blocks and warp pipes to Overworld generation.
 * How often they appear is set in data/pipesandpowerups/worldgen/placed_feature/*.json
 * ("chance": 8 means about once every 8 chunks). Which biomes get them is set in
 * data/pipesandpowerups/neoforge/biome_modifier/*.json (every Overworld biome).
 */
public final class ModWorldGen {
	public static final ResourceKey<PlacedFeature> QUESTION_BLOCKS = ResourceKey.create(
			Registries.PLACED_FEATURE, PipesAndPowerUps.id("question_blocks")
	);

	public static final ResourceKey<PlacedFeature> WARP_PIPE = ResourceKey.create(
			Registries.PLACED_FEATURE, PipesAndPowerUps.id("warp_pipe")
	);

	public static final ResourceKey<PlacedFeature> FLAGPOLE = ResourceKey.create(
			Registries.PLACED_FEATURE, PipesAndPowerUps.id("flagpole")
	);

	private ModWorldGen() {
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, PipesAndPowerUps.id("question_blocks"), QuestionBlockFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, PipesAndPowerUps.id("warp_pipe"), WarpPipeFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, PipesAndPowerUps.id("flagpole"), FlagpoleFeature.CODEC);
	}
}

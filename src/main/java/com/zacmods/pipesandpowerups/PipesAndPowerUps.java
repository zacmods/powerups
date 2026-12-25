package com.zacmods.pipesandpowerups;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/**
 * Pipes & Power-Ups: question blocks, warp pipes and power shrooms.
 *
 * Everything is registered from here. Each feature lives in its own class:
 *  - ModBlocks / ModItems / ModEffects : the new blocks, items and the "Power Up" effect
 *  - QuestionBlockRewards              : what comes out of a question block (add new prizes here!)
 *  - HeadBonkHandler                   : hitting a question block by jumping into it from below
 *  - PowerUpHandler                    : shrinking to half size below half health, growing back with a Power Shroom
 *  - WarpPipeHandler                   : crouching on / in front of a pipe opening warps you to the other end
 *  - StompHandler                      : landing on a monster's head hurts it and bounces you up
 *  - StarPowerEffect                   : the Star's invincibility
 *  - FireFlowerItem / FireballEntity   : throwing bouncing fireballs
 *  - GroundPoundHandler                : crouch in mid-air to slam down
 *  - SpringboardBlock / FallDamageGuard: launching up, and no fall damage after launches and pounds
 *  - HiddenBlock                       : invisible prize blocks
 *  - OneUpHandler                      : a 1-Up in your inventory saves you once from dying
 *  - MegaEffect                        : giant size from a Mega Mushroom
 *  - BeanstalkBlock / BeanstalkGrower  : beanstalks that grow up to cloud islands
 *  - FlagpoleHandler                   : grabbing flagpoles for prizes
 *  - PropellerItem                     : spin-jump up and float down
 *  - PipeColor / PipeNetwork           : dyed pipes link to the nearest pipe of the same color
 *  - ModSounds                         : the mod's own 8-bit sounds
 *  - client/PowerUpHud                 : emerald and 1-Up counter in the corner of the screen
 *  - ModWorldGen                       : question blocks in the sky and warp pipes down into big caves
 */
public class PipesAndPowerUps implements ModInitializer {
	public static final String MOD_ID = "pipesandpowerups";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Runs when a player leaves the server (Fabric API for 1.21.2-1.21.4 has no ServerPlayerEvents.LEAVE). */
	public static void onLeave(Consumer<ServerPlayer> action) {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> action.accept(handler.getPlayer()));
	}

	@Override
	public void onInitialize() {
		ModSounds.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModEffects.initialize();
		ModEntities.initialize();
		ModWorldGen.initialize();

		HeadBonkHandler.register();
		PowerUpHandler.register();
		WarpPipeHandler.register();
		StompHandler.register();
		StarPowerEffect.register();
		GroundPoundHandler.register();
		FallDamageGuard.register();
		OneUpHandler.register();
		MegaEffect.register();
		MiniEffect.register();
		BeanstalkGrower.register();
		FlagpoleHandler.register();

		LOGGER.info("Pipes & Power-Ups loaded!");
	}
}

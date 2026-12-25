package com.zacmods.pipesandpowerups;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

import com.zacmods.pipesandpowerups.event.NeoForgeEvents;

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
 *  - event/NeoForgeEvents              : passes NeoForge's events on to the handlers above
 */
@Mod(PipesAndPowerUps.MOD_ID)
public class PipesAndPowerUps {
	public static final String MOD_ID = "pipesandpowerups";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public PipesAndPowerUps(IEventBus modBus) {
		// NeoForge only accepts new blocks, items and so on while it is registering everything,
		// so the Mod* classes are loaded (which registers their contents) at that moment.
		modBus.addListener(RegisterEvent.class, event -> {
			if (event.getRegistryKey().equals(Registries.BLOCK)) {
				registerContent();
			}
		});

		NeoForgeEvents.register(NeoForge.EVENT_BUS);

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

	private static void registerContent() {
		ModSounds.initialize();
		ModEffects.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModEntities.initialize();
		ModWorldGen.initialize();
	}
}

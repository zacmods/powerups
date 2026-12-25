package com.zacmods.pipesandpowerups;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

import com.zacmods.pipesandpowerups.event.ForgeEvents;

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
 *  - event/ForgeEvents                 : passes Forge's events on to the handlers above
 */
@Mod(PipesAndPowerUps.MOD_ID)
public class PipesAndPowerUps {
	public static final String MOD_ID = "pipesandpowerups";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public PipesAndPowerUps(FMLJavaModLoadingContext context) {
		BusGroup modBus = context.getModBusGroup();

		// Forge only accepts new blocks, items and so on while it registers that kind of thing,
		// so each Mod* class is loaded (which registers its contents) during its own registry's turn.
		RegisterEvent.getBus(modBus).addListener(PipesAndPowerUps::registerContent);

		ForgeEvents.register();

		// Forge has no client-only entry point, so the client setup is started from here. The client
		// classes are only loaded inside this branch, so a dedicated server never touches them.
		if (FMLEnvironment.dist == Dist.CLIENT) {
			com.zacmods.pipesandpowerups.client.PipesAndPowerUpsClient.initialize(modBus);
		}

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

	private static void registerContent(RegisterEvent event) {
		if (is(event, BuiltInRegistries.SOUND_EVENT)) {
			ModSounds.initialize();
		} else if (is(event, BuiltInRegistries.MOB_EFFECT)) {
			ModEffects.initialize();
		} else if (is(event, BuiltInRegistries.BLOCK)) {
			ModBlocks.initialize();
		} else if (is(event, BuiltInRegistries.ENTITY_TYPE)) {
			ModEntities.initialize();
		} else if (is(event, BuiltInRegistries.ITEM)) {
			ModBlocks.registerItems();
			ModItems.initialize();
		} else if (is(event, BuiltInRegistries.CREATIVE_MODE_TAB)) {
			ModItems.registerCreativeTab();
		} else if (is(event, BuiltInRegistries.FEATURE)) {
			ModWorldGen.initialize();
		}
	}

	private static boolean is(RegisterEvent event, Registry<?> registry) {
		return event.getRegistryKey().equals(registry.key());
	}
}

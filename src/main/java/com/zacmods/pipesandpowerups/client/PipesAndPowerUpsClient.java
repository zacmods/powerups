package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import com.zacmods.pipesandpowerups.ModEntities;

/**
 * Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter.
 * Started from the PipesAndPowerUps constructor, on a client only.
 */
public final class PipesAndPowerUpsClient {
	private PipesAndPowerUpsClient() {
	}

	public static void initialize(IEventBus modBus) {
		modBus.addListener(PipesAndPowerUpsClient::registerRenderers);
		modBus.addListener(PowerUpHud::register);
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntities.FIREBALL, ThrownItemRenderer::new);
	}
}

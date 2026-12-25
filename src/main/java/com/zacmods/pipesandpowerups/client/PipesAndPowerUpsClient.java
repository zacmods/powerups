package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

import com.zacmods.pipesandpowerups.ModEntities;

/**
 * Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter.
 * Started from the PipesAndPowerUps constructor, on a client only.
 */
public final class PipesAndPowerUpsClient {
	private PipesAndPowerUpsClient() {
	}

	public static void initialize(BusGroup modBus) {
		EntityRenderersEvent.RegisterRenderers.getBus(modBus).addListener(event ->
				event.registerEntityRenderer(ModEntities.FIREBALL, ThrownItemRenderer::new));

		AddGuiOverlayLayersEvent.getBus(modBus).addListener(PowerUpHud::register);
	}
}

package com.pipesandpowerups.client;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.fabricmc.api.ClientModInitializer;

import com.pipesandpowerups.ModEntities;

/** Client-only setup: draw fireballs as a flying fire charge. */
public class PipesAndPowerUpsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(ModEntities.FIREBALL, ThrownItemRenderer::new);
	}
}

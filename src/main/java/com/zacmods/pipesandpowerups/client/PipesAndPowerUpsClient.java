package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import com.zacmods.pipesandpowerups.ModEntities;

/** Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter. */
public class PipesAndPowerUpsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.FIREBALL, ThrownItemRenderer::new);
		PowerUpHud.register();
	}
}

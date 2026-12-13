package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.fabricmc.api.ClientModInitializer;

import com.zacmods.pipesandpowerups.ModEntities;

/** Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter. */
public class PipesAndPowerUpsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIREBALL, ThrownItemRenderer::new);
		PowerUpHud.register();
	}
}

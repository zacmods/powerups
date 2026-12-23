package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.RegisterEvent;

import com.zacmods.pipesandpowerups.ModEntities;
import com.zacmods.pipesandpowerups.entity.FireballEntity;

/**
 * Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter.
 * Started from the PipesAndPowerUps constructor, on a client only.
 */
public final class PipesAndPowerUpsClient {
	private PipesAndPowerUpsClient() {
	}

	public static void initialize(BusGroup modBus) {
		// Entity renderers are kept in a client registry, under the same name as their entity type.
		RegisterEvent.getBus(modBus).addListener(event ->
				event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
					EntityRendererProvider<FireballEntity> fireball = ThrownItemRenderer::new;
					helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.FIREBALL), fireball);
				}));

		AddGuiOverlayLayersEvent.BUS.addListener(PowerUpHud::register);
	}
}

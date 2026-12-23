package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import com.zacmods.pipesandpowerups.ModEntities;
import com.zacmods.pipesandpowerups.PipesAndPowerUps;

/** Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter. */
@Mod(value = PipesAndPowerUps.MOD_ID, dist = Dist.CLIENT)
public class PipesAndPowerUpsClient {
	public PipesAndPowerUpsClient(IEventBus modBus) {
		modBus.addListener(RegisterEvent.class, event -> {
			if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
				EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIREBALL, ThrownItemRenderer::new);
			}
		});

		modBus.addListener(RegisterHudLayersEvent.class, PowerUpHud::register);
	}
}

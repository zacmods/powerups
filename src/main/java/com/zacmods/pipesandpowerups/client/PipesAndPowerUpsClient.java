package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import com.zacmods.pipesandpowerups.ModEntities;
import com.zacmods.pipesandpowerups.entity.FireballEntity;
import com.zacmods.pipesandpowerups.PipesAndPowerUps;

/** Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter. */
@Mod(value = PipesAndPowerUps.MOD_ID, dist = Dist.CLIENT)
public class PipesAndPowerUpsClient {
	public PipesAndPowerUpsClient(IEventBus modBus) {
		// Entity renderers are kept in a client registry, under the same name as their entity type.
		modBus.addListener(RegisterEvent.class, event -> {
			if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
				EntityRendererProvider<FireballEntity> fireball = ThrownItemRenderer::new;
				event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.FIREBALL), () -> fireball);
			}
		});

		modBus.addListener(RegisterHudLayersEvent.class, PowerUpHud::register);
	}
}

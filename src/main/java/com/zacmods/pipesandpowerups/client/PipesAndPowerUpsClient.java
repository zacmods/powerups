package com.zacmods.pipesandpowerups.client;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import com.zacmods.pipesandpowerups.ModEntities;
import com.zacmods.pipesandpowerups.PipesAndPowerUps;

/** Client-only setup: draw fireballs as a flying fire charge, and add the on-screen counter. */
@Mod(value = PipesAndPowerUps.MOD_ID, dist = Dist.CLIENT)
public class PipesAndPowerUpsClient {
	public PipesAndPowerUpsClient(IEventBus modBus) {
		modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
				event.registerEntityRenderer(ModEntities.FIREBALL, ThrownItemRenderer::new));

		modBus.addListener(RegisterGuiLayersEvent.class, PowerUpHud::register);
	}
}

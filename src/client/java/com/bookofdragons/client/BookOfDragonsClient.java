package com.bookofdragons.client;

import com.bookofdragons.BookOfDragons;
import com.bookofdragons.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;

public class BookOfDragonsClient implements ClientModInitializer {
	public static final ModelLayerLocation DRAGON_LAYER = new ModelLayerLocation(BookOfDragons.id("dragon"), "main");

	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(DRAGON_LAYER, DragonModel::createLayer);

		EntityRendererProvider<Mob> provider = DragonRenderer::new;
		ModEntities.DRAGONS.values().forEach(type -> EntityRendererRegistry.register(type, provider));
		EntityRendererRegistry.register(ModEntities.ASHEN_TYRANT, provider);
	}
}

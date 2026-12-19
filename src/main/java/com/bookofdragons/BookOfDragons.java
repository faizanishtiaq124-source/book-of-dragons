package com.bookofdragons;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class BookOfDragons implements ModInitializer {
	public static final String MOD_ID = "bookofdragons";
	private static final String BOOK_TAG = "bod_book";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModEntities.init();
		ModItems.init();

		// Every player receives the Book of Dragons once, the first time they join a world.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			if (!player.getTags().contains(BOOK_TAG)) {
				player.addTag(BOOK_TAG);
				player.getInventory().add(new ItemStack(ModItems.BOOK));
			}
		});
	}
}

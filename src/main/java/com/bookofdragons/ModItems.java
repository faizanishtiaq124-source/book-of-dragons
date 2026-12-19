package com.bookofdragons;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModItems {
	private ModItems() {}

	public static final Item BOOK = register("book_of_dragons", Item::new, new Item.Properties().stacksTo(1));
	public static final Item DRAGON_SCALE = register("dragon_scale", Item::new, new Item.Properties());
	// Stats come from netherite so no custom tool/armor material or equipment asset is needed.
	public static final Item DRAGON_BLADE = register("dragon_blade", Item::new,
			new Item.Properties().sword(ToolMaterial.NETHERITE, 4.0F, -2.4F));
	public static final Item DRAGON_CHESTPLATE = register("dragon_chestplate", Item::new,
			new Item.Properties().humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE));

	static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BookOfDragons.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}

	public static void init() {
		// Spawn eggs (entities are already registered when this runs).
		java.util.List<Item> eggs = new java.util.ArrayList<>();
		for (var entry : ModEntities.DRAGONS.entrySet()) {
			eggs.add(egg(entry.getKey(), entry.getValue()));
		}
		eggs.add(egg("ashen_tyrant", ModEntities.ASHEN_TYRANT));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(o -> o.accept(BOOK));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(o -> o.accept(DRAGON_SCALE));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(o -> {
			o.accept(DRAGON_BLADE);
			o.accept(DRAGON_CHESTPLATE);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(o -> eggs.forEach(o::accept));
	}

	private static Item egg(String id, EntityType<?> type) {
		return register(id + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(type));
	}
}

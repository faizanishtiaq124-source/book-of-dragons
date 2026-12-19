package com.bookofdragons;

import java.util.LinkedHashMap;
import java.util.Map;

import net.fabricmc.fabric.api.entity.event.v1.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Items;

public final class ModEntities {
	private ModEntities() {}

	public static final DragonSpecies SHADOWWING = new DragonSpecies("shadowwing", 1.4F, 1.6F, 1.0F,
			60, 8, 0.22, Items.COD, DragonSpecies.Breath.FIRE, 0x18181E, 0x2DC878);
	public static final DragonSpecies STONEHIDE = new DragonSpecies("stonehide", 1.4F, 1.6F, 1.1F,
			85, 9, 0.18, Items.COBBLESTONE, DragonSpecies.Breath.NONE, 0x8C6E46, 0x6E8C46);
	public static final DragonSpecies THORNSPITTER = new DragonSpecies("thornspitter", 1.4F, 1.6F, 1.0F,
			50, 6, 0.22, Items.CHICKEN, DragonSpecies.Breath.POISON, 0x3264C8, 0xE6C83C);
	public static final DragonSpecies CINDERJAW = new DragonSpecies("cinderjaw", 1.4F, 1.6F, 1.4F,
			95, 10, 0.20, Items.BEEF, DragonSpecies.Breath.FIRE, 0xBE281E, 0xFF961E);
	public static final DragonSpecies MISTFANG = new DragonSpecies("mistfang", 1.4F, 1.6F, 1.3F,
			70, 7, 0.20, Items.SPIDER_EYE, DragonSpecies.Breath.POISON, 0x46963C, 0xC8DC46);

	/** species id -> entity type, in registration order. */
	public static final Map<String, EntityType<DragonEntity>> DRAGONS = new LinkedHashMap<>();
	public static EntityType<AshenTyrantEntity> ASHEN_TYRANT;

	public static void init() {
		for (DragonSpecies s : new DragonSpecies[] {SHADOWWING, STONEHIDE, THORNSPITTER, CINDERJAW, MISTFANG}) {
			ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BookOfDragons.id(s.id()));
			EntityType<DragonEntity> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
					EntityType.Builder.<DragonEntity>of((t, level) -> new DragonEntity(t, level, s), MobCategory.CREATURE)
							.sized(s.width() * s.scale(), s.height() * s.scale())
							.clientTrackingRange(10)
							.fireImmune()
							.build(key));
			FabricDefaultAttributeRegistry.register(type, DragonEntity.createAttributes(s));
			DRAGONS.put(s.id(), type);
		}

		ResourceKey<EntityType<?>> bossKey = ResourceKey.create(Registries.ENTITY_TYPE, BookOfDragons.id("ashen_tyrant"));
		ASHEN_TYRANT = Registry.register(BuiltInRegistries.ENTITY_TYPE, bossKey,
				EntityType.Builder.<AshenTyrantEntity>of(AshenTyrantEntity::new, MobCategory.MONSTER)
						.sized(1.4F * AshenTyrantEntity.SCALE, 1.6F * AshenTyrantEntity.SCALE)
						.clientTrackingRange(16)
						.fireImmune()
						.build(bossKey));
		FabricDefaultAttributeRegistry.register(ASHEN_TYRANT, AshenTyrantEntity.createAttributes());
	}
}

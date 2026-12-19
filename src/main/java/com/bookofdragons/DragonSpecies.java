package com.bookofdragons;

import net.minecraft.world.item.Item;

/** Tunable data for one tameable dragon species. */
public record DragonSpecies(
		String id, float width, float height, float scale,
		double health, double damage, double flySpeed,
		Item food, Breath breath, int eggBase, int eggSpot) {

	public enum Breath { NONE, FIRE, POISON }
}

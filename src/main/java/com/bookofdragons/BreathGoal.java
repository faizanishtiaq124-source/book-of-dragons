package com.bookofdragons;

import java.util.EnumSet;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Ranged "breath" attack: a particle stream that damages (and ignites or poisons) the target. */
public class BreathGoal extends Goal {
	private final Mob mob;
	private final DragonSpecies.Breath type;
	private final float damage;
	private final int interval;
	private int cooldown;

	public BreathGoal(Mob mob, DragonSpecies.Breath type, float damage, int interval) {
		this.mob = mob;
		this.type = type;
		this.damage = damage;
		this.interval = interval;
		this.setFlags(EnumSet.of(Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		LivingEntity target = mob.getTarget();
		if (target == null || !target.isAlive()) return false;
		double d = mob.distanceToSqr(target);
		return d > 9.0 && d < 576.0 && mob.hasLineOfSight(target);
	}

	@Override
	public void start() {
		cooldown = 10;
	}

	@Override
	public void tick() {
		LivingEntity target = mob.getTarget();
		if (target == null) return;
		mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
		if (--cooldown > 0) return;
		cooldown = interval;
		if (!(mob.level() instanceof ServerLevel level)) return;

		Vec3 from = mob.getEyePosition();
		Vec3 to = target.getEyePosition();
		Vec3 delta = to.subtract(from);
		int steps = Math.max(2, (int) (delta.length() * 2.0));
		for (int i = 0; i <= steps; i++) {
			Vec3 p = from.add(delta.scale(i / (double) steps));
			level.sendParticles(type == DragonSpecies.Breath.FIRE ? ParticleTypes.FLAME : ParticleTypes.WITCH,
					p.x, p.y, p.z, 1, 0.08, 0.08, 0.08, 0.01);
		}
		target.hurtServer(level, mob.damageSources().mobAttack(mob), damage);
		if (type == DragonSpecies.Breath.FIRE) {
			target.igniteForSeconds(5.0F);
		} else if (type == DragonSpecies.Breath.POISON) {
			target.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
		}
	}
}

package com.bookofdragons;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A tameable, rideable, flying dragon. One class serves every species. */
public class DragonEntity extends TamableAnimal implements DragonLike {
	private final DragonSpecies species;

	public DragonEntity(EntityType<? extends DragonEntity> type, Level level, DragonSpecies species) {
		super(type, level);
		this.species = species;
		this.moveControl = new FlyingMoveControl(this, 20, true);
	}

	public static AttributeSupplier.Builder createAttributes(DragonSpecies s) {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, s.health())
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.FLYING_SPEED, s.flySpeed())
				.add(Attributes.ATTACK_DAMAGE, s.damage())
				.add(Attributes.FOLLOW_RANGE, 40.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		return nav;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		if (species.breath() != DragonSpecies.Breath.NONE) {
			goalSelector.addGoal(2, new BreathGoal(this, species.breath(), (float) species.damage() * 0.7F, 50));
		}
		goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
		goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.2, 10.0F, 3.0F));
		goalSelector.addGoal(8, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
		goalSelector.addGoal(10, new RandomLookAroundGoal(this));

		targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		targetSelector.addGoal(3, new HurtByTargetGoal(this));
		targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, true));
		// Wild dragons also hunt livestock; canAttack() filters out pets, other dragons and tame behaviour.
		targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Animal.class, true));
	}

	/** Decides who this dragon is willing to fight. */
	@Override
	public boolean canAttack(LivingEntity target) {
		if (target instanceof DragonEntity || isOwnedBy(target)) return false;
		if (isTame()) {
			LivingEntity owner = getOwner();
			boolean threatensOwner = owner != null && owner.getLastHurtByMob() == target;
			return (target instanceof Monster || threatensOwner) && super.canAttack(target);
		}
		if (target instanceof Player) return target == getLastHurtByMob() && super.canAttack(target);
		if (target instanceof TamableAnimal) return false;
		return super.canAttack(target);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(species.food());
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return null;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean isFood = stack.is(species.food());

		if (!isTame()) {
			if (isFood) {
				if (!level().isClientSide()) {
					stack.consume(1, player);
					if (random.nextInt(3) == 0) {
						tame(player);
						navigation.stop();
						setTarget(null);
						level().broadcastEntityEvent(this, (byte) 7);
					} else {
						level().broadcastEntityEvent(this, (byte) 6);
					}
				}
				return InteractionResult.SUCCESS;
			}
			return super.mobInteract(player, hand);
		}

		if (isOwnedBy(player)) {
			if (isFood && getHealth() < getMaxHealth()) {
				if (!level().isClientSide()) {
					stack.consume(1, player);
					heal(8.0F);
				}
				return InteractionResult.SUCCESS;
			}
			if (!level().isClientSide()) player.startRiding(this);
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public LivingEntity getControllingPassenger() {
		if (isTame() && getFirstPassenger() instanceof Player player) return player;
		return super.getControllingPassenger();
	}

	/** Fly where the rider looks: forward moves along the view direction, back slows down. */
	@Override
	public void travel(Vec3 input) {
		if (isVehicle() && isTame() && getControllingPassenger() instanceof Player rider) {
			setYRot(rider.getYRot());
			yRotO = getYRot();
			setXRot(rider.getXRot() * 0.5F);
			setRot(getYRot(), getXRot());
			yBodyRot = getYRot();
			yHeadRot = yBodyRot;
			setNoGravity(true);

			double forward = rider.zza;
			Vec3 thrust = Vec3.ZERO;
			if (forward > 0) thrust = rider.getLookAngle().scale(species.flySpeed() * 0.9);
			else if (forward < 0) thrust = rider.getLookAngle().scale(-0.04);
			setDeltaMovement(getDeltaMovement().scale(0.85).add(thrust));
			move(MoverType.SELF, getDeltaMovement());
			return;
		}
		super.travel(input);
	}

	@Override
	public void tick() {
		super.tick();
		resetFallDistance();
	}

	@Override
	public String dragonTexture() {
		return species.id();
	}

	@Override
	public float modelScale() {
		return species.scale();
	}
}

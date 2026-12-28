package de.derpvpclient.lostchapters.fjord.entity;

import de.derpvpclient.lostchapters.fjord.FjordAdvancements;
import de.derpvpclient.lostchapters.fjord.FjordSounds;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindLiquidGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Orca: zieht in kleinen Gruppen durch den Fjord, jagt Fische, springt und bläst. Fährt jemand Boot, schwimmt sie neben ihm her. Menschen tut sie nichts. */
public class Orca extends AgeableWaterCreature {
	private static final byte BLOW = 64, FED = 65;
	/** So lange begleitet sie nach einer Fütterung auch weit entfernte Boote. */
	private static final int FRIENDLY = 6000;
	private int breath = 200, leapDelay = 100, friendly;
	private boolean airborne;

	public Orca(EntityType<? extends Orca> type, Level level) {
		super(type, level);
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 8, 0.02F, 0.1F, true);
		this.lookControl = new SmoothSwimmingLookControl(this, 10);
		this.xpReward = 3;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 1.2).add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new TryFindLiquidGoal(this, FluidTags.DOLPHIN_TRIES_TO_FIND));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new EscortGoal());
		this.goalSelector.addGoal(3, new BlowGoal());
		this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.3, true));
		this.goalSelector.addGoal(5, new PodGoal());
		this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 1.0, 10));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, AbstractFish.class, 900, true, false, (target, level) -> !this.isBaby()));
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WaterBoundPathNavigation(this, level);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		this.setXRot(0);
		return super.finalizeSpawn(level, difficulty, reason, group != null ? group : new AgeableMob.AgeableMobGroupData(0.15F));
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return FjordEntities.ORCA.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	public float getAgeScale() {
		return this.isBaby() ? 0.55F : 1.0F;
	}

	/** Atmet Luft, braucht aber nicht zu ersticken: Auftauchen ist Verhalten, keine Gefahr. */
	@Override
	protected void handleAirSupply(int before) {
		this.setAirSupply(this.getMaxAirSupply());
	}

	@Override
	public int getMaxHeadXRot() {
		return 1;
	}

	@Override
	public int getMaxHeadYRot() {
		return 1;
	}

	@Override
	protected void travelInWater(Vec3 input, double gravity, boolean falling, double oldY) {
		this.moveRelative(this.getSpeed(), input);
		this.move(MoverType.SELF, this.getDeltaMovement());
		this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
		if (this.getTarget() == null) this.addDeltaMovement(0, -0.005, 0);
	}

	/** Höhe der Wasseroberfläche über ihr, NaN ohne Wasser oder bei mehr als 24 Blöcken Tiefe. */
	double surface() {
		BlockPos p = this.blockPosition();
		for (int i = 0; i < 24; i++, p = p.above()) if (!this.level().getFluidState(p).is(FluidTags.WATER)) return i == 0 ? Double.NaN : p.getY() - 0.12;
		return Double.NaN;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			if (this.isInWater() && this.getDeltaMovement().lengthSqr() > 0.03) {
				Vec3 back = this.getViewVector(0).scale(-1.6);
				for (int i = 0; i < 2; i++) this.level().addParticle(ParticleTypes.DOLPHIN, this.getX() + back.x + this.random.nextGaussian() * 0.3, this.getY(0.5) + back.y, this.getZ() + back.z + this.random.nextGaussian() * 0.3, 0, 0, 0);
			}
			return;
		}
		if (this.breath > 0) this.breath--;
		if (this.leapDelay > 0) this.leapDelay--;
		if (this.friendly > 0) this.friendly--;
		if (this.isInWater()) {
			if (this.airborne) {
				this.airborne = false;
				this.playSound(FjordSounds.ORCA_SPLASH, 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
				((ServerLevel) this.level()).sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.8, this.getZ(), 60, 0.9, 0.2, 0.9, 0.2);
			}
		} else if (this.onGround()) {
			// Gestrandet: zappelt sich zurück.
			this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextFloat() - 0.5) * 0.4, 0.35, (this.random.nextFloat() - 0.5) * 0.4));
			this.setOnGround(false);
			this.needsSync = true;
		} else if (this.airborne) {
			Vec3 v = this.getDeltaMovement();
			this.setXRot((float) Math.clamp(-Mth.atan2(v.y, Math.max(0.2, v.horizontalDistance())) * Mth.RAD_TO_DEG, -60, 60));
		}
	}

	private void blow() {
		this.breath = 700 + this.random.nextInt(700);
		this.level().broadcastEntityEvent(this, BLOW);
		this.playSound(FjordSounds.ORCA_BLOW, 1.2F, 0.9F + this.random.nextFloat() * 0.2F);
	}

	/** Springt in Blickrichtung aus dem Wasser. */
	void leap() {
		this.leapDelay = 160 + this.random.nextInt(300);
		Vec3 ahead = Vec3.directionFromRotation(0, this.getYRot());
		this.setDeltaMovement(ahead.x * 0.55, 0.85, ahead.z * 0.55);
		this.needsSync = true;
		this.airborne = true;
		this.playSound(FjordSounds.ORCA_SPLASH, 1.0F, 1.1F);
	}

	boolean canLeap() {
		double surface = this.surface();
		if (this.leapDelay > 0 || Double.isNaN(surface) || surface - this.getY() > 2.2) return false;
		Vec3 ahead = Vec3.directionFromRotation(0, this.getYRot());
		for (int i = 0; i <= 6; i += 2) {
			BlockPos p = BlockPos.containing(this.getX() + ahead.x * i, surface - 0.5, this.getZ() + ahead.z * i);
			if (!this.level().getFluidState(p).is(FluidTags.WATER) || !this.level().getFluidState(p.below(2)).is(FluidTags.WATER) || !this.level().getBlockState(p.above(3)).isAir()) return false;
		}
		return true;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == BLOW) {
			Vec3 at = this.position().add(this.getViewVector(1).scale(0.8));
			for (int i = 0; i < 26; i++) this.level().addParticle(i % 3 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, at.x + this.random.nextGaussian() * 0.06, this.getY() + this.getBbHeight() + 0.1, at.z + this.random.nextGaussian() * 0.06,
				this.random.nextGaussian() * 0.03, 0.25 + this.random.nextDouble() * 0.25, this.random.nextGaussian() * 0.03);
		} else if (id == FED) {
			for (int i = 0; i < 6; i++) this.level().addParticle(ParticleTypes.HEART, this.getRandomX(1), this.getRandomY() + 0.6, this.getRandomZ(1), 0, 0.02, 0);
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ItemTags.FISHES)) return super.mobInteract(player, hand);
		if (!this.level().isClientSide()) {
			stack.consume(1, player);
			this.heal(6);
			if (this.canAgeUp()) this.ageUp(getSpeedUpSecondsWhenFeeding(-this.age), true);
			this.friendly = FRIENDLY;
			this.leapDelay = Math.min(this.leapDelay, 30);
			this.setPersistenceRequired();
			this.level().broadcastEntityEvent(this, FED);
			this.playSound(FjordSounds.ORCA_AMBIENT, 1.0F, 1.2F);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Friendly", this.friendly);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.friendly = input.getIntOr("Friendly", 0);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return FjordSounds.ORCA_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FjordSounds.ORCA_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return FjordSounds.ORCA_DEATH;
	}

	// ---------- Verhalten ----------

	/** Taucht auf und bläst. */
	private class BlowGoal extends Goal {
		private double surface;
		private int ticks;

		BlowGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return Orca.this.breath == 0 && !Double.isNaN(this.surface = Orca.this.surface());
		}

		@Override
		public boolean canContinueToUse() {
			return Orca.this.breath == 0 && this.ticks < 200;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 0;
		}

		@Override
		public void stop() {
			if (Orca.this.breath == 0) Orca.this.breath = 200;
		}

		@Override
		public void tick() {
			if (this.ticks++ % 15 == 0) {
				Vec3 ahead = Orca.this.position().add(Vec3.directionFromRotation(0, Orca.this.getYRot()).scale(5));
				Orca.this.getNavigation().moveTo(ahead.x, this.surface - 0.6, ahead.z, 1.0);
			}
			if (Orca.this.getY() < this.surface - 1.0) Orca.this.addDeltaMovement(0, 0.012, 0);
			else if (Orca.this.breath == 0) Orca.this.blow();
		}
	}

	/** Schwimmt neben einem Boot her, das ein Spieler steuert. */
	private class EscortGoal extends Goal {
		private @Nullable AbstractBoat boat;
		private int side = 1, still, ticks;

		EscortGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		private static boolean sails(AbstractBoat boat) {
			return boat.isAlive() && boat.isInWater() && boat.getControllingPassenger() instanceof Player;
		}

		@Override
		public boolean canUse() {
			if (!Orca.this.isInWater() || Orca.this.random.nextInt(this.adjustedTickDelay(20)) != 0) return false;
			int reach = Orca.this.friendly > 0 ? 48 : 20;
			this.boat = Orca.this.level().getEntitiesOfClass(AbstractBoat.class, Orca.this.getBoundingBox().inflate(reach, 12, reach), b -> sails(b) && b.getKnownMovement().horizontalDistance() > 0.05)
				.stream().min(Comparator.comparingDouble(Orca.this::distanceToSqr)).orElse(null);
			return this.boat != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.boat != null && sails(this.boat) && this.still < 200 && Orca.this.distanceToSqr(this.boat) < 64 * 64;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.still = this.ticks = 0;
			// Jede sucht sich die Seite, auf der weniger schwimmen.
			int right = 0, left = 0;
			for (Orca o : Orca.this.level().getEntitiesOfClass(Orca.class, this.boat.getBoundingBox().inflate(9), o -> o != Orca.this)) if (this.off(o) > 0) right++;
			else left++;
			this.side = right == left ? this.off(Orca.this) > 0 ? 1 : -1 : right < left ? 1 : -1;
		}

		private double off(Entity e) {
			Vec3 ahead = Vec3.directionFromRotation(0, this.boat.getYRot()), to = e.position().subtract(this.boat.position());
			return to.x * -ahead.z + to.z * ahead.x;
		}

		@Override
		public void tick() {
			if (this.boat == null) return;
			this.ticks++;
			Vec3 going = this.boat.getKnownMovement().multiply(1, 0, 1), ahead = Vec3.directionFromRotation(0, this.boat.getYRot());
			this.still = going.length() < 0.05 ? this.still + 1 : 0;
			if (Orca.this.airborne || !Orca.this.isInWater()) return;
			double surface = Orca.this.surface(), wide = this.boat.getBbWidth() / 2 + 2.2 + Orca.this.getId() % 3 * 0.7, along = Orca.this.getId() % 5 - 1.5;
			Vec3 goal = this.boat.position().add(ahead.scale(along)).add(-ahead.z * this.side * wide, 0, ahead.x * this.side * wide);
			double y = (Double.isNaN(surface) ? goal.y : surface) - 1.35 + Math.sin(this.ticks * 0.07) * 0.45;
			Vec3 way = new Vec3(goal.x, y, goal.z).subtract(Orca.this.position());
			boolean near = way.horizontalDistanceSqr() < 25;
			Vec3 wish = going.add(way.scale(near ? 0.08 : 0.12));
			double max = Math.max(0.3, going.length() + 0.35);
			if (wish.length() > max) wish = wish.normalize().scale(max);
			Orca.this.getNavigation().stop();
			Orca.this.setDeltaMovement(Orca.this.getDeltaMovement().lerp(wish, 0.25));
			if (wish.horizontalDistance() > 0.04) {
				float yaw = (float) (Mth.atan2(wish.z, wish.x) * Mth.RAD_TO_DEG) - 90;
				Orca.this.setYRot(Mth.rotLerp(0.2F, Orca.this.getYRot(), yaw));
				Orca.this.yBodyRot = Orca.this.yHeadRot = Orca.this.getYRot();
				Orca.this.setXRot(Mth.lerp(0.2F, Orca.this.getXRot(), (float) (-Mth.atan2(wish.y, wish.horizontalDistance()) * Mth.RAD_TO_DEG)));
			}
			if (!near) return;
			if (this.boat instanceof Longship ship) ship.escorted();
			if (this.ticks > 60 && going.length() > 0.1) {
				for (Entity e : this.boat.getPassengers()) if (e instanceof ServerPlayer p) FjordAdvancements.award(p, "escort");
				if (Orca.this.canLeap() && Orca.this.random.nextInt(20) == 0) Orca.this.leap();
			}
			if (Orca.this.breath == 0 && surface - Orca.this.getY() < 1.4) Orca.this.blow();
		}

		@Override
		public void stop() {
			this.boat = null;
		}
	}

	/** Bleibt bei der Gruppe und springt ab und zu. */
	private class PodGoal extends Goal {
		private @Nullable Orca other;
		private int ticks;

		PodGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (Orca.this.random.nextInt(this.adjustedTickDelay(30)) != 0) return false;
			if (Orca.this.canLeap()) {
				Orca.this.leap();
				return false;
			}
			this.other = Orca.this.level().getEntitiesOfClass(Orca.class, Orca.this.getBoundingBox().inflate(32, 12, 32), o -> o != Orca.this && !o.isBaby()).stream().min(Comparator.comparingDouble(Orca.this::distanceToSqr)).orElse(null);
			return this.other != null && Orca.this.distanceToSqr(this.other) > 9 * 9;
		}

		@Override
		public boolean canContinueToUse() {
			return this.other != null && this.other.isAlive() && this.ticks < 160 && Orca.this.distanceToSqr(this.other) > 5 * 5;
		}

		@Override
		public void start() {
			this.ticks = 0;
		}

		@Override
		public void tick() {
			if (this.other != null && this.ticks++ % 5 == 0) Orca.this.getNavigation().moveTo(this.other, 1.2);
		}
	}
}

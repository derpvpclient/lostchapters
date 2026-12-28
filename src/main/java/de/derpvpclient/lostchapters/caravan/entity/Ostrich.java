package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

/** Strauß: friedlich und sehr schnell. Am Nest stampft er erst zur Warnung, wer dann nicht geht, bekommt einen Tritt. */
public class Ostrich extends Animal {
	private static final EntityDataAccessor<Boolean> STOMPING = SynchedEntityData.defineId(Ostrich.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> PECKING = SynchedEntityData.defineId(Ostrich.class, EntityDataSerializers.BOOLEAN);
	private static final int NEST = 10, CLOSE = 6;
	private @Nullable BlockPos nest;
	/** Weiche Übergänge für das Modell (nur Client). */
	public float stomp, oStomp, peck, oPeck;

	public Ostrich(EntityType<? extends Ostrich> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 6.0)
			.add(Attributes.ATTACK_KNOCKBACK, 1.6).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.SAFE_FALL_DISTANCE, 6.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new WarnGoal());
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.5, true));
		this.goalSelector.addGoal(3, new PanicGoal(this, 1.7) {
			@Override
			public boolean canUse() {
				return Ostrich.this.getTarget() == null && super.canUse();
			}
		});
		this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(5, new TemptGoal(this, 1.1, s -> s.is(CaravanTags.DESERT_ANIMAL_FOOD), false));
		this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(7, new PeckGoal());
		this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(STOMPING, false).define(PECKING, false);
	}

	@Override
	public EntityDimensions getDefaultDimensions(Pose pose) {
		return super.getDefaultDimensions(pose).scale(this.isBaby() ? 0.9F : 1.0F);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) {
			this.oStomp = this.stomp;
			this.oPeck = this.peck;
			this.stomp = Math.clamp(this.stomp + (this.entityData.get(STOMPING) ? 0.2F : -0.2F), 0.0F, 1.0F);
			this.peck = Math.clamp(this.peck + (this.entityData.get(PECKING) ? 0.12F : -0.12F), 0.0F, 1.0F);
			return;
		}
		if (this.isBaby()) return;
		if ((this.tickCount + this.getId()) % 60 == 0) this.nest = this.findNest(level);
		// Lässt ab, sobald der Störenfried weit genug vom Nest weg ist.
		if (this.getTarget() != null && this.tickCount % 20 == 0) {
			BlockPos home = this.nest != null ? this.nest : this.blockPosition();
			if (!this.getTarget().blockPosition().closerThan(home, 18)) this.setTarget(null);
		}
	}

	private @Nullable BlockPos findNest(ServerLevel level) {
		return this.nearestBlock(NEST, 3, p -> level.getBlockState(p).is(CaravanBlocks.OSTRICH_EGG));
	}

	private @Nullable BlockPos nearestBlock(int range, int high, java.util.function.Predicate<BlockPos> test) {
		BlockPos best = null, at = this.blockPosition();
		for (BlockPos p : BlockPos.betweenClosed(at.offset(-range, -high, -range), at.offset(range, high, range)))
			if ((best == null || p.distSqr(at) < best.distSqr(at)) && test.test(p)) best = p.immutable();
		return best;
	}

	/** Statt eines Jungtiers liegt nach der Paarung ein Ei im Sand. */
	@Override
	public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
		this.finalizeSpawnChildFromBreeding(level, partner, null);
		BlockPos at = this.blockPosition();
		if (level.getBlockState(at).canBeReplaced() && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP))
			level.setBlock(at, CaravanBlocks.OSTRICH_EGG.defaultBlockState(), Block.UPDATE_ALL);
		else this.spawnAtLocation(level, CaravanBlocks.OSTRICH_EGG);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CaravanTags.DESERT_ANIMAL_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CaravanEntities.OSTRICH.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return CaravanSounds.OSTRICH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CaravanSounds.OSTRICH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CaravanSounds.OSTRICH_DEATH;
	}

	/** Drei Stampfer als Warnung, dann erst der Angriff. */
	private class WarnGoal extends Goal {
		private @Nullable Player intruder;
		private int ticks;

		WarnGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		private @Nullable Player find() {
			if (Ostrich.this.nest == null || Ostrich.this.isBaby() || Ostrich.this.getTarget() != null) return null;
			Player p = Ostrich.this.level().getNearestPlayer(Ostrich.this.nest.getX() + 0.5, Ostrich.this.nest.getY(), Ostrich.this.nest.getZ() + 0.5, CLOSE, true);
			return p != null && !p.isCreative() && Ostrich.this.distanceToSqr(p) < 16 * 16 ? p : null;
		}

		@Override
		public boolean canUse() {
			this.intruder = this.find();
			return this.intruder != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks < 60 && this.intruder != null && this.find() != null;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 0;
			Ostrich.this.getNavigation().stop();
			Ostrich.this.entityData.set(STOMPING, true);
		}

		@Override
		public void tick() {
			if (this.intruder == null) return;
			Ostrich.this.getLookControl().setLookAt(this.intruder);
			if (this.ticks++ % 20 == 5 && Ostrich.this.level() instanceof ServerLevel level) {
				Ostrich.this.playSound(CaravanSounds.OSTRICH_STOMP, 1.0F, 1.0F);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Ostrich.this.getBlockStateOn()), Ostrich.this.getX(), Ostrich.this.getY() + 0.1, Ostrich.this.getZ(), 10, 0.3, 0.05, 0.3, 0.05);
			}
			if (this.ticks >= 60) Ostrich.this.setTarget(this.intruder);
		}

		@Override
		public void stop() {
			Ostrich.this.entityData.set(STOMPING, false);
		}
	}

	/** Pickt eine Weile im Sand. */
	private class PeckGoal extends Goal {
		private int ticks;

		PeckGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return Ostrich.this.random.nextInt(400) == 0 && Ostrich.this.onGround();
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks > 0;
		}

		@Override
		public void start() {
			this.ticks = this.adjustedTickDelay(60);
			Ostrich.this.getNavigation().stop();
			Ostrich.this.entityData.set(PECKING, true);
		}

		@Override
		public void tick() {
			this.ticks--;
		}

		@Override
		public void stop() {
			Ostrich.this.entityData.set(PECKING, false);
		}
	}
}

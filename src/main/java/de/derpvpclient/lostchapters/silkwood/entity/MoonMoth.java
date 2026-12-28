package de.derpvpclient.lostchapters.silkwood.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkLights;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Mondfalter: fliegt zum hellsten Licht, umkreist es und ruht sich dort oder auf einer Mondblüte aus. Wo er war, wachsen Pflanzen schneller. */
public class MoonMoth extends Animal {
	private static final EntityDataAccessor<Boolean> RESTING = SynchedEntityData.defineId(MoonMoth.class, EntityDataSerializers.BOOLEAN);
	public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, Ids.of("moon_moth_food"));
	/** Für die weiche Bewegung (nur Client): 1 = Flügel ruhig ausgebreitet. */
	public float calm, oCalm;

	public MoonMoth(EntityType<? extends MoonMoth> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl<>(this, 20, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanFloat(true);
		return nav;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, this::isFood, false));
		this.goalSelector.addGoal(4, new LightGoal());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(RESTING, false);
	}

	public boolean isResting() {
		return this.entityData.get(RESTING);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level) {
			if (!this.isNoAi() && this.random.nextInt(500) == 0) this.growNearby(level);
		} else {
			this.oCalm = this.calm;
			this.calm = Math.clamp(this.calm + (this.isResting() ? 0.08F : -0.2F), 0.0F, 1.0F);
			if (!this.isResting() && this.random.nextInt(12) == 0) this.level().addParticle(ParticleTypes.WAX_ON, this.getRandomX(0.8), this.getY() + 0.1, this.getRandomZ(0.8), 0, -0.6, 0);
		}
	}

	/** Bestäubt eine einzelne Pflanze im Umkreis: Feldfrüchte und Setzlinge, kein Gras. */
	public boolean growNearby(ServerLevel level) {
		for (int i = 0; i < 24; i++) {
			BlockPos pos = this.blockPosition().offset(this.random.nextInt(7) - 3, this.random.nextInt(5) - 3, this.random.nextInt(7) - 3);
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof BonemealableBlock plant) || plant.getType() != BonemealableBlock.Type.GROWER || !plant.isValidBonemealTarget(level, pos, state, BonemealSource.INTERACTION)) continue;
			if (plant.isBonemealSuccess(level, this.random, pos, state, BonemealSource.INTERACTION)) plant.performBonemeal(level, this.random, pos, state, BonemealSource.INTERACTION);
			level.levelEvent(1505, pos, 5);
			return true;
		}
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		this.entityData.set(RESTING, false);
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(FOOD);
	}

	/** Aus dem Ei schlüpft wieder eine Raupe. */
	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return SilkMobs.SILKWORM.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	public boolean canBeABaby() {
		return false;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isResting() ? null : SilkMobSounds.MOTH_FLUTTER;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SilkMobSounds.MOTH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SilkMobSounds.MOTH_DEATH;
	}

	private class LightGoal extends Goal {
		private @Nullable BlockPos lamp;
		private @Nullable Player carrier;
		private @Nullable Vec3 goal, seat;
		private int search, mood;
		private float angle;

		LightGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return true;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.search = 0;
			this.mood = 160 + MoonMoth.this.random.nextInt(160);
		}

		@Override
		public void stop() {
			MoonMoth.this.entityData.set(RESTING, false);
			this.seat = null;
		}

		private void look(ServerLevel level) {
			MoonMoth m = MoonMoth.this;
			this.lamp = SilkLights.brightest(level, m.blockPosition(), 24, 12, (p, s) -> true);
			double best = this.lamp == null ? 0 : SilkLights.pull(level.getBlockState(this.lamp)) - Math.sqrt(this.lamp.distSqr(m.blockPosition())) * 0.2;
			this.carrier = null;
			for (Player p : level.players()) {
				double score = 15 - p.distanceTo(m) * 0.2;
				if (p.isSpectator() || p.distanceTo(m) > 24 || score <= best || !SilkLights.carriesLight(p)) continue;
				best = score;
				this.carrier = p;
			}
		}

		/** Landeplatz: eine Mondblüte in der Nähe, sonst oben auf der Lampe. */
		private @Nullable Vec3 findSeat(ServerLevel level) {
			BlockPos from = this.lamp != null ? this.lamp : MoonMoth.this.blockPosition();
			var bloom = BuiltInRegistries.BLOCK.getOptional(Ids.of("moonbloom"));
			if (bloom.isPresent()) for (BlockPos p : BlockPos.betweenClosed(from.offset(-6, -4, -6), from.offset(6, 3, 6)))
				if (level.getBlockState(p).is(bloom.get()) && level.getBlockState(p.above()).isAir()) return new Vec3(p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5);
			if (this.lamp == null || !level.getBlockState(this.lamp.above()).isAir()) return null;
			var shape = level.getBlockState(this.lamp).getShape(level, this.lamp);
			return new Vec3(this.lamp.getX() + 0.5, this.lamp.getY() + (shape.isEmpty() ? 0.6 : shape.max(net.minecraft.core.Direction.Axis.Y)), this.lamp.getZ() + 0.5);
		}

		@Override
		public void tick() {
			MoonMoth m = MoonMoth.this;
			if (!(m.level() instanceof ServerLevel level)) return;
			if (--this.search <= 0) {
				this.search = 40 + m.random.nextInt(20);
				BlockPos before = this.lamp;
				this.look(level);
				if (this.seat != null && (this.carrier != null || this.lamp == null || !this.lamp.equals(before))) this.leave();
				if (this.lamp == null && this.carrier == null) this.goal = Flight.wander(m, 9);
			}
			if (--this.mood <= 0) {
				if (this.seat != null) this.leave();
				else {
					this.seat = this.carrier != null ? null : this.findSeat(level);
					this.mood = 200 + m.random.nextInt(300);
				}
			}
			if (this.seat != null) {
				boolean there = m.position().distanceToSqr(this.seat) < 0.03;
				m.entityData.set(RESTING, there);
				if (there) m.setDeltaMovement(Vec3.ZERO);
				else Flight.steer(m, this.seat, 0.16, 12);
				return;
			}
			m.entityData.set(RESTING, false);
			Vec3 light = this.carrier != null && this.carrier.isAlive() ? this.carrier.getEyePosition() : this.lamp != null ? Vec3.atCenterOf(this.lamp) : null;
			if (light == null) {
				if (this.goal != null) Flight.steer(m, this.goal.add(0, Math.sin(m.tickCount * 0.15) * 0.8, 0), 0.14, 12);
				return;
			}
			double far = m.position().distanceTo(light);
			if (far > 6) {
				if (!m.getNavigation().isInProgress()) m.getNavigation().moveTo(light.x, light.y + 1, light.z, 1.0);
				if (m.getNavigation().isInProgress()) return;
			} else m.getNavigation().stop();
			// Kreist in Schlangenlinien, mal enger, mal weiter.
			this.angle += 0.085F;
			double r = 1.7 + Math.sin(m.tickCount * 0.037) * 0.5;
			Flight.steer(m, light.add(Math.cos(this.angle) * r, 0.2 + Math.sin(m.tickCount * 0.13) * 0.55, Math.sin(this.angle) * r), 0.24, 16);
		}

		private void leave() {
			this.seat = null;
			this.mood = 160 + MoonMoth.this.random.nextInt(260);
		}
	}
}

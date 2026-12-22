package de.derpvpclient.lostchapters.prehistoric;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Triceratops: friedliches Herdentier. Greift man eins an, stürmt die ganze Herde. Vor dem Sturm scharrt es und legt die Richtung fest,
 * man kann also zur Seite springen. Rennt es gegen einen Baum oder Fels, ist es drei Sekunden benommen. Raptoren greift es von selbst an.
 */
public class Triceratops extends PrehistoricAnimal {
	public static final int SCRAPE = 1;
	public static final int CHARGE = 2;
	public static final int STUNNED = 3;

	public Triceratops(EntityType<? extends Triceratops> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.ATTACK_DAMAGE, 8.0)
			.add(Attributes.ARMOR, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.FOLLOW_RANGE, 20.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new ChargeGoal());
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, s -> s.is(PrehistoricSetup.PLANT_EATER_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Raptor.class, 20, true, false, (target, level) -> this.distanceToSqr(target) < 100));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(PrehistoricSetup.PLANT_EATER_FOOD);
	}

	@Override
	protected Block egg() {
		return PrehistoricSetup.TRICERATOPS_EGG;
	}

	@Override
	public void onEggStolen(Player thief) {
		if (!this.isBaby()) this.setTarget(thief);
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.RAVAGER_STEP, 0.25F, 0.9F);
	}

	/** Anlauf nehmen, scharren, geradeaus stürmen. Läuft auch das Benommensein nach einem Aufprall ab. */
	private class ChargeGoal extends Goal {
		private static final int SCRAPE_TICKS = 28;
		private static final int CHARGE_TICKS = 32;
		private static final int STUN_TICKS = 60;
		private int ticks;
		private int cooldown;
		private Vec3 direction = Vec3.ZERO;

		ChargeGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = Triceratops.this.getTarget();
			return target != null && target.isAlive() && !Triceratops.this.isBaby();
		}

		@Override
		public boolean canContinueToUse() {
			return Triceratops.this.action() != IDLE || this.canUse();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.cooldown = 0;
			this.ticks = 0;
		}

		@Override
		public void stop() {
			Triceratops.this.setAction(IDLE);
			Triceratops.this.getNavigation().stop();
		}

		@Override
		public void tick() {
			Triceratops self = Triceratops.this;
			LivingEntity target = self.getTarget();
			switch (self.action()) {
				case SCRAPE -> this.scrape(self, target);
				case CHARGE -> this.charge(self);
				case STUNNED -> {
					self.getNavigation().stop();
					if (++this.ticks % 8 == 0) ((ServerLevel) self.level()).sendParticles(ParticleTypes.CRIT, self.getX(), self.getY() + 1.9, self.getZ(), 4, 0.5, 0.1, 0.5, 0.05);
					if (this.ticks >= STUN_TICKS) this.next(self, IDLE, 10);
				}
				default -> {
					if (target == null) return;
					self.getLookControl().setLookAt(target);
					double distance = self.distanceToSqr(target);
					boolean ready = --this.cooldown <= 0 && self.onGround() && distance < 144 && self.getSensing().hasLineOfSight(target);
					if (ready && distance > 9) {
						self.getNavigation().stop();
						self.playSound(PrehistoricSetup.sound("triceratops", "warn"), 1.5F, 1.0F);
						this.next(self, SCRAPE, 0);
					} else if (distance > 100) {
						if (self.tickCount % 10 == 0) self.getNavigation().moveTo(target, 1.4);
					} else if (distance <= 9 && self.getNavigation().isDone()) {
						// Zu nah für einen Sturm: erst Abstand gewinnen.
						Vec3 away = self.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(6).add(self.position());
						self.getNavigation().moveTo(away.x, self.getY(), away.z, 1.6);
						if (self.getNavigation().isDone() && ready) this.next(self, SCRAPE, 0);
					}
				}
			}
		}

		private void scrape(Triceratops self, LivingEntity target) {
			this.ticks++;
			// Acht Ticks vor dem Start steht die Richtung fest.
			if (target != null && this.ticks < SCRAPE_TICKS - 8) {
				Vec3 to = target.position().subtract(self.position()).multiply(1, 0, 1);
				if (to.lengthSqr() > 0.01) this.direction = to.normalize();
			}
			this.face(self);
			if (this.ticks % 7 == 0) {
				BlockState ground = self.level().getBlockState(self.getBlockPosBelowThatAffectsMyMovement());
				if (!ground.isAir()) ((ServerLevel) self.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), self.getX(), self.getY() + 0.1, self.getZ(), 14, 0.5, 0.05, 0.5, 0.1);
			}
			if (this.ticks >= SCRAPE_TICKS) this.next(self, this.direction == Vec3.ZERO ? IDLE : CHARGE, 0);
		}

		private void charge(Triceratops self) {
			this.ticks++;
			this.face(self);
			self.setDeltaMovement(this.direction.x * 0.62, self.getDeltaMovement().y, this.direction.z * 0.62);
			ServerLevel level = (ServerLevel) self.level();
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, self.getBoundingBox().inflate(0.4, 0.0, 0.4), e -> e != self && !(e instanceof Triceratops))) {
				if (!self.doHurtTarget(level, e)) continue;
				e.push(this.direction.x * 1.1, 0.45, this.direction.z * 1.1);
				e.syncVelocity = true;
				self.playSound(SoundEvents.GOAT_RAM_IMPACT, 1.5F, 0.6F);
				this.next(self, IDLE, 50);
				return;
			}
			if (self.horizontalCollision && this.ticks > 3) {
				self.playSound(SoundEvents.GOAT_RAM_IMPACT, 2.0F, 0.5F);
				this.next(self, STUNNED, 0);
			} else if (this.ticks >= CHARGE_TICKS) {
				this.next(self, IDLE, 30);
			}
		}

		private void face(Triceratops self) {
			float yaw = (float) (Mth.atan2(this.direction.z, this.direction.x) * Mth.RAD_TO_DEG) - 90.0F;
			self.setYRot(Mth.approachDegrees(self.getYRot(), yaw, 15.0F));
			self.yBodyRot = self.getYRot();
			self.yHeadRot = self.getYRot();
		}

		private void next(Triceratops self, int action, int cooldown) {
			self.setAction(action);
			this.ticks = 0;
			this.cooldown = cooldown;
		}
	}
}

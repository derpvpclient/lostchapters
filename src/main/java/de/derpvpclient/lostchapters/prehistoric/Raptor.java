package de.derpvpclient.lostchapters.prehistoric;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * Raptor: jagt im Rudel und nur von hinten. Sieht man ihn an, stellt er den Federkamm auf, faucht und umkreist einen auf Abstand.
 * Schaut man weg, schleicht er heran und springt. Man hält ihn also mit dem Blick in Schach, aber das Rudel kommt von mehreren Seiten.
 */
public class Raptor extends PrehistoricAnimal {
	public static final int SNEAK = 1;
	public static final int THREATEN = 2;
	public static final int POUNCE = 3;

	public Raptor(EntityType<? extends Raptor> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 4.0)
			.add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new StalkGoal());
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(PrehistoricSetup.RAPTOR_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, level) ->
			!this.isBaby() && level.getDifficulty() != Difficulty.PEACEFUL && this.distanceToSqr(target) < 256 && !this.isInLove() && !target.isHolding(s -> s.is(PrehistoricSetup.RAPTOR_FOOD))));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 60, true, false, (target, level) ->
			!this.isBaby() && (target instanceof Chicken || target instanceof Rabbit || target instanceof Triceratops t && t.isBaby())));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(PrehistoricSetup.RAPTOR_FOOD);
	}

	@Override
	protected Block egg() {
		return PrehistoricSetup.RAPTOR_EGG;
	}

	@Override
	public void onEggStolen(Player thief) {
		if (!this.isBaby()) this.setTarget(thief);
	}

	private class StalkGoal extends Goal {
		private int pounce;
		private int rest;
		private int side = 1;
		private int hiss;
		private boolean bitten;

		StalkGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = Raptor.this.getTarget();
			return target != null && target.isAlive() && Raptor.this.canAttack(target);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.pounce = 0;
			this.rest = 0;
			this.side = Raptor.this.getRandom().nextBoolean() ? 1 : -1;
		}

		@Override
		public void stop() {
			Raptor.this.setAction(IDLE);
			Raptor.this.getNavigation().stop();
			// Sonst läuft er nach dem Umkreisen seitlich weiter.
			Raptor.this.setZza(0.0F);
			Raptor.this.setXxa(0.0F);
		}

		@Override
		public void tick() {
			Raptor self = Raptor.this;
			LivingEntity target = self.getTarget();
			if (target == null) return;
			self.getLookControl().setLookAt(target, 40.0F, 30.0F);
			double distance = self.distanceTo(target);
			if (this.pounce > 0) {
				this.pounce(self, target);
				return;
			}
			if (this.rest > 0) {
				// Nach dem Sprung kurz zurückweichen.
				this.rest--;
				if (this.rest % 15 == 0) this.moveAway(self, target);
				self.setAction(IDLE);
				return;
			}
			boolean watched = target instanceof Player player && self.isLookingAtMe(player, 0.35, false, true, self.getEyeY());
			if (watched && distance > 3.0) {
				self.setAction(THREATEN);
				if (--this.hiss <= 0) {
					this.hiss = 60 + self.getRandom().nextInt(60);
					self.playSound(PrehistoricSetup.sound("raptor", "warn"), 1.0F, self.getVoicePitch());
				}
				if (self.getRandom().nextInt(80) == 0) this.side = -this.side;
				self.getNavigation().stop();
				// Auf etwa sieben Blöcken Abstand um den Spieler kreisen.
				self.getMoveControl().strafe(distance > 8.0 ? 0.4F : distance < 6.0 ? -0.5F : 0.0F, 0.45F * this.side);
				self.lookAt(target, 30.0F, 30.0F);
				return;
			}
			if (distance < 4.5 && self.onGround() && self.getSensing().hasLineOfSight(target)) {
				self.getNavigation().stop();
				self.setAction(POUNCE);
				self.playSound(PrehistoricSetup.sound("raptor", "attack"), 1.0F, self.getVoicePitch());
				this.bitten = false;
				this.pounce = 1;
				return;
			}
			self.setAction(SNEAK);
			if (self.tickCount % 5 == 0) self.getNavigation().moveTo(target, distance > 12.0 ? 1.4 : 1.1);
		}

		/** Zehn Ticks ducken und schreien, dann springen. */
		private void pounce(Raptor self, LivingEntity target) {
			this.pounce++;
			ServerLevel level = (ServerLevel) self.level();
			if (this.pounce == 10) {
				Vec3 to = target.position().subtract(self.position()).multiply(1, 0, 1);
				double length = Math.max(to.length(), 0.01);
				self.setDeltaMovement(to.scale(Math.min(0.9, 0.25 + length * 0.16) / length).add(0.0, 0.38, 0.0));
			}
			if (this.pounce > 10 && !this.bitten && self.getBoundingBox().inflate(0.35).intersects(target.getBoundingBox())) {
				this.bitten = true;
				self.doHurtTarget(level, target);
				self.playSound(SoundEvents.FOX_BITE, 1.0F, 0.7F);
			}
			if (this.pounce > 14 && self.onGround() || this.pounce > 40) {
				this.pounce = 0;
				this.rest = 45;
			}
		}

		private void moveAway(Raptor self, LivingEntity target) {
			Vec3 away = self.position().subtract(target.position()).multiply(1, 0, 1).normalize().yRot((self.getRandom().nextFloat() - 0.5F) * Mth.HALF_PI).scale(7).add(self.position());
			self.getNavigation().moveTo(away.x, self.getY(), away.z, 1.4);
		}
	}
}

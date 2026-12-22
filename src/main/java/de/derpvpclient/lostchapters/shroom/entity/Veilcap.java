package de.derpvpclient.lostchapters.shroom.entity;

import de.derpvpclient.lostchapters.shroom.ShroomMobs;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Schleierling: schwebt leise über seine Beute, zieht den Schleier zusammen und lässt dann giftige Sporen herabregnen.
 * Wer unter ihm wegläuft, sobald er sich zusammenzieht, bekommt nichts ab.
 */
public class Veilcap extends ShroomMonster {
	public static final int CLOSING = 1;
	private static final int CLOSE_TICKS = 28;
	private static final double HOVER_HEIGHT = 3.5;

	public Veilcap(EntityType<? extends Veilcap> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl<>(this, 20, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.1)
			.add(Attributes.FLYING_SPEED, 0.1).add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new RainSporesGoal());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected boolean posed(int phase) {
		return phase == CLOSING;
	}

	@Override
	public void travel(Vec3 input) {
		this.travelFlying(input, this.getSpeed());
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {
	}

	@Override
	public boolean onClimbable() {
		return false;
	}

	/** Sporenregen bis zum Boden unter ihm, dort bleibt kurz eine Wolke liegen. */
	private void rain(ServerLevel level) {
		this.playSound(ShroomMobs.VEILCAP_PUFF, 1.0F, 1.0F);
		BlockPos.MutableBlockPos ground = this.blockPosition().mutable();
		for (int i = 0; i < 10 && level.getBlockState(ground.below()).getCollisionShape(level, ground.below()).isEmpty(); i++) ground.move(0, -1, 0);
		double height = this.getY() - ground.getY();
		level.sendParticles(ParticleTypes.FALLING_SPORE_BLOSSOM, this.getX(), ground.getY() + height / 2, this.getZ(), 60, 0.7, height / 4, 0.7, 0.0);
		ShroomMobs.sporeCloud(level, new Vec3(this.getX(), ground.getY(), this.getZ()), this, false);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ShroomMobs.VEILCAP_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ShroomMobs.VEILCAP_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ShroomMobs.VEILCAP_DEATH;
	}

	private class RainSporesGoal extends Goal {
		private int closing;
		private int cooldown;
		private double angle;

		RainSporesGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return Veilcap.this.getTarget() != null;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void stop() {
			this.closing = 0;
			Veilcap.this.setPhase(0);
			Veilcap.this.getNavigation().stop();
		}

		@Override
		public void tick() {
			Veilcap self = Veilcap.this;
			LivingEntity target = self.getTarget();
			if (target == null) return;
			self.getLookControl().setLookAt(target);
			if (this.closing > 0) {
				if (--this.closing == 0) {
					self.rain((ServerLevel) self.level());
					self.setPhase(0);
					this.cooldown = 80;
					this.angle = self.random.nextDouble() * Math.PI * 2;
				}
				return;
			}
			if (this.cooldown > 0) this.cooldown--;
			double dx = target.getX() - self.getX(), dz = target.getZ() - self.getZ();
			if (this.cooldown == 0 && dx * dx + dz * dz < 2.0 && self.getY() > target.getY() + 2.0 && self.hasLineOfSight(target)) {
				this.closing = CLOSE_TICKS;
				self.setPhase(CLOSING);
				self.getNavigation().stop();
				self.playSound(ShroomMobs.VEILCAP_CLOSE, 1.0F, 1.0F);
				return;
			}
			// Nach dem Regen erst ein Stück zur Seite, dann wieder über die Beute.
			double away = this.cooldown > 0 ? 5.0 : 0.0;
			if (self.tickCount % 5 == 0)
				self.getNavigation().moveTo(target.getX() + Math.cos(this.angle) * away, target.getY() + HOVER_HEIGHT, target.getZ() + Math.sin(this.angle) * away, 1.6);
		}
	}
}

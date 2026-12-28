package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.caravan.CaravanAdvancements;
import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.caravan.block.ClayJarBlock;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Krugkriecher: sitzt in einem Tonkrug und sieht aus wie alle anderen. Kommt jemand näher, wackelt der Krug und zwei Augen leuchten.
 * Ein Treffer zerschlägt den Krug, dann rennt er schutzlos zum nächsten.
 */
public class JarCrawler extends Monster {
	private static final EntityDataAccessor<Boolean> HIDING = SynchedEntityData.defineId(JarCrawler.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> NAKED = SynchedEntityData.defineId(JarCrawler.class, EntityDataSerializers.BOOLEAN);
	/** Der Krug wackelt, weil jemand in der Nähe ist. */
	private static final EntityDataAccessor<Boolean> ALERT = SynchedEntityData.defineId(JarCrawler.class, EntityDataSerializers.BOOLEAN);
	private int calm;
	/** Nur Client. */
	public float hide = 1, oHide = 1, eyes, oEyes;

	public JarCrawler(EntityType<? extends JarCrawler> type, Level level) {
		super(type, level);
		this.xpReward = 6;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 14.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new HideGoal());
		this.goalSelector.addGoal(2, new NewJarGoal());
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true) {
			@Override
			public boolean canUse() {
				return !JarCrawler.this.isNaked() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !JarCrawler.this.isNaked() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, level) -> !this.isHiding() || this.distanceToSqr(e) < 2.6 * 2.6));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(HIDING, false).define(NAKED, false).define(ALERT, false);
	}

	public boolean isHiding() {
		return this.entityData.get(HIDING);
	}

	public boolean isNaked() {
		return this.entityData.get(NAKED);
	}

	public boolean isAlert() {
		return this.entityData.get(ALERT);
	}

	public void setHiding(boolean hiding) {
		this.entityData.set(HIDING, hiding);
		if (hiding) {
			// Steht genau wie ein Block, sonst fiele er zwischen den Krügen auf.
			this.snapTo(Math.floor(this.getX()) + 0.5, this.getY(), Math.floor(this.getZ()) + 0.5, Math.round(this.getYRot() / 90) * 90.0F, 0.0F);
			this.yBodyRot = this.yHeadRot = this.getYRot();
			this.setDeltaMovement(Vec3.ZERO);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oHide = this.hide;
			this.oEyes = this.eyes;
			this.hide = Math.clamp(this.hide + (this.isHiding() ? 0.15F : -0.25F), 0.0F, 1.0F);
			this.eyes = Math.clamp(this.eyes + (this.isAlert() || !this.isHiding() ? 0.1F : -0.1F), 0.0F, 1.0F);
			return;
		}
		if (this.isHiding()) {
			Player p = this.level().getNearestPlayer(this, 6);
			boolean alert = p != null && !p.isSpectator() && this.hasLineOfSight(p);
			if (alert != this.isAlert()) this.entityData.set(ALERT, alert);
			if (alert && this.tickCount % 30 == 0) this.playSound(CaravanSounds.JAR_RATTLE, 0.7F, 0.9F + this.random.nextFloat() * 0.2F);
			if (this.getTarget() != null) this.setHiding(false);
			this.calm = 0;
		} else {
			this.calm = this.getTarget() == null ? this.calm + 1 : 0;
			if (this.calm > 160 && !this.isNaked() && this.onGround()) this.setHiding(true);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (!this.isNaked() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !source.is(DamageTypeTags.IS_FALL)) {
			this.shatter(level, source.getEntity());
			// Den ersten Treffer fängt der Krug ab.
			amount = Math.min(amount * 0.2F, 3);
		}
		return super.hurtServer(level, source, amount);
	}

	private void shatter(ServerLevel level, @Nullable Entity by) {
		this.entityData.set(NAKED, true);
		this.entityData.set(HIDING, false);
		this.playSound(CaravanSounds.JAR_BREAK, 1.0F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, CaravanBlocks.CLAY_JAR.defaultBlockState()), this.getX(), this.getY() + 0.6, this.getZ(), 40, 0.35, 0.4, 0.35, 0.08);
		if (by instanceof ServerPlayer p) CaravanAdvancements.award(p, "not_all_jars");
	}

	private @Nullable BlockPos nearestBlock(int range, int high, java.util.function.Predicate<BlockPos> test) {
		BlockPos best = null, at = this.blockPosition();
		for (BlockPos p : BlockPos.betweenClosed(at.offset(-range, -high, -range), at.offset(range, high, range)))
			if ((best == null || p.distSqr(at) < best.distSqr(at)) && test.test(p)) best = p.immutable();
		return best;
	}

	private boolean isFreeJar(BlockPos pos) {
		BlockState s = this.level().getBlockState(pos);
		return s.is(CaravanBlocks.CLAY_JAR) && s.getValue(ClayJarBlock.CONTENT) != ClayJarBlock.Content.CRANK && this.level().getBlockState(pos.above()).isAir();
	}

	@Override
	public boolean isPushable() {
		return !this.isHiding() && super.isPushable();
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return !this.isHiding() && super.removeWhenFarAway(distance);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isHiding() ? null : CaravanSounds.JAR_RATTLE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CaravanSounds.JAR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CaravanSounds.JAR_HURT;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Hiding", this.isHiding());
		output.putBoolean("Naked", this.isNaked());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(HIDING, input.getBooleanOr("Hiding", false));
		this.entityData.set(NAKED, input.getBooleanOr("Naked", false));
	}

	/** Im Krug rührt sich nichts. */
	private class HideGoal extends Goal {
		HideGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return JarCrawler.this.isHiding();
		}

		@Override
		public void start() {
			JarCrawler.this.getNavigation().stop();
		}
	}

	/** Ohne Krug: weg vom Angreifer und zum nächsten freien Krug. */
	private class NewJarGoal extends Goal {
		private @Nullable BlockPos jar;
		private int search;

		NewJarGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return JarCrawler.this.isNaked();
		}

		@Override
		public void start() {
			this.search = 0;
		}

		@Override
		public void tick() {
			JarCrawler c = JarCrawler.this;
			if (this.search-- <= 0) {
				this.search = this.adjustedTickDelay(20);
				this.jar = c.nearestBlock(14, 4, c::isFreeJar);
				if (this.jar != null) c.getNavigation().moveTo(this.jar.getX() + 0.5, this.jar.getY(), this.jar.getZ() + 0.5, 1, 1.5);
				else {
					LivingEntity from = c.getLastHurtByMob() != null ? c.getLastHurtByMob() : c.getTarget();
					Vec3 away = from == null ? null : net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(c, 12, 5, from.position());
					if (away != null) c.getNavigation().moveTo(away.x, away.y, away.z, 1.4);
				}
			}
			if (this.jar == null || !c.isFreeJar(this.jar) || c.distanceToSqr(Vec3.atBottomCenterOf(this.jar)) > 1.7 * 1.7) return;
			c.level().setBlock(this.jar, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			c.entityData.set(NAKED, false);
			c.setTarget(null);
			c.snapTo(this.jar.getX() + 0.5, this.jar.getY(), this.jar.getZ() + 0.5, c.getYRot(), 0);
			c.setHiding(true);
			c.playSound(CaravanSounds.JAR_RATTLE, 1.0F, 0.8F);
			this.jar = null;
		}
	}
}

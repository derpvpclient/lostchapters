package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

/**
 * Laternenmann: Fabelwesen aus Tang und Treibholz, das nachts im Watt umgeht. Von weitem ist nur seine Laterne zu sehen.
 * Er kommt langsam näher, und in seiner Nähe gehen Fackeln aus. Ist er nah genug, erlischt seine Laterne und er greift an.
 * Droppt Tang, manchmal seine Geisterlaterne.
 */
public class LanternMan extends Monster {
	private static final EntityDataAccessor<Boolean> LIT = SynchedEntityData.defineId(LanternMan.class, EntityDataSerializers.BOOLEAN);
	/** So nah muss ein Spieler kommen, bis die Laterne ausgeht und der Angriff beginnt. */
	private static final double STRIKE_DISTANCE = 6.0;

	public LanternMan(EntityType<? extends LanternMan> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.22)
			.add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(LIT, true);
	}

	public boolean isLit() {
		return this.entityData.get(LIT);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		// Mit brennender Laterne schleicht er nur heran; erst wenn sie aus ist, stürmt er los.
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true) {
			@Override
			public boolean canUse() {
				return !LanternMan.this.isLit() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !LanternMan.this.isLit() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.55, true) {
			@Override
			public boolean canUse() {
				return LanternMan.this.isLit() && super.canUse();
			}

			@Override
			protected void checkAndPerformAttack(LivingEntity target) {
			}
		});
		this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) {
			if (this.isLit() && this.random.nextInt(4) == 0) {
				this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getX() + this.getLookAngle().x * 0.6, this.getY() + 1.1, this.getZ() + this.getLookAngle().z * 0.6, 0, 0.01, 0);
			}
			return;
		}
		LivingEntity target = this.getTarget();
		boolean near = target != null && this.distanceToSqr(target) < STRIKE_DISTANCE * STRIKE_DISTANCE;
		if (near && this.isLit()) {
			this.entityData.set(LIT, false);
			this.playSound(SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.5F);
			this.playSound(SoundEvents.WARDEN_ROAR, 0.6F, 1.6F);
		} else if (target == null && !this.isLit() && !this.isNoAi() && this.random.nextInt(200) == 0) {
			this.entityData.set(LIT, true);
		}
		// In seiner Nähe gehen Fackeln aus.
		if (this.tickCount % 40 == 0) {
			BlockPos origin = this.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -2, -4), origin.offset(4, 3, 4))) {
				BlockState state = level.getBlockState(pos);
				if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH) || state.is(BlockTags.CAMPFIRES) && state.getValue(net.minecraft.world.level.block.CampfireBlock.LIT)) {
					if (state.is(BlockTags.CAMPFIRES)) {
						level.setBlock(pos, state.setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false), Block.UPDATE_ALL);
					} else {
						level.destroyBlock(pos, true);
					}
					level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 6, 0.1, 0.1, 0.1, 0.01);
					level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, this.getSoundSource(), 0.5F, 1.2F);
					break;
				}
			}
		}
	}

	@Override
	protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Lit", this.isLit());
	}

	@Override
	protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(LIT, input.getBooleanOr("Lit", true));
	}

	@Override
	public boolean isSensitiveToWater() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	/** Spawnt nur nachts an der Küste, auf freiem Himmel. */
	public static boolean checkLanternManSpawnRules(EntityType<LanternMan> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos,
		RandomSource random) {
		if (EntitySpawnReason.isSpawner(reason)) return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
		return level.getBiome(pos).is(CoastTags.IS_COAST) && level.canSeeSky(pos) && random.nextInt(3) == 0
			&& Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.isLit() ? SoundEvents.SOUL_ESCAPE.value() : SoundEvents.DROWNED_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.DROWNED_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.DROWNED_DEATH;
	}
}

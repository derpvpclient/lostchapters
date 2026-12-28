package de.derpvpclient.lostchapters.roots.entity;

import de.derpvpclient.lostchapters.roots.RootAdvancements;
import de.derpvpclient.lostchapters.roots.RootBlocks;
import de.derpvpclient.lostchapters.roots.RootSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Glutkäfer: schwirrt durch die Höhlen, ruht auf Wurzeln und Moos und glimmt dabei. Mit einer Glasflasche lässt er sich einfangen. */
public class EmberBeetle extends AmbientCreature {
	private static final EntityDataAccessor<Boolean> RESTING = SynchedEntityData.defineId(EmberBeetle.class, EntityDataSerializers.BOOLEAN);
	private @Nullable Vec3 goal;
	private int patience;

	public EmberBeetle(EntityType<? extends EmberBeetle> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 4.0);
	}

	public static boolean checkSpawn(EntityType<EmberBeetle> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getBlockState(pos).isAir() && pos.getY() < level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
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
	public void tick() {
		super.tick();
		if (!this.isResting()) this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.7, 1));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.isResting()) {
			boolean scared = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 2.0, e -> e instanceof Player p && !p.isSpectator() && !p.isDiscrete() && !p.isHolding(Items.GLASS_BOTTLE)) != null;
			if (--this.patience > 0 && !scared && this.onGround()) return;
			this.entityData.set(RESTING, false);
			this.goal = null;
			this.setDeltaMovement(this.getDeltaMovement().add(0, 0.25, 0));
			return;
		}
		if (this.goal == null || --this.patience <= 0 || this.position().distanceToSqr(this.goal) < 0.3) {
			if (this.goal != null && this.onGround()) {
				this.entityData.set(RESTING, true);
				this.patience = 100 + this.random.nextInt(300);
				this.setDeltaMovement(Vec3.ZERO);
				return;
			}
			this.goal = this.pick(level);
			this.patience = 60 + this.random.nextInt(60);
		}
		Vec3 way = this.goal.subtract(this.position()), v = this.getDeltaMovement();
		Vec3 wish = way.normalize().scale(Math.min(0.22, way.length() * 0.3)).add(0, Math.sin(this.tickCount * 0.35 + this.getId()) * 0.07, 0);
		v = v.lerp(wish, 0.15);
		if (this.horizontalCollision) v = v.add(0, 0.08, 0);
		this.setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 0.0005) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90;
			this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 15));
			this.yBodyRot = this.getYRot();
		}
	}

	/** Meist schwebt er irgendwohin, jedes dritte Mal sucht er sich einen Platz zum Landen. */
	private Vec3 pick(ServerLevel level) {
		BlockPos from = this.blockPosition();
		boolean land = this.random.nextInt(3) == 0;
		for (int i = 0; i < 12; i++) {
			BlockPos p = from.offset(this.random.nextInt(13) - 6, this.random.nextInt(9) - 5, this.random.nextInt(13) - 6);
			if (!level.getBlockState(p).isAir()) continue;
			BlockPos below = p.below();
			if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return land ? Vec3.atBottomCenterOf(p) : Vec3.atCenterOf(p.above());
			if (!land) return Vec3.atCenterOf(p);
		}
		return this.position().add(0, 0.5, 0);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.GLASS_BOTTLE) || !this.isAlive()) return super.mobInteract(player, hand);
		this.playSound(RootSounds.BEETLE_CATCH, 1.0F, 1.0F);
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(RootBlocks.BEETLE_JAR)));
		if (player instanceof ServerPlayer p) {
			RootAdvancements.award(p, "beetle_jar");
			this.discard();
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		this.entityData.set(RESTING, false);
		return super.hurtServer(level, source, damage);
	}

	@Override
	public boolean isNoGravity() {
		return !this.isResting() || super.isNoGravity();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {}

	@Override
	protected void pushEntities() {}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}

	@Override
	protected float getSoundVolume() {
		return 0.35F;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isResting() ? null : RootSounds.BEETLE_BUZZ;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return RootSounds.BEETLE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return RootSounds.BEETLE_DEATH;
	}
}

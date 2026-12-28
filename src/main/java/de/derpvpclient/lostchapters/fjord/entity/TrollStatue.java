package de.derpvpclient.lostchapters.fjord.entity;

import de.derpvpclient.lostchapters.fjord.FjordAdvancements;
import de.derpvpclient.lostchapters.fjord.FjordItems;
import de.derpvpclient.lostchapters.fjord.FjordSounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Ein versteinerter Troll. Steht für immer, bis ihn jemand mit der Spitzhacke abbaut und anderswo wieder aufstellt. */
public class TrollStatue extends Entity {
	/** Haltungen: zusammengerollt, Arm schützend vor dem Gesicht, Fäuste erhoben. */
	public static final int CURLED = 0, SHIELDS = 1, STRIKES = 2, POSES = 3;
	private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(TrollStatue.class, EntityDataSerializers.INT);
	private static final int TOUGH = 4;
	private int hits;
	private long lastHit;
	/** Nur Client: wackelt nach einem Schlag. */
	public int shake;

	public TrollStatue(EntityType<? extends TrollStatue> type, Level level) {
		super(type, level);
		this.blocksBuilding = true;
	}

	public static @Nullable TrollStatue place(ServerLevel level, Vec3 at, float yaw, int pose) {
		TrollStatue statue = FjordEntities.TROLL_STATUE.create(level, EntitySpawnReason.TRIGGERED);
		if (statue == null) return null;
		statue.pose(pose);
		statue.snapTo(at.x, at.y, at.z, yaw, 0);
		level.addFreshEntity(statue);
		return statue;
	}

	public static boolean fits(Level level, Vec3 at, int pose) {
		return level.noCollision(size(pose).makeBoundingBox(at).deflate(0.01));
	}

	private static EntityDimensions size(int pose) {
		return pose == CURLED ? Troll.CURLED : FjordEntities.TROLL_STATUE.getDimensions();
	}

	public int pose() {
		return this.entityData.get(POSE);
	}

	public void pose(int pose) {
		this.entityData.set(POSE, Math.clamp(pose, 0, POSES - 1));
		this.refreshDimensions();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(POSE, SHIELDS);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if (POSE.equals(data)) this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return size(this.pose());
	}

	@Override
	public void tick() {
		super.tick();
		if (this.shake > 0) this.shake--;
		if (!this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-6) {
			this.applyGravity();
			this.move(MoverType.SELF, this.getDeltaMovement());
			this.setDeltaMovement(this.getDeltaMovement().multiply(0, 0.98, 0));
		}
	}

	@Override
	protected double getDefaultGravity() {
		return 0.06;
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public PushReaction getPistonPushReaction() {
		return PushReaction.IMMOVEABLE;
	}

	@Override
	public boolean isPickable() {
		return !this.isRemoved();
	}

	@Override
	public ItemStack getPickResult() {
		ItemStack stack = new ItemStack(FjordItems.TROLL_STATUE);
		stack.set(FjordItems.STATUE_POSE, this.pose());
		return stack;
	}

	/** Nur eine Spitzhacke richtet etwas aus, und auch die braucht ein paar Schläge. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (this.isRemoved() || !(source.getEntity() instanceof Player player) || source.getDirectEntity() != player) return false;
		boolean creative = player.hasInfiniteMaterials();
		this.level().broadcastEntityEvent(this, (byte) 32);
		if (!creative && !player.getMainHandItem().is(ItemTags.PICKAXES)) {
			this.playSound(SoundEvents.STONE.hitSound().orElseThrow().value(), 0.8F, 0.8F);
			return false;
		}
		if (level.getGameTime() - this.lastHit > 100) this.hits = 0;
		this.lastHit = level.getGameTime();
		this.playSound(SoundEvents.STONE.breakSound().orElseThrow().value(), 0.8F, 0.7F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), this.getX(), this.getY(0.5), this.getZ(), 14, 0.6, 0.6, 0.6, 0.05);
		if (creative || ++this.hits >= TOUGH) {
			if (!creative && level.getGameRules().get(GameRules.ENTITY_DROPS)) {
				ItemStack stack = this.getPickResult();
				stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
				this.spawnAtLocation(level, stack);
			}
			if (player instanceof ServerPlayer p) FjordAdvancements.award(p, "moved_statue");
			this.playSound(FjordSounds.TROLL_CRUNCH, 1.0F, 0.8F);
			this.discard();
		}
		return true;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 32) this.shake = 6;
		else super.handleEntityEvent(id);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putInt("Statue", this.pose());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.pose(input.getIntOr("Statue", SHIELDS));
	}
}

package de.derpvpclient.lostchapters.roots.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.roots.RootAdvancements;
import de.derpvpclient.lostchapters.roots.RootBlocks;
import de.derpvpclient.lostchapters.roots.RootSounds;
import de.derpvpclient.lostchapters.roots.RootTags;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Maulwurf: gräbt sich für einen Engerling bis zum nächsten Erz vor. Wer ihn einmal gefüttert hat, bekommt ab und zu ein Fundstück. */
public class Mole extends Animal {
	private static final EntityDataAccessor<Byte> MODE = SynchedEntityData.defineId(Mole.class, EntityDataSerializers.BYTE);
	public static final byte CALM = 0, DIGGING = 1, BURIED = 2, POINTING = 3;
	private static final ResourceKey<LootTable> FINDS = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/mole_finds"));
	private static final double PACE = 0.11;
	private @Nullable MolePath path;
	private @Nullable UUID friend;
	/** Pause nach dem Graben und bis zum nächsten Fundstück. */
	private int full, gift, pointing;
	/** Nur Client: 0 = oben, 1 = ganz in der Erde; Schaufeln. */
	public float sunk, oSunk, digs, oDigs;

	public Mole(EntityType<? extends Mole> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.STEP_HEIGHT, 1.0);
	}

	/** Auch im Dunkeln, aber nur auf Erde, Moos und Humus. */
	public static boolean checkSpawn(EntityType<Mole> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getBlockState(pos.below()).is(RootTags.MOLE_EARTH);
	}

	/** Höhlen sind dunkel, das stört ihn nicht. */
	@Override
	public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader level) {
		return level.getBlockState(pos.below()).is(RootTags.MOLE_EARTH) ? 10.0F : 0.0F;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.15, s -> s.is(RootTags.MOLE_TREATS) || s.is(RootTags.MOLE_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new BuryGoal());
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MODE, CALM);
	}

	public byte mode() {
		return this.entityData.get(MODE);
	}

	private void mode(byte mode) {
		this.entityData.set(MODE, mode);
	}

	public boolean isDigging() {
		return this.path != null;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.storeNullable("friend", UUIDUtil.CODEC, this.friend);
		output.putInt("gift", this.gift);
		output.putInt("full", this.full);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.friend = input.read("friend", UUIDUtil.CODEC).orElse(null);
		this.gift = input.getIntOr("gift", 0);
		this.full = input.getIntOr("full", 0);
	}

	// ---------- Füttern ----------

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(RootTags.MOLE_FOOD);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(RootTags.MOLE_TREATS)) return super.mobInteract(player, hand);
		if (this.isBaby() || this.mode() != CALM) return InteractionResult.PASS;
		if (!(this.level() instanceof ServerLevel level)) return InteractionResult.CONSUME;
		// Satt oder kein Erz in der Nähe: er schüttelt sich nur, der Engerling bleibt in der Hand.
		MolePath way = this.full > 0 ? null : MolePath.find(level, this.blockPosition());
		if (way == null) {
			this.playSound(RootSounds.MOLE_SNIFF, 0.8F, this.getVoicePitch());
			level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.7, this.getZ(), 5, 0.2, 0.1, 0.2, 0.01);
			return InteractionResult.CONSUME;
		}
		this.usePlayerItem(player, hand, stack);
		this.playSound(RootSounds.MOLE_EAT, 1.0F, this.getVoicePitch());
		level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.7, this.getZ(), 4, 0.3, 0.2, 0.3, 0);
		this.setPersistenceRequired();
		if (this.friend == null) this.gift = 2400 + this.random.nextInt(2400);
		this.friend = player.getUUID();
		if (player instanceof ServerPlayer p) RootAdvancements.award(p, "feed_mole");
		if (level.getGameRules().get(GameRules.MOB_GRIEFING)) this.dig(way);
		else this.point(level, way);
		return InteractionResult.SUCCESS_SERVER;
	}

	/** Darf er nichts abbauen, zeigt er den Weg nur an. */
	private void point(ServerLevel level, MolePath way) {
		for (BlockPos p : way.steps()) level.sendParticles(ParticleTypes.WAX_ON, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0);
		this.face(Vec3.atCenterOf(way.ore()));
		this.found(level);
	}

	// ---------- Graben ----------

	private void dig(MolePath way) {
		this.path = way;
		this.getNavigation().stop();
		this.mode(DIGGING);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	private void stopDigging() {
		this.path = null;
		this.noPhysics = false;
		this.setNoGravity(false);
		if (this.mode() == DIGGING) this.mode(CALM);
	}

	private void found(ServerLevel level) {
		this.full = 600;
		this.pointing = 60;
		this.mode(POINTING);
		this.playSound(RootSounds.MOLE_FIND, 1.4F, this.getVoicePitch());
		if (this.friend != null && level.getPlayerByUUID(this.friend) instanceof ServerPlayer p && p.distanceToSqr(this) < 48 * 48) RootAdvancements.award(p, "mole_ore");
	}

	private void face(Vec3 at) {
		float yaw = (float) (Mth.atan2(at.z - this.getZ(), at.x - this.getX()) * Mth.RAD_TO_DEG) - 90;
		this.setYRot(yaw);
		this.yBodyRot = this.yHeadRot = yaw;
	}

	@Override
	public void tick() {
		this.noPhysics = this.path != null;
		super.tick();
		if (this.level().isClientSide()) {
			this.oSunk = this.sunk;
			this.sunk = Math.clamp(this.sunk + (this.mode() == BURIED ? 0.05F : -0.08F), 0.0F, 1.0F);
			this.oDigs = this.digs;
			boolean busy = this.mode() == DIGGING || this.mode() == BURIED && this.sunk < 1 || this.mode() != BURIED && this.sunk > 0;
			this.digs = Math.clamp(this.digs + (busy ? 0.2F : -0.2F), 0.0F, 1.0F);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.full > 0) this.full--;
		if (this.gift > 0) this.gift--;
		if (this.path != null) this.burrow(level, this.path);
		else if (this.mode() == POINTING && --this.pointing <= 0) this.mode(CALM);
	}

	private void burrow(ServerLevel level, MolePath way) {
		this.setDeltaMovement(Vec3.ZERO);
		this.resetFallDistance();
		BlockPos next = way.steps().peek();
		if (next == null) {
			this.stopDigging();
			// Hat jemand das Erz unterwegs abgebaut, gibt es nichts zu melden.
			if (!level.getBlockState(way.ore()).is(RootTags.MOLE_ORES)) return;
			this.face(Vec3.atCenterOf(way.ore()));
			this.found(level);
			return;
		}
		Vec3 to = Vec3.atBottomCenterOf(next), move = to.subtract(this.position());
		if (!level.getBlockState(next).getCollisionShape(level, next).isEmpty() && !this.breakThrough(level, next)) {
			this.stopDigging();
			return;
		}
		if (move.length() <= PACE) {
			this.setPos(to);
			way.steps().poll();
			return;
		}
		if (move.horizontalDistanceSqr() > 0.01) this.face(to);
		Vec3 step = move.normalize().scale(PACE);
		this.setPos(this.position().add(step));
	}

	/** Räumt einen Block weg. Hat sich seit der Suche etwas geändert, hört er lieber auf. */
	private boolean breakThrough(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!state.is(RootTags.MOLE_DIGGABLE)) return false;
		for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (!level.getFluidState(pos.relative(d)).isEmpty()) return false;
		level.levelEvent(2001, pos, Block.getId(state));
		level.removeBlock(pos, false);
		level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(this, state));
		this.playSound(RootSounds.MOLE_DIG, 0.8F, this.getVoicePitch());
		return true;
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.path != null || this.mode() == POINTING;
	}

	@Override
	public boolean isPushable() {
		return this.path == null && this.mode() != BURIED && super.isPushable();
	}

	@Override
	public boolean isInWall() {
		return this.path == null && super.isInWall();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (this.path != null && source.is(DamageTypes.IN_WALL)) return false;
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt && this.path != null) this.stopDigging();
		return hurt;
	}

	/** Taucht in weiche Erde ein und kommt wieder heraus, manchmal mit einem Fundstück für seinen Freund. */
	private class BuryGoal extends Goal {
		private int ticks;

		BuryGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		private @Nullable ServerPlayer near() {
			return Mole.this.friend != null && Mole.this.level().getPlayerByUUID(Mole.this.friend) instanceof ServerPlayer p && p.distanceToSqr(Mole.this) < 10 * 10 && !p.isSpectator() ? p : null;
		}

		@Override
		public boolean canUse() {
			if (Mole.this.isBaby() || Mole.this.mode() != CALM || !Mole.this.onGround() || !Mole.this.getBlockStateOn().is(RootTags.MOLE_EARTH)) return false;
			boolean brings = Mole.this.gift == 0 && this.near() != null;
			return Mole.this.random.nextInt(reducedTickDelay(brings ? 40 : 900)) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks < 90 && Mole.this.mode() == BURIED && Mole.this.getBlockStateOn().is(RootTags.MOLE_EARTH);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 0;
			Mole.this.getNavigation().stop();
			Mole.this.mode(BURIED);
		}

		@Override
		public void tick() {
			this.ticks++;
			if (this.ticks % 5 != 0 || this.ticks > 25 && this.ticks < 75 || !(Mole.this.level() instanceof ServerLevel level)) return;
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Mole.this.getBlockStateOn()), Mole.this.getX(), Mole.this.getY() + 0.05, Mole.this.getZ(), 8, 0.25, 0.05, 0.25, 0.1);
			Mole.this.playSound(RootSounds.MOLE_DIG, 0.5F, Mole.this.getVoicePitch());
		}

		@Override
		public void stop() {
			if (Mole.this.mode() == BURIED) Mole.this.mode(CALM);
			if (this.ticks < 90 || !(Mole.this.level() instanceof ServerLevel level)) return;
			ServerPlayer p = this.near();
			if (p != null && Mole.this.gift == 0) {
				LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Mole.this.position()).withParameter(LootContextParams.THIS_ENTITY, Mole.this).create(LootContextParamSets.GIFT);
				for (ItemStack found : level.getServer().reloadableRegistries().getLootTable(FINDS).getRandomItems(params)) BehaviorUtils.throwItem(Mole.this, found, p.position().add(0, 1, 0));
				Mole.this.gift = 7200 + Mole.this.random.nextInt(7200);
				Mole.this.playSound(RootSounds.MOLE_FIND, 1.0F, Mole.this.getVoicePitch());
				RootAdvancements.award(p, "mole_gift");
			}
			this.leaveHill(level);
		}

		/** Unter freiem Himmel bleibt manchmal ein Hügel zurück, aber nie viele auf einem Fleck. */
		private void leaveHill(ServerLevel level) {
			BlockPos at = Mole.this.blockPosition();
			if (!level.getGameRules().get(GameRules.MOB_GRIEFING) || Mole.this.random.nextInt(3) != 0 || !level.canSeeSky(at) || !level.getBlockState(at).isAir()) return;
			BlockState hill = RootBlocks.MOLEHILL.defaultBlockState();
			for (BlockPos p : BlockPos.betweenClosed(at.offset(-8, -3, -8), at.offset(8, 3, 8))) if (level.getBlockState(p).is(hill.getBlock())) return;
			if (hill.canSurvive(level, at)) level.setBlockAndUpdate(at, hill);
		}
	}

	// ---------- Übriges ----------

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return RootEntities.MOLE.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.mode() == BURIED ? null : RootSounds.MOLE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return RootSounds.MOLE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return RootSounds.MOLE_DEATH;
	}
}

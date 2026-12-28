package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.ModTags;
import de.derpvpclient.lostchapters.beaver.BeaverAdvancements;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.beaver.BeaverSounds;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import de.derpvpclient.lostchapters.beaver.world.DamPlan;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Biber: baut Dämme und Burgen. Wer ihm am Wasser Stämme gibt, bekommt genau dort einen Damm, und dahinter staut sich das Wasser.
 * Holz holt er sich auch selbst, indem er Bäume annagt. Mit Erlenrinde zähmbar, dann folgt er dir und bringt ab und zu einen Stock vorbei.
 */
public class Beaver extends TamableAnimal {
	private static final EntityDataAccessor<Boolean> GNAWING = SynchedEntityData.defineId(Beaver.class, EntityDataSerializers.BOOLEAN);
	/** So viele Abschnitte reicht das Holz von einem angenagten Baum. */
	private static final int LOGS_PER_TREE = 6;
	private int gift = 2400;
	private @Nullable DamPlan plan;
	/** Zum Damm gehört die Burg und umgekehrt: das zweite Bauwerk, um das er sich gerade nicht kümmert. */
	private @Nullable DamPlan other;
	/** Nur Client: weicher Übergang fürs Aufrichten beim Nagen. */
	public float gnaw, oGnaw;

	public Beaver(EntityType<? extends Beaver> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
		this.setCanPickUpLoot(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return TamableAnimal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(3, new BuildGoal());
		this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(5, new TemptGoal(this, 1.0, s -> s.is(ModTags.BEAVER_FOOD) || s.is(ItemTags.LOGS), false));
		this.goalSelector.addGoal(6, new FetchGoal());
		this.goalSelector.addGoal(6, new GnawGoal());
		this.goalSelector.addGoal(7, new FollowOwnerGoal(this, 1.1, 8.0F, 2.0F));
		this.goalSelector.addGoal(8, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(9, new RandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(GNAWING, false);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		// Im Wasser ist er schnell.
		if (this.isInWater() && this.getNavigation().isInProgress()) {
			this.setDeltaMovement(this.getDeltaMovement().multiply(1.12, 1.0, 1.12));
		}
		if (!(this.level() instanceof ServerLevel level)) {
			this.oGnaw = this.gnaw;
			this.gnaw = Math.clamp(this.gnaw + (this.entityData.get(GNAWING) ? 0.15F : -0.15F), 0.0F, 1.0F);
			return;
		}
		if (this.isBaby()) return;
		if (this.isTame() && --this.gift <= 0) {
			this.spawnAtLocation(level, new ItemStack(Items.STICK, 1 + this.random.nextInt(3)));
			this.playSound(SoundEvents.ITEM_PICKUP, 0.6F, 0.8F);
			this.gift = 2400 + this.random.nextInt(2400);
		}
		if ((this.tickCount + this.getId()) % 200 == 0) this.inspect(level);
	}

	// ---------- Damm und Burg ----------

	public @Nullable DamPlan getPlan() {
		return this.plan;
	}

	/** Gibt dem Biber Arbeit und das erste Holz, zum Beispiel an einem halb fertigen Damm. */
	public void setWork(DamPlan plan, ItemStack wood) {
		this.plan = plan;
		this.hold(wood);
	}

	private void hold(ItemStack wood) {
		this.setItemSlot(EquipmentSlot.MAINHAND, wood);
		this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
	}

	/** Sieht ab und zu nach dem Damm. Wer mehr als die Hälfte wegnimmt, will ihn nicht haben, dann lässt er ihn. */
	private void inspect(ServerLevel level) {
		this.leaveLodge(level, this.plan);
		this.leaveLodge(level, this.other);
		if (this.plan == null) {
			this.plan = DamPlan.adopt(level, this.blockPosition());
			return;
		}
		if (!this.plan.middle().closerThan(this.blockPosition(), 64)) {
			this.plan = this.other = null;
			return;
		}
		int missing = this.plan.missing(level).size();
		if (this.plan.finished && missing * 2 > (this.plan.lodge ? 20 : this.plan.size())) {
			this.plan = this.other;
			this.other = null;
		} else if (missing == 0 && this.other != null && !this.other.missing(level).isEmpty()) {
			DamPlan broken = this.other;
			this.other = this.plan;
			this.plan = broken;
		}
	}

	/** Beim Bauen mauert er sich in der Kammer ein. Hinaus geht es nur durch den Tunnel unter Wasser, und den findet die Wegsuche nicht: also taucht er draußen auf. */
	private void leaveLodge(ServerLevel level, @Nullable DamPlan lodge) {
		if (lodge == null || !lodge.lodge || this.isPassenger() || !this.getMainHandItem().isEmpty() && !lodge.missing(level).isEmpty()) return;
		BlockPos centre = lodge.middle(), at = this.blockPosition();
		if (Math.abs(at.getX() - centre.getX()) > 1 || Math.abs(at.getZ() - centre.getZ()) > 1 || at.getY() < centre.getY() - 2 || at.getY() > centre.getY() + 2) return;
		BlockPos out = DamPlan.find(centre.above(), 9, 1, p -> p.distSqr(centre) > 20 && level.getFluidState(p).is(FluidTags.WATER) && level.getBlockState(p.above()).isAir());
		if (out == null) return;
		this.getNavigation().stop();
		this.teleportTo(out.getX() + 0.5, out.getY() + 0.2, out.getZ() + 0.5);
		level.sendParticles(ParticleTypes.SPLASH, this.getX(), out.getY() + 1, this.getZ(), 12, 0.3, 0.1, 0.3, 0.1);
	}

	private boolean griefing() {
		return this.level() instanceof ServerLevel level && level.getGameRules().get(GameRules.MOB_GRIEFING);
	}

	/** Stämme vom Spieler: er nimmt nur so viele, wie er braucht. */
	private InteractionResult order(ServerLevel level, Player player, ItemStack logs) {
		ItemStack held = this.getMainHandItem();
		boolean busy = this.plan != null && !this.plan.finished && this.plan.middle().closerThan(this.blockPosition(), 40);
		DamPlan next = busy ? this.plan : null;
		if (next == null && this.plan != null && this.other == null && !this.plan.lodge && this.plan.middle().closerThan(player.blockPosition(), 20) && this.plan.missing(level).isEmpty()) next = this.plan.lodge(level);
		if (next == null) {
			BlockPos water = DamPlan.water(level, player.blockPosition(), 8);
			if (water != null) next = DamPlan.across(level, water);
			if (next != null && next.missing(level).isEmpty()) next = null;
		}
		if (next == null || !this.griefing()) {
			player.sendOverlayMessage(Component.translatable("entity.lostchapters.beaver.no_place"));
			level.broadcastEntityEvent(this, (byte) 6);
			return InteractionResult.SUCCESS;
		}
		int missing = next.missing(level).size(), take = Math.min(logs.getCount(), missing - held.getCount());
		if (!held.isEmpty() && !ItemStack.isSameItem(held, logs)) {
			this.spawnAtLocation(level, held.copy());
			held = ItemStack.EMPTY;
			take = Math.min(logs.getCount(), missing);
		}
		next.ordered = true;
		if (next != this.plan) this.other = next.lodge ? this.plan : null;
		this.plan = next;
		if (take > 0) {
			this.hold(logs.copyWithCount(take + held.getCount()));
			logs.consume(take, player);
			this.playSound(BeaverSounds.BEAVER_AMBIENT, 1.0F, 1.1F);
		}
		int left = missing - this.getMainHandItem().getCount();
		String what = next.lodge ? "lodge" : "dam";
		player.sendOverlayMessage(left > 0 ? Component.translatable("entity.lostchapters.beaver." + what + "_more", left) : Component.translatable("entity.lostchapters.beaver." + what));
		return InteractionResult.SUCCESS;
	}

	private void finish(ServerLevel level) {
		DamPlan done = this.plan;
		if (done == null) return;
		boolean first = !done.finished;
		done.complete(level);
		this.leaveLodge(level, done);
		level.broadcastEntityEvent(this, (byte) 7);
		this.playSound(BeaverSounds.TAIL_SLAP, 1.0F, 1.0F);
		if (first && done.ordered) for (ServerPlayer p : level.getPlayers(p -> p.distanceToSqr(this) < 32 * 32)) BeaverAdvancements.award(p, done.lodge ? "own_home" : "master_builder");
	}

	// ---------- Umgang ----------

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(ItemTags.LOGS) && !this.isBaby()) return this.level() instanceof ServerLevel level ? this.order(level, player, stack) : InteractionResult.SUCCESS;
		if (!this.isTame() && stack.is(ModItems.ALDER_BARK)) {
			stack.consume(1, player);
			if (this.level() instanceof ServerLevel) {
				if (this.random.nextInt(3) == 0) {
					this.tame(player);
					this.navigation.stop();
					this.setOrderedToSit(true);
					this.level().broadcastEntityEvent(this, (byte) 7);
				} else {
					this.level().broadcastEntityEvent(this, (byte) 6);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isTame() && this.isOwnedBy(player) && !this.isFood(stack) && stack.isEmpty()) {
			this.setOrderedToSit(!this.isOrderedToSit());
			this.navigation.stop();
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	/** Liegengebliebene Stämme nimmt er nur, wenn er gerade baut. */
	@Override
	public boolean wantsToPickUp(ServerLevel level, ItemStack stack) {
		return stack.is(ItemTags.LOGS) && !this.isBaby() && this.getMainHandItem().isEmpty() && this.plan != null && !this.plan.missing(level).isEmpty();
	}

	@Override
	protected void pickUpItem(ServerLevel level, ItemEntity entity) {
		if (!this.wantsToPickUp(level, entity.getItem())) return;
		this.onItemPickup(entity);
		this.take(entity, entity.getItem().getCount());
		this.hold(entity.getItem().copy());
		entity.discard();
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.BEAVER_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Beaver baby = ModEntities.BEAVER.create(level, EntitySpawnReason.BREEDING);
		if (baby != null && this.isTame()) {
			baby.setOwnerReference(this.getOwnerReference());
			baby.setTame(true, true);
		}
		return baby;
	}

	/** Schlägt mit der Kelle aufs Wasser: das warnt die anderen. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt && this.isInWater() && this.isAlive()) {
			this.playSound(BeaverSounds.TAIL_SLAP, 1.4F, 1.0F);
			level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.5, this.getZ(), 30, 0.4, 0.1, 0.4, 0.2);
			for (Beaver other : level.getEntitiesOfClass(Beaver.class, this.getBoundingBox().inflate(16))) if (other != this) other.setLastHurtByMob(this.getLastHurtByMob());
		}
		return hurt;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return BeaverSounds.BEAVER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return BeaverSounds.BEAVER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return BeaverSounds.BEAVER_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (this.plan != null) output.putIntArray("Plan", this.plan.save());
		if (this.other != null) output.putIntArray("OtherPlan", this.other.save());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.plan = input.getIntArray("Plan").map(DamPlan::load).orElse(null);
		this.other = input.getIntArray("OtherPlan").map(DamPlan::load).orElse(null);
		this.setCanPickUpLoot(true);
	}

	// ---------- Verhalten ----------

	/** Schwimmt zur nächsten Lücke und legt dort einen Stamm nach dem anderen ab. */
	private class BuildGoal extends Goal {
		private List<List<BlockPos>> open = List.of();
		private @Nullable List<BlockPos> part;
		private int ticks, placed;

		BuildGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		private boolean ready() {
			return Beaver.this.plan != null && !Beaver.this.isBaby() && !Beaver.this.getMainHandItem().isEmpty() && Beaver.this.griefing();
		}

		private boolean next() {
			if (!(Beaver.this.level() instanceof ServerLevel level) || !this.ready()) return false;
			this.open = Beaver.this.plan.missing(level);
			this.part = DamPlan.nearest(this.open, Beaver.this.blockPosition(), Beaver.this.plan.lodge);
			this.ticks = this.placed = 0;
			return this.part != null;
		}

		@Override
		public boolean canUse() {
			return Beaver.this.random.nextInt(this.adjustedTickDelay(10)) == 0 && Beaver.this.plan != null && Beaver.this.plan.middle().closerThan(Beaver.this.blockPosition(), 48) && this.next();
		}

		@Override
		public boolean canContinueToUse() {
			return this.part != null && this.ready();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			if (this.part == null || !(Beaver.this.level() instanceof ServerLevel level)) return;
			BlockPos top = this.part.getLast();
			this.ticks++;
			Beaver.this.getLookControl().setLookAt(top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5);
			double dx = top.getX() + 0.5 - Beaver.this.getX(), dz = top.getZ() + 0.5 - Beaver.this.getZ(), far = Math.sqrt(dx * dx + dz * dz);
			if (this.placed == 0 && far > 2.6 && !(this.ticks > 160 && far < 8)) {
				if (this.ticks % 10 == 1) Beaver.this.getNavigation().moveTo(top.getX() + 0.5, top.getY(), top.getZ() + 0.5, 1, 1.15);
				if (this.ticks > 400) this.part = null;
				return;
			}
			Beaver.this.getNavigation().stop();
			if (this.ticks % 5 != 0) return;
			this.place(level);
		}

		private void place(ServerLevel level) {
			BlockPos p = this.part.get(this.placed);
			RandomSource random = Beaver.this.random;
			BlockState dam = ModBlocks.BEAVER_DAM.defaultBlockState().setValue(RotatedPillarBlock.AXIS, random.nextInt(4) == 0 ? net.minecraft.core.Direction.Axis.Y : random.nextBoolean() ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z);
			if (level.getBlockState(p).getFluidState().isEmpty() && !level.getBlockState(p).isAir()) level.destroyBlock(p, true, Beaver.this);
			level.setBlock(p, dam, Block.UPDATE_ALL);
			for (var e : level.getEntities(Beaver.this, new net.minecraft.world.phys.AABB(p))) e.teleportTo(e.getX(), p.getY() + 1.0, e.getZ());
			if (Beaver.this.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(p))) Beaver.this.setPos(Beaver.this.getX(), p.getY() + 1.0, Beaver.this.getZ());
			level.playSound(null, p, BeaverSounds.BEAVER_BUILD, Beaver.this.getSoundSource(), 0.8F, 0.85F + random.nextFloat() * 0.3F);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dam), p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.05);
			level.gameEvent(GameEvent.BLOCK_PLACE, p, GameEvent.Context.of(Beaver.this, dam));
			if (++this.placed < this.part.size()) return;
			Beaver.this.getMainHandItem().shrink(1);
			if (Beaver.this.plan.missing(level).isEmpty()) {
				Beaver.this.finish(level);
				this.part = null;
			} else if (!this.next()) this.part = null;
		}
	}

	/** Holt Stämme, die in der Nähe liegen. */
	private class FetchGoal extends Goal {
		private @Nullable ItemEntity target;

		FetchGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (Beaver.this.plan == null || !Beaver.this.getMainHandItem().isEmpty() || !(Beaver.this.level() instanceof ServerLevel level)) return false;
			if (Beaver.this.random.nextInt(this.adjustedTickDelay(20)) != 0) return false;
			this.target = level.getEntitiesOfClass(ItemEntity.class, Beaver.this.getBoundingBox().inflate(10, 5, 10), e -> !e.hasPickUpDelay() && Beaver.this.wantsToPickUp(level, e.getItem())).stream().findFirst().orElse(null);
			return this.target != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.target != null && this.target.isAlive() && Beaver.this.getMainHandItem().isEmpty() && !Beaver.this.getNavigation().isDone();
		}

		@Override
		public void start() {
			Beaver.this.getNavigation().moveTo(this.target, 1.2);
		}
	}

	/** Nagt am Fuß eines gewachsenen Baums. Der Baum bleibt stehen, der Stamm sieht danach aus wie eine Sanduhr. */
	private class GnawGoal extends Goal {
		private @Nullable BlockPos tree;
		private int ticks, wait;

		GnawGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (Beaver.this.isBaby() || !Beaver.this.getMainHandItem().isEmpty() || !Beaver.this.griefing() || !(Beaver.this.level() instanceof ServerLevel level)) return false;
			if (this.wait > 0) {
				this.wait--;
				return false;
			}
			// Ohne Baustelle nagt er nur zu Hause am Biberfluss und nur selten.
			boolean work = Beaver.this.plan != null && !Beaver.this.plan.missing(level).isEmpty();
			if (Beaver.this.random.nextInt(this.adjustedTickDelay(work ? 40 : 1600)) != 0 || !work && !level.getBiome(Beaver.this.blockPosition()).is(BeaverTags.BEAVER_RIVER)) return false;
			this.tree = DamPlan.find(Beaver.this.blockPosition(), 14, 5, p -> trunk(level, p));
			if (this.tree == null) this.wait = 60;
			return this.tree != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.tree != null && this.ticks < 500 && Beaver.this.getMainHandItem().isEmpty() && Beaver.this.level() instanceof ServerLevel level && trunk(level, this.tree);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 0;
		}

		@Override
		public void tick() {
			if (this.tree == null || !(Beaver.this.level() instanceof ServerLevel level)) return;
			this.ticks++;
			Beaver.this.getLookControl().setLookAt(this.tree.getX() + 0.5, this.tree.getY() + 0.5, this.tree.getZ() + 0.5);
			boolean near = Beaver.this.distanceToSqr(this.tree.getX() + 0.5, this.tree.getY(), this.tree.getZ() + 0.5) < 2.6;
			Beaver.this.entityData.set(GNAWING, near);
			if (!near) {
				if (this.ticks % 20 == 1) Beaver.this.getNavigation().moveTo(this.tree.getX() + 0.5, this.tree.getY(), this.tree.getZ() + 0.5, 1, 1.0);
				if (this.ticks > 380) this.stopFor(200);
				return;
			}
			if (this.ticks < 400) this.ticks = 400;
			Beaver.this.getNavigation().stop();
			BlockState log = level.getBlockState(this.tree);
			if (this.ticks % 8 == 0) {
				Beaver.this.playSound(BeaverSounds.BEAVER_GNAW, 0.7F, 0.9F + Beaver.this.random.nextFloat() * 0.2F);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, log), (this.tree.getX() + 0.5 + Beaver.this.getX()) / 2, this.tree.getY() + 0.5, (this.tree.getZ() + 0.5 + Beaver.this.getZ()) / 2, 5, 0.1, 0.15, 0.1, 0.05);
			}
			if (this.ticks < 490) return;
			level.setBlock(this.tree, BeaverBlocks.GNAWING.get(log.getBlock()).defaultBlockState(), Block.UPDATE_ALL);
			Beaver.this.hold(new ItemStack(log.getBlock(), Beaver.this.plan != null ? LOGS_PER_TREE : 1));
			this.tree = null;
		}

		private void stopFor(int ticks) {
			this.tree = null;
			this.wait = ticks;
		}

		@Override
		public void stop() {
			this.tree = null;
			Beaver.this.entityData.set(GNAWING, false);
		}

		/** Unterster Stammblock eines gewachsenen Baums: Erde darunter, Stamm darüber und echtes Laub in der Krone. */
		private static boolean trunk(ServerLevel level, BlockPos p) {
			BlockState s = level.getBlockState(p);
			if (!BeaverBlocks.GNAWING.containsKey(s.getBlock()) || !level.getBlockState(p.below()).is(BlockTags.SUBSTRATE_OVERWORLD) || !level.getBlockState(p.above()).is(s.getBlock())) return false;
			for (int y = 2; y < 9; y++) for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
				BlockState leaf = level.getBlockState(p.offset(d.getStepX(), y, d.getStepZ()));
				if (leaf.getBlock() instanceof LeavesBlock && !leaf.getValue(LeavesBlock.PERSISTENT)) return true;
			}
			return false;
		}
	}
}

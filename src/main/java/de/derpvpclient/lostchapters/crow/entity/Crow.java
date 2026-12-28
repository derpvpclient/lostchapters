package de.derpvpclient.lostchapters.crow.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beaver.world.DamPlan;
import de.derpvpclient.lostchapters.crow.CrowAdvancements;
import de.derpvpclient.lostchapters.crow.CrowBlocks;
import de.derpvpclient.lostchapters.crow.CrowItems;
import de.derpvpclient.lostchapters.crow.CrowSounds;
import de.derpvpclient.lostchapters.crow.CrowTags;
import de.derpvpclient.lostchapters.crow.block.CrowNestBlockEntity;
import java.util.EnumSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Krähe: pickt die Saat vom Feld, stiehlt Glitzerndes und versteckt es im Nest. Mit Körnern wird sie zahm und bringt Fundstücke.
 * Auf echten Vogelscheuchen ohne Kleider sitzt sie gern, vor einem wachen Strohmann warnt sie.
 */
public class Crow extends TamableAnimal {
	private static final EntityDataAccessor<Boolean> PECKING = SynchedEntityData.defineId(Crow.class, EntityDataSerializers.BOOLEAN);
	/** Wer sie auf dem Hut trägt (Kennung), 0 für niemanden. Spieler kann man nicht reiten, darum setzt sie sich selbst jeden Tick dorthin. */
	private static final EntityDataAccessor<Integer> HAT = SynchedEntityData.defineId(Crow.class, EntityDataSerializers.INT);
	private static final ResourceKey<LootTable> FINDS = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/crow_finds"));
	public float flap, oFlap, flapSpeed, oFlapSpeed;
	private float flapping = 1.0F, nextFlap = 1.0F;
	/** Nur Client: weicher Übergang fürs Picken. */
	public float peck, oPeck;
	private @Nullable Vec3 danger;
	private int fleeing, alarm, hunger = 200, gift = 2400, carrying;
	/** Hat der Träger seit dem Aufsitzen schon einmal nicht geschlichen? Erst danach heißt Schleichen: absteigen. */
	private boolean settled;

	public Crow(EntityType<? extends Crow> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl<>(this, 10, false);
		this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
		this.setPathfindingMalus(PathType.FIRE, -1.0F);
		this.setPathfindingMalus(PathType.WATER, -1.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return TamableAnimal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.5);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new FleeGoal());
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, s -> s.is(CrowTags.CROW_FOOD) || this.isTame() && s.is(CrowTags.CROW_TREATS), false));
		this.goalSelector.addGoal(5, new SearchGoal());
		this.goalSelector.addGoal(6, new StashGoal());
		this.goalSelector.addGoal(6, new StealGoal());
		this.goalSelector.addGoal(7, new FollowOwnerGoal(this, 1.1, 8.0F, 2.0F));
		this.goalSelector.addGoal(8, new PeckGoal());
		this.goalSelector.addGoal(9, new PerchGoal());
		this.goalSelector.addGoal(10, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(11, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		this.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(PECKING, false);
		data.define(HAT, 0);
	}

	private boolean griefing() {
		return this.level() instanceof ServerLevel level && level.getGameRules().get(GameRules.MOB_GRIEFING);
	}

	// ---------- Jeder Tick ----------

	@Override
	public void tick() {
		super.tick();
		Player wearer = this.getWearer();
		if (wearer != null) this.sitOn(wearer);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		boolean flying = this.isFlyingNow();
		this.flapSpeed = Math.clamp(this.flapSpeed + (flying ? 1.2F : -0.3F), 0.0F, 1.0F);
		if (flying && this.flapping < 1.0F) this.flapping = 1.0F;
		this.flapping *= 0.9F;
		Vec3 motion = this.getDeltaMovement();
		if (flying && motion.y < 0.0) this.setDeltaMovement(motion.multiply(1.0, 0.6, 1.0));
		this.flap += this.flapping * 1.3F;
		if (this.level() instanceof ServerLevel level) this.live(level);
		else {
			this.oPeck = this.peck;
			this.peck = Math.clamp(this.peck + (this.entityData.get(PECKING) ? 0.25F : -0.25F), 0.0F, 1.0F);
		}
	}

	/** Flügel ausbreiten? */
	public boolean isFlyingNow() {
		return !this.onGround() && !this.isPassenger() && !this.isOnHat() && !this.isInSittingPose();
	}

	private void live(ServerLevel level) {
		if (this.fleeing > 0) this.fleeing--;
		if (this.alarm > 0) this.alarm--;
		if (this.hunger > 0) this.hunger--;
		if (this.gift > 0) this.gift--;
		this.carrying = this.getMainHandItem().isEmpty() ? 0 : this.carrying + 1;
		// Ohne Nest verliert sie irgendwann die Lust an der Beute.
		if (!this.isTame() && this.carrying > 3600) this.letGo(level);
		if (this.isPassenger() && this.getNavigation().isInProgress()) this.stopRiding();
		if ((this.tickCount + this.getId()) % 10 != 0) return;
		for (Strawman strawman : level.getEntitiesOfClass(Strawman.class, this.getBoundingBox().inflate(16), Strawman::sneaks)) {
			this.getLookControl().setLookAt(strawman);
			if (this.alarm == 0) {
				this.alarm = 100;
				this.playSound(CrowSounds.CROW_ALARM, 1.4F, this.getVoicePitch());
			}
			if (!this.isTame()) this.startle(strawman.position());
			return;
		}
		if (this.isTame() || this.fleeing > 0) return;
		Player player = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 6, e -> e instanceof Player p && this.shy(p));
		if (player != null) this.startle(player.position());
		else if (this.tickCount % 40 < 10) level.getEntitiesOfClass(Scarecrow.class, this.getBoundingBox().inflate(7), Scarecrow::isDressed).stream().findFirst().ifPresent(s -> this.startle(s.position()));
	}

	/** Wer schleicht, einen Strohhut trägt oder Körner in der Hand hält, macht ihr keine Angst. */
	private boolean shy(Player player) {
		return !player.isSpectator() && !player.isCreative() && !player.isDiscrete() && !player.getItemBySlot(EquipmentSlot.HEAD).is(CrowItems.STRAW_HAT) && !player.isHolding(s -> s.is(CrowTags.CROW_FOOD));
	}

	/** Auffliegen und weg von hier. */
	public void startle(Vec3 from) {
		this.danger = from;
		this.fleeing = 40 + this.random.nextInt(30);
		this.stopRiding();
	}

	private void letGo(ServerLevel level) {
		ItemStack held = this.getMainHandItem();
		if (held.isEmpty()) return;
		this.spawnAtLocation(level, held.copy());
		this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
	}

	private void hold(ItemStack stack) {
		this.setItemSlot(EquipmentSlot.MAINHAND, stack);
		this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
		this.carrying = 0;
	}

	// ---------- Auf dem Strohhut ----------

	public boolean isOnHat() {
		return this.entityData.get(HAT) != 0;
	}

	public @Nullable Player getWearer() {
		int id = this.entityData.get(HAT);
		return id != 0 && this.level().getEntity(id) instanceof Player player ? player : null;
	}

	/** Platz oben auf dem Hut. Neigt der Träger den Kopf, bleibt sie trotzdem gerade sitzen. */
	public static double hatHeight(Player wearer) {
		return wearer.getBbHeight() + 0.2;
	}

	private void sitOn(Player wearer) {
		if (this.level() instanceof ServerLevel) {
			if (!wearer.isDiscrete()) this.settled = true;
			boolean off = wearer.isRemoved() || !wearer.isAlive() || wearer.isSpectator() || wearer.isInWater() || wearer.isSleeping() || this.settled && wearer.isDiscrete() || !wearer.getItemBySlot(EquipmentSlot.HEAD).is(CrowItems.STRAW_HAT);
			if (off) {
				this.leaveHat();
				return;
			}
		}
		this.setPos(wearer.getX(), wearer.getY() + hatHeight(wearer), wearer.getZ());
		this.setDeltaMovement(Vec3.ZERO);
		this.setYRot(wearer.getYHeadRot());
		this.yBodyRot = this.yHeadRot = wearer.getYHeadRot();
		this.resetFallDistance();
	}

	private void leaveHat() {
		this.entityData.set(HAT, 0);
		this.noPhysics = false;
	}

	private void climb(ServerPlayer wearer) {
		this.stopRiding();
		this.setOrderedToSit(false);
		this.getNavigation().stop();
		this.settled = false;
		this.noPhysics = true;
		this.entityData.set(HAT, wearer.getId());
		CrowAdvancements.award(wearer, "crow_on_hat");
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.isOnHat();
	}

	/** Sonst würde sie dem Träger im Weg sitzen, wenn er nach oben klickt. */
	@Override
	public boolean isPickable() {
		return !this.isOnHat() && super.isPickable();
	}

	@Override
	public boolean isInWall() {
		return !this.isOnHat() && super.isInWall();
	}

	// ---------- Umgang ----------

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!this.isTame() && stack.is(CrowTags.CROW_FOOD)) {
			this.usePlayerItem(player, hand, stack);
			this.playSound(CrowSounds.CROW_PECK, 1.0F, 1.0F);
			if (!this.level().isClientSide()) {
				if (this.random.nextInt(4) == 0) {
					this.tame(player);
					this.getNavigation().stop();
					this.fleeing = 0;
					this.level().broadcastEntityEvent(this, (byte) 7);
					if (player instanceof ServerPlayer p) CrowAdvancements.award(p, "tame_crow");
				} else {
					this.level().broadcastEntityEvent(this, (byte) 6);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (!this.isTame() || !this.isOwnedBy(player)) return super.mobInteract(player, hand);
		if (stack.is(CrowTags.CROW_TREATS) && !this.isBaby()) {
			if (this.gift == 0 || !this.getMainHandItem().isEmpty()) return InteractionResult.PASS;
			this.usePlayerItem(player, hand, stack);
			this.playSound(CrowSounds.CROW_PECK, 1.0F, 1.2F);
			if (this.level() instanceof ServerLevel level) {
				this.setOrderedToSit(false);
				this.gift = 0;
				level.broadcastEntityEvent(this, (byte) 7);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isFood(stack)) return super.mobInteract(player, hand);
		if (player.isDiscrete() && !this.isBaby() && player.getItemBySlot(EquipmentSlot.HEAD).is(CrowItems.STRAW_HAT)) {
			if (player instanceof ServerPlayer p && this.level().getEntitiesOfClass(Crow.class, p.getBoundingBox().inflate(2), c -> c.getWearer() == p).isEmpty()) this.climb(p);
			return InteractionResult.SUCCESS;
		}
		if (!this.level().isClientSide()) {
			this.setOrderedToSit(!this.isOrderedToSit());
			this.getNavigation().stop();
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CrowTags.CROW_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Crow baby = CrowEntities.CROW.create(level, EntitySpawnReason.BREEDING);
		if (baby != null && this.isTame()) {
			baby.setOwnerReference(this.getOwnerReference());
			baby.setTame(true, true);
		}
		return baby;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (this.isOnHat() && source.is(DamageTypes.IN_WALL)) return false;
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt) {
			this.setOrderedToSit(false);
			this.leaveHat();
			this.startle(source.getSourcePosition() != null ? source.getSourcePosition() : this.position());
			if (!this.isTame()) for (Crow crow : level.getEntitiesOfClass(Crow.class, this.getBoundingBox().inflate(12))) if (!crow.isTame()) crow.startle(this.danger);
		}
		return hurt;
	}

	@Override
	protected boolean canFlyToOwner() {
		return true;
	}

	@Override
	protected boolean omnidirectionalAirMover() {
		return true;
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {}

	@Override
	public boolean causeFallDamage(double distance, float modifier, DamageSource source) {
		return false;
	}

	@Override
	protected boolean isFlapping() {
		return this.isFlyingNow() && this.flyDist > this.nextFlap;
	}

	@Override
	protected void onFlap() {
		this.playSound(CrowSounds.CROW_FLAP, 0.2F, 1.0F);
		this.nextFlap = this.flyDist + this.flapSpeed;
	}

	/** Nachts schlafen die Krähen und sind still. */
	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.level().isBrightOutside() ? CrowSounds.CROW_AMBIENT : null;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 260;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CrowSounds.CROW_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CrowSounds.CROW_DEATH;
	}

	// ---------- Verhalten ----------

	private abstract class CrowGoal extends Goal {
		protected int ticks;

		CrowGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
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
		public void stop() {
			Crow.this.entityData.set(PECKING, false);
		}

		/** Fliegt hin. Gibt true zurück, wenn sie da ist. */
		protected boolean flyTo(double x, double y, double z, double near, double speed) {
			if (Crow.this.distanceToSqr(x, y, z) < near * near) {
				Crow.this.getNavigation().stop();
				return true;
			}
			if (this.ticks % 20 == 1 || Crow.this.getNavigation().isDone()) Crow.this.getNavigation().moveTo(x, y, z, 0, speed);
			return false;
		}
	}

	/** Sucht im Umkreis den nächsten passenden Block. */
	private @Nullable BlockPos find(int range, int height, Predicate<BlockPos> fits) {
		return DamPlan.find(this.blockPosition(), range, height, fits);
	}

	private class FleeGoal extends CrowGoal {
		@Override
		public boolean canUse() {
			return Crow.this.fleeing > 0 && Crow.this.danger != null && !Crow.this.isOnHat();
		}

		@Override
		public void start() {
			super.start();
			if (Crow.this.random.nextInt(3) == 0) Crow.this.playSound(CrowSounds.CROW_AMBIENT, 1.0F, Crow.this.getVoicePitch() * 1.1F);
			Crow.this.setDeltaMovement(Crow.this.getDeltaMovement().add(0, 0.3, 0));
		}

		@Override
		public void tick() {
			if (this.ticks++ % 15 != 0 && !Crow.this.getNavigation().isDone()) return;
			Vec3 away = Crow.this.position().subtract(Crow.this.danger);
			Vec3 to = HoverRandomPos.getPos(Crow.this, 14, 7, away.x, away.z, (float) (Math.PI / 2.5), 8, 4);
			if (to != null) Crow.this.getNavigation().moveTo(to.x, to.y, to.z, 1.6);
		}
	}

	/** Zahme Krähe sucht in der Gegend und bringt ihrem Besitzer, was sie gefunden hat. */
	private class SearchGoal extends CrowGoal {
		private @Nullable Vec3 place;
		private int digging;

		@Override
		public boolean canUse() {
			if (!Crow.this.isTame() || Crow.this.isBaby() || Crow.this.isOrderedToSit() || Crow.this.gift > 0) return false;
			LivingEntity owner = Crow.this.getOwner();
			return owner != null && owner.distanceToSqr(Crow.this) < 32 * 32;
		}

		@Override
		public boolean canContinueToUse() {
			return this.canUse() && this.ticks < 900;
		}

		@Override
		public void start() {
			super.start();
			this.digging = 0;
			this.place = LandRandomPos.getPos(Crow.this, 12, 6);
			if (this.place == null) this.place = Crow.this.position();
		}

		@Override
		public void stop() {
			super.stop();
			// Zu lange gebraucht: später noch einmal.
			if (Crow.this.gift == 0 && this.ticks >= 900) Crow.this.gift = 1200;
		}

		@Override
		public void tick() {
			this.ticks++;
			if (Crow.this.gift > 0) return;
			if (!(Crow.this.level() instanceof ServerLevel level) || !(Crow.this.getOwner() instanceof LivingEntity owner)) return;
			if (Crow.this.getMainHandItem().isEmpty()) {
				if (this.digging == 0 && !this.flyTo(this.place.x, this.place.y, this.place.z, 1.5, 1.2) && this.ticks < 200) return;
				Crow.this.entityData.set(PECKING, true);
				if (this.digging++ % 10 == 0) Crow.this.peckAt(level, Crow.this.getOnPos());
				if (this.digging < 50) return;
				Crow.this.entityData.set(PECKING, false);
				LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Crow.this.position()).withParameter(LootContextParams.THIS_ENTITY, Crow.this).create(LootContextParamSets.GIFT);
				for (ItemStack found : level.getServer().reloadableRegistries().getLootTable(FINDS).getRandomItems(params)) Crow.this.hold(found);
				return;
			}
			Crow.this.getLookControl().setLookAt(owner);
			if (!this.flyTo(owner.getX(), owner.getY() + 0.5, owner.getZ(), 2.5, 1.4)) return;
			BehaviorUtils.throwItem(Crow.this, Crow.this.getMainHandItem().copy(), owner.position().add(0, 1, 0));
			Crow.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			Crow.this.playSound(CrowSounds.CROW_AMBIENT, 0.8F, 1.2F);
			Crow.this.gift = 6000 + Crow.this.random.nextInt(6000);
			if (owner instanceof ServerPlayer p) CrowAdvancements.award(p, "crow_gift");
		}
	}

	private void peckAt(ServerLevel level, BlockPos pos) {
		this.playSound(CrowSounds.CROW_PECK, 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
		BlockState state = level.getBlockState(pos);
		if (!state.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), this.getX(), pos.getY() + 1.05, this.getZ(), 4, 0.15, 0.02, 0.15, 0.05);
	}

	/** Wilde Krähe schnappt sich Glitzerndes, das herumliegt. */
	private class StealGoal extends CrowGoal {
		private @Nullable ItemEntity loot;

		@Override
		public boolean canUse() {
			if (Crow.this.isTame() || Crow.this.isBaby() || !Crow.this.getMainHandItem().isEmpty() || Crow.this.random.nextInt(reducedTickDelay(20)) != 0 || !Crow.this.griefing()) return false;
			this.loot = Crow.this.level().getEntitiesOfClass(ItemEntity.class, Crow.this.getBoundingBox().inflate(14, 8, 14), e -> !e.hasPickUpDelay() && e.getItem().is(CrowTags.CROW_SHINIES)).stream()
				.min((a, b) -> Double.compare(a.distanceToSqr(Crow.this), b.distanceToSqr(Crow.this))).orElse(null);
			return this.loot != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.loot != null && this.loot.isAlive() && this.ticks < 300;
		}

		@Override
		public void tick() {
			this.ticks++;
			if (this.loot == null) return;
			Crow.this.getLookControl().setLookAt(this.loot);
			if (!this.flyTo(this.loot.getX(), this.loot.getY() + 0.1, this.loot.getZ(), 1.1, 1.3)) return;
			ItemStack pile = this.loot.getItem();
			Crow.this.onItemPickup(this.loot);
			Crow.this.take(this.loot, 1);
			Crow.this.hold(pile.split(1));
			if (pile.isEmpty()) this.loot.discard();
			else this.loot.setItem(pile.copy());
			Crow.this.playSound(CrowSounds.CROW_AMBIENT, 1.0F, 1.2F);
			Crow.this.startle(this.loot.position());
			this.loot = null;
		}
	}

	/** Bringt die Beute ins nächste Nest. */
	private class StashGoal extends CrowGoal {
		private @Nullable BlockPos nest;

		@Override
		public boolean canUse() {
			if (Crow.this.isTame() || Crow.this.getMainHandItem().isEmpty() || Crow.this.random.nextInt(reducedTickDelay(60)) != 0) return false;
			this.nest = Crow.this.find(20, 12, p -> Crow.this.level().getBlockState(p).is(CrowBlocks.CROW_NEST));
			return this.nest != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.nest != null && this.ticks < 400 && !Crow.this.getMainHandItem().isEmpty();
		}

		@Override
		public void tick() {
			this.ticks++;
			if (this.nest == null) return;
			if (!this.flyTo(this.nest.getX() + 0.5, this.nest.getY() + 0.5, this.nest.getZ() + 0.5, 1.3, 1.2)) return;
			if (Crow.this.level().getBlockEntity(this.nest) instanceof CrowNestBlockEntity nest) {
				ItemStack held = Crow.this.getMainHandItem().copy();
				if (nest.put(held)) {
					Crow.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					Crow.this.playSound(CrowSounds.CROW_PECK, 0.7F, 1.0F);
				}
			}
			this.nest = null;
		}
	}

	/** Pickt junge Saat aus dem Feld, wenn keine angezogene Vogelscheuche aufpasst. */
	private class PeckGoal extends CrowGoal {
		private @Nullable BlockPos crop;
		private int eating;

		private boolean young(BlockPos p) {
			BlockState state = Crow.this.level().getBlockState(p);
			return state.getBlock() instanceof CropBlock crop && crop.getAge(state) * 2 <= crop.getMaxAge();
		}

		@Override
		public boolean canUse() {
			if (Crow.this.hunger > 0 || Crow.this.isTame() || !Crow.this.level().isBrightOutside() || Crow.this.random.nextInt(reducedTickDelay(40)) != 0 || !Crow.this.griefing()) return false;
			this.crop = Crow.this.find(14, 6, this::young);
			if (this.crop == null || Scarecrow.guards(Crow.this.level(), this.crop)) {
				Crow.this.hunger = 200;
				return false;
			}
			return true;
		}

		@Override
		public boolean canContinueToUse() {
			return this.crop != null && this.ticks < 400 && this.young(this.crop);
		}

		@Override
		public void start() {
			super.start();
			this.eating = 0;
		}

		@Override
		public void tick() {
			this.ticks++;
			// Goals ticken noch einmal, bevor sie enden: Dann ist die Saat schon weg.
			if (this.crop == null || !(Crow.this.level() instanceof ServerLevel level)) return;
			Crow.this.getLookControl().setLookAt(this.crop.getX() + 0.5, this.crop.getY(), this.crop.getZ() + 0.5);
			if (this.eating == 0 && !this.flyTo(this.crop.getX() + 0.5, this.crop.getY() + 0.1, this.crop.getZ() + 0.5, 0.9, 1.0)) return;
			Crow.this.entityData.set(PECKING, true);
			if (this.eating++ % 10 == 0) Crow.this.peckAt(level, this.crop.below());
			if (this.eating < 60) return;
			level.gameEvent(GameEvent.BLOCK_DESTROY, this.crop, GameEvent.Context.of(Crow.this));
			level.levelEvent(2001, this.crop, net.minecraft.world.level.block.Block.getId(level.getBlockState(this.crop)));
			level.removeBlock(this.crop, false);
			Crow.this.hunger = 1200 + Crow.this.random.nextInt(1200);
			this.crop = null;
		}
	}

	/** Setzt sich auf eine Vogelscheuche ohne Kleider. Auf einen Strohmann nie, auch wenn er genauso aussieht. */
	private class PerchGoal extends CrowGoal {
		private @Nullable Scarecrow perch;
		private int stay;

		private boolean free(Scarecrow s) {
			return !s.isDressed() && s.isAlive() && s.getPassengers().size() < 3;
		}

		@Override
		public boolean canUse() {
			if (Crow.this.isPassenger()) return true;
			if (Crow.this.isBaby() || Crow.this.random.nextInt(reducedTickDelay(120)) != 0) return false;
			this.perch = Crow.this.level().getEntitiesOfClass(Scarecrow.class, Crow.this.getBoundingBox().inflate(16, 8, 16), this::free).stream()
				.min((a, b) -> Double.compare(a.distanceToSqr(Crow.this), b.distanceToSqr(Crow.this))).orElse(null);
			return this.perch != null;
		}

		@Override
		public void start() {
			super.start();
			this.stay = 400 + Crow.this.random.nextInt(1200);
		}

		@Override
		public boolean canContinueToUse() {
			if (Crow.this.isPassenger()) return this.ticks < this.stay || !Crow.this.level().isBrightOutside();
			return this.perch != null && this.ticks < 300 && this.free(this.perch);
		}

		@Override
		public void stop() {
			super.stop();
			if (Crow.this.isPassenger()) Crow.this.stopRiding();
			this.perch = null;
		}

		@Override
		public void tick() {
			this.ticks++;
			if (Crow.this.isPassenger()) {
				if (Crow.this.random.nextInt(60) == 0) Crow.this.getLookControl().setLookAt(Crow.this.getX() + Crow.this.random.nextGaussian(), Crow.this.getEyeY() + Crow.this.random.nextGaussian() * 0.3, Crow.this.getZ() + Crow.this.random.nextGaussian());
				return;
			}
			if (this.perch != null && this.flyTo(this.perch.getX(), this.perch.getY() + 1.6, this.perch.getZ(), 1.4, 1.0) && Crow.this.startRiding(this.perch)) {
				Crow.this.setYRot(this.perch.getYRot());
				this.ticks = 0;
			}
		}
	}
}

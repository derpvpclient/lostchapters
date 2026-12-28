package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.caravan.CaravanAdvancements;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import de.derpvpclient.lostchapters.caravan.world.CaravanRoutes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Lastriese: haushohes, zotteliges Lasttier der Wüste. Wild zieht er in kleinen Herden, als Karawane trägt er einen Laden
 * von Oase zu Oase. Auf seinem Rücken kann man stehen und herumlaufen. Ein Jungtier lässt sich mit Datteln zähmen und
 * trägt ausgewachsen vier Spieler und vier Truhen.
 */
public class LoadGiant extends Animal implements OwnableEntity {
	/** Plattform und Trefferbox enden auf derselben Höhe, darauf stehen die Mitreisenden. */
	public static final float WIDTH = 3.9F, HEIGHT = 5.5F;
	public static final int FARE = 3;
	private static final EntityDimensions BABY = EntityDimensions.scalable(1.4F, 1.95F).withEyeHeight(1.6F);
	private static final EntityDataAccessor<Boolean> CARAVAN = SynchedEntityData.defineId(LoadGiant.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> CHESTS = SynchedEntityData.defineId(LoadGiant.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> BELL = SynchedEntityData.defineId(LoadGiant.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<java.util.Optional<EntityReference<LivingEntity>>> OWNER = SynchedEntityData.defineId(LoadGiant.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);

	private final SimpleContainer cargo = new SimpleContainer(4 * 27);
	private CaravanRoutes.@Nullable Route route;
	private @Nullable CaravanTrader trader;
	/** Wer oben steht und seit wo. */
	private final Map<UUID, BlockPos> riders = new HashMap<>();
	private final List<Husk> raiders = new ArrayList<>();
	private long lastRaidDay = -1;
	/** Ticks bis zum Überfall, solange läutet die Glocke. */
	private int alarm;
	private int raidTicks, stuck;
	private double stride;

	public LoadGiant(EntityType<? extends LoadGiant> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 120.0).add(Attributes.MOVEMENT_SPEED, 0.16).add(Attributes.ATTACK_DAMAGE, 12.0)
			.add(Attributes.ATTACK_KNOCKBACK, 2.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 2.0).add(Attributes.SAFE_FALL_DISTANCE, 8.0).add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3, true));
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.1, s -> s.is(CaravanTags.DESERT_ANIMAL_FOOD), false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(CARAVAN, false).define(CHESTS, 0).define(BELL, 0).define(OWNER, java.util.Optional.empty());
	}

	public boolean isCaravan() {
		return this.entityData.get(CARAVAN);
	}

	public int chests() {
		return this.entityData.get(CHESTS);
	}

	/** Restliche Ticks, in denen die Glocke am Hals schwingt. */
	public int bell() {
		return this.entityData.get(BELL);
	}

	public boolean isTame() {
		return this.entityData.get(OWNER).isPresent();
	}

	@Override
	public @Nullable EntityReference<LivingEntity> getOwnerReference() {
		return this.entityData.get(OWNER).orElse(null);
	}

	@Override
	public EntityDimensions getDefaultDimensions(Pose pose) {
		return this.isBaby() ? BABY : super.getDefaultDimensions(pose);
	}

	// ---------- Oben stehen ----------

	/**
	 * Fester Boden nur für den, der darüber ist, sonst ließe sich zwischen den Beinen nicht durchlaufen. Auf dem Server
	 * gilt er nicht für Spieler: Deren Position rechnet ihr eigenes Spiel, der Riese ist dort schon einen Schritt weiter.
	 */
	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		if (other == null || this.isBaby() || !this.isAlive() || other instanceof LoadGiant) return false;
		if (other instanceof Player && !this.level().isClientSide()) return false;
		return other.getY() >= this.getY() + this.getBbHeight() - 0.35;
	}

	@Override
	public boolean isPushable() {
		return this.isBaby();
	}

	/** Steht jemand auf dem Rücken? */
	public boolean carries(Entity e) {
		return !e.isPassenger() && Math.abs(e.getX() - this.getX()) < WIDTH / 2 + 0.3 && Math.abs(e.getZ() - this.getZ()) < WIDTH / 2 + 0.3
			&& e.getY() > this.getY() + HEIGHT - 0.8 && e.getY() < this.getY() + HEIGHT + 3;
	}

	/** Hebt einen Spieler auf die Plattform. */
	private void lift(Player player) {
		Vec3 spot = new Vec3(0.6, HEIGHT + 0.05, 0.2).yRot(-this.yBodyRot * Mth.DEG_TO_RAD);
		player.teleportTo(this.getX() + spot.x, this.getY() + spot.y, this.getZ() + spot.z);
		player.resetFallDistance();
	}

	// ---------- Karawane ----------

	public void setCaravan(CaravanRoutes.Route route) {
		this.route = route;
		this.entityData.set(CARAVAN, true);
		this.goalSelector.removeAllGoals(g -> true);
		this.targetSelector.removeAllGoals(g -> true);
		this.setPersistenceRequired();
	}

	/** Der Händler steigt zu: oben auf der Reise, unten am Rastplatz. */
	public void join(CaravanRoutes.Route route) {
		if (!(this.level() instanceof ServerLevel level)) return;
		CaravanTrader t = CaravanEntities.TRADER.create(level, EntitySpawnReason.EVENT);
		if (t == null) return;
		t.travel(route.goods());
		t.snapTo(this.getX(), this.getY() + HEIGHT, this.getZ(), this.getYRot(), 0);
		level.addFreshEntity(t);
		this.trader = t;
		if (route.isResting(level)) this.unload(route);
		else this.pack();
	}

	/** Rast: Händler steigt ab und breitet die neuen Waren aus. */
	public void unload(CaravanRoutes.Route route) {
		CaravanTrader t = this.trader;
		if (t == null || t.isRemoved()) return;
		t.setGoods(route.goods());
		t.stopRiding();
		Vec3 side = new Vec3(3.4, 0, 0).yRot(-this.yBodyRot * Mth.DEG_TO_RAD);
		BlockPos at = BlockPos.containing(this.getX() + side.x, 0, this.getZ() + side.z);
		at = at.atY(this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()));
		t.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, this.getYRot() + 90, 0);
		t.setHomeTo(at, 4);
	}

	/** Weiter geht es: Händler steigt auf, die Glocke läutet zur Abfahrt. */
	public void pack() {
		if (this.trader != null && !this.trader.isRemoved()) this.trader.startRiding(this, true, true);
		this.ring(50);
	}

	public void dismiss() {
		if (this.trader != null) this.trader.discard();
		this.discard();
	}

	/** Gerade kein Überfall, es kann weitergehen. */
	public boolean isCalm() {
		return this.alarm == 0 && this.raiders.isEmpty();
	}

	/** An einer Station angekommen: Wer von einer anderen mitgeritten ist, hat die Fahrt geschafft. */
	public void arrive(BlockPos station, boolean home) {
		this.ring(60);
		if (!(this.level() instanceof ServerLevel level)) return;
		for (ServerPlayer p : level.players()) {
			BlockPos since = this.riders.get(p.getUUID());
			if (since != null && this.carries(p) && since.distSqr(p.blockPosition()) > 80 * 80) CaravanAdvancements.award(p, "hitched_ride");
			if (home && p.distanceToSqr(this) < 64 * 64) CaravanAdvancements.award(p, "next_stop_home");
		}
	}

	public void ring(int ticks) {
		this.entityData.set(BELL, ticks);
		this.playSound(CaravanSounds.BELL, 3.0F, 0.9F);
	}

	@Override
	public void travel(Vec3 input) {
		if (this.route == null || !(this.level() instanceof ServerLevel level)) {
			super.travel(input);
			return;
		}
		boolean walk = !this.route.isResting(level) && this.route.left() > this.route.stop() && this.isCalm();
		double speed = 0;
		if (walk) {
			double want = Math.toDegrees(Math.atan2(-(this.route.to.getX() + 0.5 - this.getX()), this.route.to.getZ() + 0.5 - this.getZ()));
			double yaw = this.steer(level, want);
			float turned = Mth.approachDegrees(this.getYRot(), (float) yaw, 1.6F);
			this.setYRot(turned);
			this.yBodyRot = turned;
			this.yHeadRot = turned;
			speed = CaravanRoutes.SPEED * (Math.abs(Mth.wrapDegrees(yaw - turned)) > 30 ? 0.35 : 1);
		}
		double rad = this.getYRot() * Mth.DEG_TO_RAD;
		double x = this.getX() - Math.sin(rad) * speed, z = this.getZ() + Math.cos(rad) * speed;
		// Die vier Füße tragen ihn: Er steht auf dem Mittel aus höchstem und mittlerem Boden und wippt nicht über jede Stufe.
		double ground = this.ground(level, x, z), dy = Math.clamp(ground - this.getY(), -0.12, 0.16);
		this.setPos(x, this.getY() + dy, z);
		this.setDeltaMovement(Vec3.ZERO);
		this.setOnGround(true);
		this.resetFallDistance();
		this.stride += speed;
		if (this.stride > 1.7) {
			this.stride = 0;
			this.playSound(CaravanSounds.GIANT_STEP, 0.9F, 0.9F + this.random.nextFloat() * 0.2F);
			BlockState s = level.getBlockState(this.getOnPos());
			if (!s.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), this.getX(), this.getY() + 0.1, this.getZ(), 10, 1.4, 0.1, 1.4, 0.05);
		}
	}

	private double ground(ServerLevel level, double x, double z) {
		double high = -1000, sum = 0;
		for (int i = 0; i < 4; i++) {
			int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x + ((i & 1) == 0 ? -1.1 : 1.1)), Mth.floor(z + (i < 2 ? -1.1 : 1.1)));
			high = Math.max(high, h);
			sum += h;
		}
		return Math.min(high, sum / 4 + 1);
	}

	/** Sucht um Felsen, Seen und Häuser herum einen Weg. Findet sich lange keiner, geht er geradeaus und steigt darüber. */
	private double steer(ServerLevel level, double want) {
		if (this.stuck > 0) {
			this.stuck--;
			return want;
		}
		int here = Mth.floor(this.getY());
		for (int turn = 0; turn <= 100; turn += 20) for (int side = -1; side <= 1; side += 2) {
			double yaw = want + turn * side, rad = Math.toRadians(yaw);
			boolean free = true;
			for (int d = 4; d <= 10 && free; d += 3) for (int w = -2; w <= 2 && free; w += 2) {
				int px = Mth.floor(this.getX() - Math.sin(rad) * d + Math.cos(rad) * w), pz = Mth.floor(this.getZ() + Math.cos(rad) * d + Math.sin(rad) * w);
				int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz);
				free = Math.abs(h - here) <= 2 + d / 3 && !level.getFluidState(new BlockPos(px, h - 1, pz)).is(FluidTags.WATER);
			}
			if (free) return yaw;
		}
		this.stuck = 80;
		return want;
	}

	// ---------- Überfall ----------

	private void watch(ServerLevel level) {
		this.raiders.removeIf(h -> h.isRemoved() || !h.isAlive());
		if (this.alarm > 0) {
			if (this.alarm % 40 == 0) this.ring(35);
			if (--this.alarm == 0) this.raid(level);
			return;
		}
		if (this.raidTicks > 0) {
			this.raidTicks--;
			if (this.raiders.isEmpty()) {
				this.raidTicks = 0;
				for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 48 * 48 && !p.isSpectator()) {
					CaravanRoutes.of(level).thank(p);
					p.sendOverlayMessage(Component.translatable("entity.lostchapters.load_giant.saved"));
				}
			} else if (this.raidTicks == 0) this.raiders.forEach(Entity::discard);
			else if (this.raidTicks % 40 == 0) for (Husk h : this.raiders) {
				// Wer oben auf der Plattform steht, ist für sie unerreichbar: Dann geht es gegen den Lastriesen.
				if (h.getTarget() == null || this.carries(h.getTarget())) h.setTarget(this);
			}
			return;
		}
		long day = level.getOverworldClockTime() / 24000L;
		if (this.tickCount % 100 != 0 || !level.isDarkOutside() || day == this.lastRaidDay || level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
		if (level.getOverworldClockTime() % 24000L < 14500 || level.getNearestPlayer(this, 40) == null) return;
		this.lastRaidDay = day;
		if (this.random.nextInt(5) < 2) this.alarm = 240;
	}

	/** Läutet zum Überfall. Auch für Tests. */
	public void alarm() {
		this.alarm = 240;
	}

	private void raid(ServerLevel level) {
		int count = 4 + this.random.nextInt(3) + level.getDifficulty().getId();
		for (int i = 0; i < count; i++) {
			double a = this.random.nextDouble() * Math.PI * 2, d = 22 + this.random.nextDouble() * 6;
			int x = Mth.floor(this.getX() + Math.cos(a) * d), z = Mth.floor(this.getZ() + Math.sin(a) * d);
			BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			Husk h = level.isLoaded(at) ? EntityTypes.HUSK.create(level, EntitySpawnReason.EVENT) : null;
			if (h == null) continue;
			h.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(a) + 90, 0);
			h.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.EVENT, null);
			h.setPersistenceRequired();
			h.setTarget(this);
			level.addFreshEntity(h);
			this.raiders.add(h);
		}
		this.raidTicks = 3000;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.bell() > 0) this.entityData.set(BELL, this.bell() - 1);
		if (this.isBaby()) return;
		// Der Server hält das Stehen auf dem Rücken sonst für Fliegen.
		for (ServerPlayer p : level.players()) {
			boolean on = this.carries(p);
			if (on) {
				p.connection.resetFlyingTicks();
				p.resetFallDistance();
				this.riders.putIfAbsent(p.getUUID(), p.blockPosition());
			} else if (this.riders.containsKey(p.getUUID()) && p.distanceToSqr(this) > 12 * 12) this.riders.remove(p.getUUID());
		}
		if (this.route != null) this.watch(level);
		else if (this.isCaravan() && this.tickCount > 40) this.discard();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.isCaravan()) {
			if (source.getEntity() instanceof Player p && !p.isCreative()) CaravanRoutes.of(level).offend(p);
			// Die Karawane hält einiges aus, damit ein Überfall Zeit zum Helfen lässt.
			if (source.getEntity() instanceof Husk) amount *= 0.5F;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.trader != null && this.trader.isPassenger()) this.trader.stopRiding();
	}

	@Override
	public boolean shouldBeSaved() {
		return !this.isCaravan() && super.shouldBeSaved();
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	// ---------- Zähmen, reiten, beladen ----------

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		ItemStack stack = player.getItemInHand(hand);
		if (hand != InteractionHand.MAIN_HAND || this.isBaby() || !this.isAlive()) return super.interact(player, hand, location);
		if (this.isCaravan()) return this.board(player, stack);
		if (!this.isTame()) return super.interact(player, hand, location);
		if (stack.is(Items.CHEST) && this.chests() < 4) {
			if (!this.level().isClientSide()) {
				this.entityData.set(CHESTS, this.chests() + 1);
				this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 0.8F);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isFood(stack)) return super.interact(player, hand, location);
		if (player.isSecondaryUseActive()) {
			// Welche Truhe aufgeht, entscheidet die Seite, an der man steht.
			if (this.chests() == 0) return InteractionResult.PASS;
			if (player instanceof ServerPlayer sp) {
				Vec3 at = player.position().subtract(this.position()).yRot(this.yBodyRot * Mth.DEG_TO_RAD);
				int side = Math.min(this.chests() - 1, (at.x > 0 ? 0 : 1) + (at.z > 0 ? 0 : 2));
				this.openCargo(sp, side);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.getPassengers().size() < 4) {
			if (!this.level().isClientSide()) player.startRiding(this);
			return InteractionResult.SUCCESS;
		}
		return super.interact(player, hand, location);
	}

	/** Mitfahren kostet ein paar Smaragde. Absteigen darf jeder umsonst. */
	private InteractionResult board(Player player, ItemStack stack) {
		if (this.level() instanceof ServerLevel level && !this.carries(player)) {
			CaravanRoutes routes = CaravanRoutes.of(level);
			String answer = null;
			if (routes.isAngryAt(player)) answer = "angry";
			else if (routes.isGratefulTo(player) || player.isCreative()) this.lift(player);
			else if (stack.is(Items.EMERALD) && stack.getCount() >= FARE) {
				stack.shrink(FARE);
				this.playSound(SoundEvents.WANDERING_TRADER_YES, 1.0F, 1.0F);
				this.lift(player);
			} else answer = "fare";
			if (answer != null) player.sendOverlayMessage(Component.translatable("entity.lostchapters.load_giant." + answer, FARE));
		}
		return InteractionResult.SUCCESS;
	}

	private void openCargo(ServerPlayer player, int chest) {
		NonNullList<ItemStack> items = this.cargo.getItems();
		SimpleContainer view = new SimpleContainer(27) {
			@Override
			public boolean stillValid(Player p) {
				return LoadGiant.this.isAlive() && p.distanceToSqr(LoadGiant.this) < 100;
			}

			@Override
			public void setChanged() {
				super.setChanged();
				for (int i = 0; i < 27; i++) items.set(chest * 27 + i, this.getItem(i));
			}
		};
		// Jede Truhe ist ein Ausschnitt der ganzen Ladung.
		for (int i = 0; i < 27; i++) view.getItems().set(i, items.get(chest * 27 + i));
		player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory, view), this.getDisplayName()));
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (this.isBaby() && !this.isTame() && this.isFood(stack)) {
			if (this.level() instanceof ServerLevel level) {
				this.usePlayerItem(player, hand, stack);
				boolean tamed = this.random.nextInt(4) == 0;
				if (tamed) {
					this.entityData.set(OWNER, java.util.Optional.of(EntityReference.of(player)));
					this.setPersistenceRequired();
				}
				level.sendParticles(tamed ? ParticleTypes.HEART : ParticleTypes.SMOKE, this.getX(), this.getY() + this.getBbHeight() + 0.3, this.getZ(), 7, 0.5, 0.3, 0.5, 0.02);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	public void tame(Player player) {
		this.entityData.set(OWNER, java.util.Optional.of(EntityReference.of(player)));
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return !this.isBaby() && this.getPassengers().size() < (this.isCaravan() ? 1 : 4);
	}

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return !this.isCaravan() && this.isTame() && this.getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger();
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		int i = Math.max(0, this.getPassengers().indexOf(passenger));
		double x = (i & 1) == 0 ? 0.75 : -0.75, z = i < 2 ? 0.9 : -0.8;
		if (this.isCaravan()) {
			x = -1.2;
			z = 1.1;
		}
		return new Vec3(x, HEIGHT, z).yRot(-this.yBodyRot * Mth.DEG_TO_RAD);
	}

	@Override
	protected void tickRidden(Player controller, Vec3 input) {
		super.tickRidden(controller, input);
		// Dreht sich schwerfällig in die Blickrichtung.
		float turned = Mth.approachDegrees(this.getYRot(), controller.getYRot(), 2.5F);
		this.setRot(turned, controller.getXRot() * 0.3F);
		this.yRotO = this.yBodyRot = this.yHeadRot = turned;
	}

	@Override
	protected Vec3 getRiddenInput(Player controller, Vec3 self) {
		return new Vec3(0, 0, controller.zza > 0 ? controller.zza : controller.zza * 0.3);
	}

	@Override
	protected float getRiddenSpeed(Player controller) {
		return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.25F;
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		Vec3 side = new Vec3(3, 0, 0).yRot(-this.yBodyRot * Mth.DEG_TO_RAD);
		BlockPos at = BlockPos.containing(this.getX() + side.x, this.getY(), this.getZ() + side.z);
		for (int y = 3; y >= -3; y--) if (!this.level().getBlockState(at.above(y - 1)).getCollisionShape(this.level(), at.above(y - 1)).isEmpty() && this.level().isEmptyBlock(at.above(y)) && this.level().isEmptyBlock(at.above(y + 1)))
			return Vec3.atBottomCenterOf(at.above(y));
		return super.getDismountLocationForPassenger(passenger);
	}

	@Override
	protected void dropEquipment(ServerLevel level) {
		super.dropEquipment(level);
		for (ItemStack s : this.cargo.removeAllItems()) this.spawnAtLocation(level, s);
		if (this.chests() > 0) this.spawnAtLocation(level, new ItemStack(Items.CHEST, this.chests()));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CaravanTags.DESERT_ANIMAL_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CaravanEntities.LOAD_GIANT.create(level, EntitySpawnReason.BREEDING);
	}

	// ---------- Klang und Speicher ----------

	@Override
	protected SoundEvent getAmbientSound() {
		return CaravanSounds.GIANT_AMBIENT;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 300;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CaravanSounds.GIANT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CaravanSounds.GIANT_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(CaravanSounds.GIANT_STEP, this.isBaby() ? 0.2F : 0.8F, this.isBaby() ? 1.5F : 1.0F);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Chests", this.chests());
		EntityReference.store(this.getOwnerReference(), output, "Owner");
		ContainerHelper.saveAllItems(output.child("Cargo"), this.cargo.getItems());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(CHESTS, Math.clamp(input.getIntOr("Chests", 0), 0, 4));
		this.entityData.set(OWNER, java.util.Optional.ofNullable(EntityReference.readWithOldOwnerConversion(input, "Owner", this.level())));
		input.child("Cargo").ifPresent(c -> ContainerHelper.loadAllItems(c, this.cargo.getItems()));
	}
}

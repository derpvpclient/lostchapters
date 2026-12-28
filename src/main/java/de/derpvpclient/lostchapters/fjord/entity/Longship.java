package de.derpvpclient.lostchapters.fjord.entity;

import de.derpvpclient.lostchapters.fjord.FjordAdvancements;
import de.derpvpclient.lostchapters.fjord.FjordItems;
import de.derpvpclient.lostchapters.fjord.FjordSounds;
import de.derpvpclient.lostchapters.mixin.AbstractBoatAccess;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Langboot für sechs. Der Erste steht hinten am Ruder, die anderen rudern: Jeder Mitfahrer macht es schneller.
 * Das Segel lässt sich färben.
 */
public class Longship extends AbstractBoat {
	public static final int SEATS = 6;
	private static final EntityDataAccessor<Integer> SAIL = SynchedEntityData.defineId(Longship.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> ESCORTED = SynchedEntityData.defineId(Longship.class, EntityDataSerializers.BOOLEAN);
	/** Sitzplätze: links, vorn. */
	private static final double[][] PLACES = {{0, -1.7}, {0.5, -0.65}, {-0.5, -0.65}, {0.5, 0.65}, {-0.5, 0.65}, {0, 1.6}};
	private int escort;
	/** Nur Client: 1 Segel gesetzt, und wie schnell es fährt. */
	public float hoist, oHoist, fast, oFast;

	public Longship(EntityType<? extends Longship> type, Level level) {
		super(type, level, () -> FjordItems.LONGSHIP);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(SAIL, DyeColor.RED.getId());
		data.define(ESCORTED, false);
	}

	public DyeColor sail() {
		return DyeColor.byId(this.entityData.get(SAIL));
	}

	public void sail(DyeColor color) {
		this.entityData.set(SAIL, color.getId());
	}

	/** Orcas schwimmen gerade nebenher. */
	void escorted() {
		this.escort = 40;
	}

	// ---------- Plätze ----------

	@Override
	protected int getMaxPassengers() {
		return SEATS;
	}

	@Override
	protected double rideHeight(EntityDimensions dimensions) {
		return 0.75;
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		int i = Math.clamp(this.getPassengers().indexOf(passenger), 0, SEATS - 1);
		return new Vec3(PLACES[i][0], this.rideHeight(dimensions) + (i == 0 ? 0.12 : 0), PLACES[i][1]).yRot(-this.getYRot() * Mth.DEG_TO_RAD);
	}

	// ---------- Fahrt ----------

	@Override
	public void tick() {
		AbstractBoatAccess boat = (AbstractBoatAccess) this;
		// Lang und schwer: Es dreht träger als ein kleines Boot.
		boat.lostchapters$setDeltaRotation(boat.lostchapters$getDeltaRotation() * 0.86F);
		if (this.level().isClientSide() && this.isLocalInstanceAuthoritative() && this.isInWater() && this.getPaddleState(0) && this.getPaddleState(1)) {
			double push = 0.004 * (this.getPassengers().size() - 1) + (this.entityData.get(ESCORTED) ? 0.008 : 0);
			this.addDeltaMovement(-Mth.sin(this.getYRot() * Mth.DEG_TO_RAD) * push, 0, Mth.cos(this.getYRot() * Mth.DEG_TO_RAD) * push);
		}
		super.tick();
		if (this.level().isClientSide()) {
			this.sailing();
			return;
		}
		if (this.escort > 0) this.escort--;
		this.entityData.set(ESCORTED, this.escort > 0);
		if (this.tickCount % 20 == 0 && this.getPassengers().size() >= SEATS) for (Entity e : this.getPassengers()) if (e instanceof ServerPlayer p) FjordAdvancements.award(p, "full_ship");
		if (this.tickCount % 20 == 0 && this.getFirstPassenger() instanceof ServerPlayer p && this.isInWater()) FjordAdvancements.award(p, "set_sail");
		if (this.isVehicle() && this.random.nextInt(160) == 0 && this.isInWater()) this.playSound(FjordSounds.LONGSHIP_CREAK, 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
	}

	/** Segel und Bugwelle. */
	private void sailing() {
		this.oHoist = this.hoist;
		this.oFast = this.fast;
		this.hoist = Math.clamp(this.hoist + (this.isVehicle() ? 0.05F : -0.05F), 0, 1);
		this.fast += ((float) Math.hypot(this.getX() - this.xo, this.getZ() - this.zo) - this.fast) * 0.1F;
		if (this.fast < 0.12 || !this.isInWater()) return;
		Vec3 ahead = Vec3.directionFromRotation(0, this.getYRot()), side = new Vec3(-ahead.z, 0, ahead.x);
		for (int s = -1; s <= 1; s += 2) {
			Vec3 p = this.position().add(ahead.scale(2.1 - this.random.nextDouble() * 0.8)).add(side.scale(s * 0.9));
			this.level().addParticle(ParticleTypes.SPLASH, p.x, this.getY() + 0.45, p.z, side.x * s * 0.15, 0.05, side.z * s * 0.15);
		}
	}

	@Override
	protected @Nullable SoundEvent getPaddleSound() {
		return this.isInWater() ? FjordSounds.LONGSHIP_ROW : super.getPaddleSound();
	}

	// ---------- Segel ----------

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		ItemStack stack = player.getItemInHand(hand);
		DyeColor color = stack.get(DataComponents.DYE);
		if (color == null || color == this.sail()) return super.interact(player, hand, location);
		if (!this.level().isClientSide()) {
			this.sail(color);
			this.playSound(SoundEvents.DYE_USE, 1.0F, 1.0F);
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	/** Das Boot behält als Item die Farbe seines Segels. */
	@Override
	protected void destroy(ServerLevel level, DamageSource source) {
		this.kill(level);
		if (!level.getGameRules().get(GameRules.ENTITY_DROPS)) return;
		ItemStack stack = new ItemStack(FjordItems.LONGSHIP);
		stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
		if (this.sail() != DyeColor.RED) stack.set(DataComponents.BASE_COLOR, this.sail());
		this.spawnAtLocation(level, stack);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		this.applyImplicitComponentIfPresent(components, DataComponents.BASE_COLOR);
	}

	@Override
	protected <T> boolean applyImplicitComponent(DataComponentType<T> type, T value) {
		if (type != DataComponents.BASE_COLOR) return super.applyImplicitComponent(type, value);
		this.sail(castComponentValue(DataComponents.BASE_COLOR, value));
		return true;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.store("Sail", DyeColor.CODEC, this.sail());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.sail(input.read("Sail", DyeColor.CODEC).orElse(DyeColor.RED));
	}
}

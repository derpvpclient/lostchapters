package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.caravan.CaravanAdvancements;
import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Sandsegler: Schlitten mit Segel für zwei. Auf Sand gleitet er, bergab nimmt er Fahrt auf, und ein Sandsturm treibt ihn richtig an. */
public class SandSailer extends VehicleEntity {
	private static final double GRAVITY = 0.06, TOP = 0.62, STORM_TOP = 1.05;
	private double lastY;
	/** Strecke ohne Halt (nur Server). */
	private double run;
	private int still;
	/** Für das Modell: Neigung in Fahrtrichtung und Bauschen des Segels. */
	public float lean, oLean, sail, oSail;

	public SandSailer(EntityType<? extends SandSailer> type, Level level) {
		super(type, level);
		this.blocksBuilding = true;
	}

	@Override
	public void tick() {
		if (this.getHurtTime() > 0) this.setHurtTime(this.getHurtTime() - 1);
		if (this.getDamage() > 0) this.setDamage(this.getDamage() - 1);
		super.tick();
		double fromX = this.getX(), fromZ = this.getZ();
		if (this.isLocalInstanceAuthoritative()) {
			this.steer();
			this.move(MoverType.SELF, this.getDeltaMovement());
		} else this.setDeltaMovement(Vec3.ZERO);
		this.applyEffectsFromBlocks();
		if (this.level().isClientSide()) this.animate();
		else this.count(Math.hypot(this.getX() - this.xo, this.getZ() - this.zo));
		this.lastY = this.getY();
	}

	private BlockState ground() {
		return this.level().getBlockState(net.minecraft.core.BlockPos.containing(this.getX(), this.getY() - 0.1, this.getZ()));
	}

	private void steer() {
		Vec3 v = this.getDeltaMovement();
		boolean sand = this.onGround() && this.ground().is(BlockTags.SAND), storm = Fronts.stormAt(this.level(), this.blockPosition()) == Sky.SANDSTORM;
		LivingEntity driver = this.getControllingPassenger();
		double speed = v.horizontalDistance();
		if (driver != null) {
			float turn = driver.xxa > 0 ? -1 : driver.xxa < 0 ? 1 : 0;
			this.setYRot(this.getYRot() + turn * (float) (2.2 + Math.min(1.6, speed * 3)));
		}
		Vec3 front = Vec3.directionFromRotation(0, this.getYRot());
		double along = v.x * front.x + v.z * front.z;
		if (this.onGround()) {
			// Bergab treibt der Hang an, bergauf bremst er.
			double slope = Math.clamp(this.lastY - this.getY(), -0.6, 0.6);
			if (sand && Math.abs(along) > 0.02) along += slope * 0.05 * Math.signum(along);
			if (driver != null) {
				if (driver.zza > 0) along += sand ? storm ? 0.035 : 0.017 : 0.006;
				else if (driver.zza < 0) along -= along > 0.05 ? 0.03 : 0.006;
			}
			along *= sand ? 0.965 : 0.86;
		}
		along = Math.clamp(along, -0.15, storm ? STORM_TOP : TOP * (1 + Math.max(0, this.lastY - this.getY()) * 0.5));
		if (this.isInWater()) along *= 0.5;
		this.setDeltaMovement(front.x * along, v.y - GRAVITY, front.z * along);
	}

	private void animate() {
		this.oLean = this.lean;
		this.oSail = this.sail;
		double speed = Math.hypot(this.getX() - this.xo, this.getZ() - this.zo), rise = this.getY() - this.yo;
		float want = speed < 0.03 ? 0 : (float) Math.toDegrees(Math.atan2(rise, speed));
		this.lean = Mth.lerp(0.2F, this.lean, Math.clamp(want, -30, 30));
		this.sail = Mth.lerp(0.1F, this.sail, (float) Math.min(1, 0.15 + speed * 1.6));
		if (speed > 0.12 && this.ground().is(BlockTags.SAND)) {
			Vec3 back = Vec3.directionFromRotation(0, this.getYRot()).scale(-1.3);
			for (int i = 0; i < 2; i++) this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, this.ground()), this.getX() + back.x + this.random.nextGaussian() * 0.4, this.getY() + 0.1, this.getZ() + back.z + this.random.nextGaussian() * 0.4, back.x * 0.05, 0.1, back.z * 0.05);
			if (this.tickCount % 12 == 0) this.level().playLocalSound(this, CaravanSounds.SAILER_GLIDE, this.getSoundSource(), (float) Math.min(1, speed * 1.5), 0.8F + (float) speed * 0.4F);
		}
	}

	private void count(double step) {
		if (!(this.getControllingPassenger() instanceof ServerPlayer p)) {
			this.run = 0;
			return;
		}
		p.connection.resetFlyingTicks();
		this.resetFallDistance();
		p.resetFallDistance();
		this.still = step < 0.04 ? this.still + 1 : 0;
		if (this.still > 10) this.run = 0;
		else if (step < 5) this.run += step;
		if (this.run >= 500) CaravanAdvancements.award(p, "terror_of_the_dunes");
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		InteractionResult result = super.interact(player, hand, location);
		if (result != InteractionResult.PASS) return result;
		if (player.isSecondaryUseActive() || this.isVehicle() && this.getPassengers().size() >= 2) return InteractionResult.PASS;
		if (this.level().isClientSide()) return InteractionResult.SUCCESS;
		return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengers().size() < 2;
	}

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger();
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		boolean first = this.getPassengers().indexOf(passenger) <= 0;
		return new Vec3(0, 0.55, first ? this.getPassengers().size() > 1 ? 0.2 : -0.2 : -0.8).yRot(-this.getYRot() * Mth.DEG_TO_RAD);
	}

	@Override
	public void onPassengerTurned(Entity passenger) {
		passenger.setYBodyRot(this.getYRot());
	}

	@Override
	protected void positionRider(Entity passenger, MoveFunction move) {
		super.positionRider(passenger, move);
		// Beim Lenken dreht sich der Blick mit.
		float turned = this.getYRot() - this.yRotO;
		if (passenger instanceof Player && this.level().isClientSide()) {
			passenger.setYRot(passenger.getYRot() + turned);
			passenger.setYHeadRot(passenger.getYHeadRot() + turned);
		}
		passenger.setYBodyRot(this.getYRot());
	}

	@Override
	protected net.minecraft.world.entity.InterpolationHandler createInterpolationHandler() {
		return net.minecraft.world.entity.LinearInterpolationHandler.create(this, 3);
	}

	@Override
	public float maxUpStep() {
		return 1.0F;
	}

	@Override
	public boolean isPickable() {
		return !this.isRemoved();
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	protected Item getDropItem() {
		return CaravanItems.SAND_SAILER;
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(this.getDropItem());
	}

	@Override
	protected MovementEmission getMovementEmission() {
		return MovementEmission.EVENTS;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {}
}

package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Libelle: schießt tagsüber in geraden Stößen durch ihr Revier, am liebsten über Wasser, und steht dazwischen still
 * in der Luft. Landet zum Ausruhen auf Blättern und am Boden, schläft nachts dort und weicht aus, wenn man ihr zu nahe kommt.
 */
public class Dragonfly extends PathfinderMob {
	private static final EntityDataAccessor<Boolean> PERCHED = SynchedEntityData.defineId(Dragonfly.class, EntityDataSerializers.BOOLEAN);
	private static final int TERRITORY = 24;

	private @Nullable Vec3 target;
	private @Nullable Vec3 home;
	/** Das Ziel ist ein Landeplatz. */
	private boolean landing;
	private boolean fleeing;
	private int hover;
	private int perchTicks;
	private int flightTicks;

	public Dragonfly(EntityType<? extends Dragonfly> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 2.0).add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.FLYING_SPEED, 0.4);
	}

	public static boolean checkDragonflySpawnRules(EntityType<? extends Dragonfly> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, net.minecraft.util.RandomSource random) {
		return reason != EntitySpawnReason.NATURAL || (level instanceof ServerLevel server && server.isBrightOutside() && level.canSeeSky(pos));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(PERCHED, false);
	}

	public boolean isPerched() {
		return this.entityData.get(PERCHED);
	}

	/** Reisegeschwindigkeit in Blöcken je Tick. */
	protected double cruiseSpeed() {
		return 0.32;
	}

	/** Wie weit ein Stoß höchstens geht. */
	protected int dashRange() {
		return 7;
	}

	/** Wie hoch sie über dem Boden fliegt. */
	protected double maxHeight() {
		return 2.5;
	}

	/** Beute, der sie gerade nachjagt. Die kleine Moorlibelle jagt nichts. */
	protected @Nullable LivingEntity findPrey(ServerLevel level) {
		return null;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.home == null) this.home = this.position();
		if (this.isInWater()) {
			// Aus dem Wasser zuerst nach oben: von unten ist jedes Ziel hinter der Wasseroberfläche versperrt.
			this.takeOff();
			this.hover = 0;
			this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 0.0, 0.6).add(0.0, 0.2, 0.0));
			return;
		}
		Player near = level.getNearestPlayer(this, 5.0);
		// Schleichen lässt sie sitzen. Wer rennt, scheucht sie schon aus fünf Blöcken auf.
		boolean scared = near != null && !near.isSpectator() && !near.isShiftKeyDown() && (near.isSprinting() || this.distanceToSqr(near) < 6.25);
		if (scared && !this.fleeing) this.flee(near.position());

		if (this.isPerched()) {
			this.setDeltaMovement(Vec3.ZERO);
			boolean support = !level.getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.1, this.getZ())).isAir();
			if (support && (level.isDarkOutside() || this.perchTicks-- > 0)) return;
			this.takeOff();
		}

		LivingEntity prey = this.fleeing ? null : this.findPrey(level);
		if (prey != null) {
			this.landing = false;
			this.hover = 0;
			this.target = prey.getBoundingBox().getCenter();
			this.flightTicks = 0;
			if (this.getBoundingBox().inflate(0.4).intersects(prey.getBoundingBox())) {
				this.doHurtTarget(level, prey);
				this.target = null;
				this.hover = 15;
			}
		}

		if (this.target == null) {
			if (this.hover-- > 0) {
				// Auf der Stelle stehen, dabei leicht wippen.
				this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(0.0, Mth.sin(this.tickCount * 0.3F) * 0.006, 0.0));
				return;
			}
			this.chooseTarget(level);
			if (this.target == null) {
				this.hover = 10;
				return;
			}
		}
		this.steer();
	}

	private void steer() {
		Vec3 to = this.target.subtract(this.position());
		double distance = to.length();
		if (distance < (this.landing ? 0.2 : 0.5)) {
			if (this.landing) {
				this.setPos(this.target);
				this.setDeltaMovement(Vec3.ZERO);
				this.entityData.set(PERCHED, true);
				this.perchTicks = 100 + this.random.nextInt(200);
			} else {
				this.hover = this.fleeing ? 0 : 8 + this.random.nextInt(35);
			}
			this.target = null;
			this.fleeing = false;
			return;
		}
		// Hängen geblieben oder zu lange unterwegs: neues Ziel statt gegen den Stamm zu drücken.
		if (this.flightTicks++ > 60 || this.flightTicks > 5 && (this.horizontalCollision || this.verticalCollision && !this.landing)) {
			this.target = null;
			this.fleeing = false;
			this.hover = 3;
			return;
		}
		double speed = this.cruiseSpeed() * (this.fleeing ? 1.7 : 1.0);
		Vec3 wanted = to.scale(Math.min(speed, distance * 0.3) / distance);
		// Weich anziehen und bremsen, damit Kurven rund werden.
		this.setDeltaMovement(this.getDeltaMovement().lerp(wanted, 0.35));
		if (to.horizontalDistanceSqr() > 0.05) {
			float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0F;
			this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 25.0F));
			this.yBodyRot = this.getYRot();
			this.yHeadRot = this.getYRot();
		}
	}

	private void chooseTarget(ServerLevel level) {
		this.flightTicks = 0;
		this.landing = level.isDarkOutside() || this.random.nextInt(6) == 0;
		Vec3 best = null;
		double bestScore = Double.NEGATIVE_INFINITY;
		for (int i = 0; i < 8; i++) {
			double angle = this.random.nextDouble() * Math.PI * 2, reach = 2 + this.random.nextDouble() * this.dashRange();
			double x = this.getX() + Math.cos(angle) * reach, z = this.getZ() + Math.sin(angle) * reach;
			int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
			BlockPos below = new BlockPos(Mth.floor(x), ground - 1, Mth.floor(z));
			boolean water = !level.getFluidState(below).isEmpty();
			if (this.landing && water) continue;
			Vec3 spot = new Vec3(x, this.landing ? ground : ground + 0.7 + this.random.nextDouble() * (this.maxHeight() - 0.7), z);
			if (!this.isClear(level, spot)) continue;
			double score = this.random.nextDouble() + (water ? 1.0 : 0.0) - Math.max(0.0, spot.distanceTo(this.home) - TERRITORY);
			if (score > bestScore) {
				bestScore = score;
				best = spot;
			}
		}
		this.target = best;
	}

	/** Seitlich weg von der Gefahr und etwas nach oben. */
	private void flee(Vec3 danger) {
		Vec3 away = this.position().subtract(danger).multiply(1.0, 0.0, 1.0);
		if (away.lengthSqr() < 0.01) away = new Vec3(1.0, 0.0, 0.0);
		for (int i = 0; i < 8; i++) {
			Vec3 spot = this.position().add(away.normalize().yRot((this.random.nextFloat() - 0.5F) * 2.4F).scale(5.0 + this.random.nextInt(4)))
				.add(0.0, 0.5 + this.random.nextDouble() * 2.0, 0.0);
			if (!this.isClear((ServerLevel) this.level(), spot)) continue;
			this.takeOff();
			this.target = spot;
			this.fleeing = true;
			this.landing = false;
			this.flightTicks = 0;
			this.hover = 0;
			return;
		}
	}

	private void takeOff() {
		this.entityData.set(PERCHED, false);
		this.landing = false;
		this.target = null;
	}

	private boolean isClear(ServerLevel level, Vec3 spot) {
		if (!level.isLoaded(BlockPos.containing(spot)) || !level.noCollision(this, this.getBoundingBox().move(spot.subtract(this.position())).deflate(0.05))) return false;
		Vec3 up = new Vec3(0.0, this.getBbHeight() / 2, 0.0);
		return level.clip(new ClipContext(this.position().add(up), spot.add(up), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this)).getType() == HitResult.Type.MISS;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && this.isAlive() && source.getSourcePosition() != null) this.flee(source.getSourcePosition());
		return hurt;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isPerched() ? null : ModSounds.DRAGONFLY_BUZZ;
	}

	@Override
	protected float getSoundVolume() {
		return 0.3F;
	}
}

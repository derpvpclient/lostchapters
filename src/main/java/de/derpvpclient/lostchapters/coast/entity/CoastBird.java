package de.derpvpclient.lostchapters.coast.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Gemeinsame Flug-Logik der Küstenvögel. Am Boden laufen sie wie ein Huhn. Ab und zu, oder wenn man sie erschreckt, heben sie ab,
 * kreisen ein paar Runden in der Luft (Flügelschlag beim Steigen, Gleiten beim Sinken) und landen dann wieder auf festem Boden.
 */
public abstract class CoastBird extends Animal {
	public float flap;
	public float oFlap;
	public float flapSpeed;
	public float oFlapSpeed;
	private float flapping = 1.0F;
	private final MoveControl walkControl;
	private final FlyingMoveControl<CoastBird> flyControl;

	protected CoastBird(EntityType<? extends CoastBird> type, Level level) {
		super(type, level);
		this.walkControl = this.moveControl;
		this.flyControl = new FlyingMoveControl<>(this, 20, false);
	}

	/** Wie die Art fliegt: Höhe über dem Boden, Kreisradius, wie oft sie von selbst abhebt (1 in n Ticks), ob sie vor Spielern auffliegt. */
	protected record Flight(int minHeight, int maxHeight, float radius, int takeOffChance, double shyDistance) {}

	protected abstract Flight flight();

	/** Hängt Abheben, Kreisen und Landen an; priority vor Panik, damit erschreckte Vögel davonfliegen statt zu rennen. */
	protected void addFlightGoals(int priority) {
		this.goalSelector.addGoal(priority, new SoarGoal());
		this.goalSelector.addGoal(priority, new LandGoal());
	}

	public boolean isFlying() {
		return this.moveControl == this.flyControl;
	}

	private void setFlying(boolean flying) {
		this.moveControl = flying ? this.flyControl : this.walkControl;
		if (!flying) this.setNoGravity(false);
		this.getNavigation().stop();
	}

	@Override
	protected float getFlyingSpeed() {
		return this.isFlying() ? this.getSpeed() * 0.1F : super.getFlyingSpeed();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		this.flapSpeed = Math.clamp(this.flapSpeed + (this.onGround() || this.isInWater() ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
		Vec3 movement = this.getDeltaMovement();
		// Beim Steigen schlagen die Flügel, beim Geradeausflug und Sinken gleitet der Vogel.
		if (!this.onGround() && (movement.y > 0.02 || !this.isFlying() && this.flapping < 1.0F)) this.flapping = 1.0F;
		this.flapping *= 0.9F;
		if (!this.onGround() && movement.y < 0.0) this.setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
		this.flap += this.flapping * 2.0F;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	private int groundY(double x, double z) {
		return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
	}

	/** Kreist in der Luft. Erschreckt (verletzt oder ein Spieler zu nah) fliegt er dabei vom Störenfried weg. */
	private class SoarGoal extends Goal {
		private Vec3 center = Vec3.ZERO;
		private @Nullable Vec3 away;
		private double angle;
		private double altitude;
		private int ticks;
		private int duration;

		SoarGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		private @Nullable Vec3 threat() {
			LivingEntity attacker = CoastBird.this.getLastHurtByMob();
			if (attacker != null && CoastBird.this.tickCount - CoastBird.this.getLastHurtByMobTimestamp() < 100) return attacker.position();
			double shy = CoastBird.this.flight().shyDistance();
			if (shy <= 0) return null;
			Player p = CoastBird.this.level().getNearestPlayer(CoastBird.this, shy);
			return p != null && !p.isCrouching() && !p.isSpectator() && !p.isCreative() ? p.position() : null;
		}

		@Override
		public boolean canUse() {
			if (CoastBird.this.isBaby() || CoastBird.this.isLeashed() || CoastBird.this.isPassenger() || CoastBird.this.isInWater()) return false;
			Vec3 threat = this.threat();
			if (threat != null) {
				this.away = CoastBird.this.position().subtract(threat).multiply(1, 0, 1).normalize();
				return true;
			}
			this.away = null;
			return CoastBird.this.getRandom().nextInt(CoastBird.this.flight().takeOffChance()) == 0;
		}

		@Override
		public void start() {
			Flight f = CoastBird.this.flight();
			CoastBird.this.setFlying(true);
			this.ticks = 0;
			this.duration = this.away != null ? 160 : 200 + CoastBird.this.getRandom().nextInt(400);
			this.angle = CoastBird.this.getRandom().nextDouble() * Math.PI * 2;
			this.center = CoastBird.this.position().add(Math.cos(this.angle + Math.PI) * f.radius(), 0, Math.sin(this.angle + Math.PI) * f.radius());
			this.altitude = f.minHeight() + CoastBird.this.getRandom().nextInt(f.maxHeight() - f.minHeight() + 1);
			CoastBird.this.setDeltaMovement(CoastBird.this.getDeltaMovement().add(0, 0.4, 0));
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks < this.duration && !CoastBird.this.isInWater();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			this.ticks++;
			Flight f = CoastBird.this.flight();
			// Auf der Flucht wandert der Kreismittelpunkt vom Störenfried weg.
			if (this.away != null) this.center = this.center.add(this.away.scale(0.25));
			this.angle += 0.35 / f.radius();
			double x = this.center.x + Math.cos(this.angle) * f.radius(), z = this.center.z + Math.sin(this.angle) * f.radius();
			double y = this.groundBelow(x, z) + this.altitude + Math.sin(this.ticks / 25.0) * 1.5;
			CoastBird.this.getMoveControl().setWantedPosition(x, y, z, 1.0);
		}

		private int groundBelow(double x, double z) {
			// Über dem Meer zählt der Meeresspiegel, sonst taucht der Vogel ins Wasser.
			return Math.max(CoastBird.this.groundY(x, z), CoastBird.this.level().getSeaLevel());
		}
	}

	/** Nach dem Kreisen: sucht festen Boden in der Nähe und gleitet hinunter. */
	private class LandGoal extends Goal {
		private @Nullable BlockPos spot;
		private int ticks;

		LandGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return CoastBird.this.isFlying();
		}

		@Override
		public void start() {
			this.ticks = 0;
			this.spot = null;
			for (int i = 0; i < 12 && this.spot == null; i++) {
				double x = CoastBird.this.getX() + CoastBird.this.getRandom().nextInt(25) - 12, z = CoastBird.this.getZ() + CoastBird.this.getRandom().nextInt(25) - 12;
				BlockPos top = BlockPos.containing(x, CoastBird.this.groundY(x, z), z);
				if (CoastBird.this.level().getFluidState(top.below()).isEmpty() && CoastBird.this.level().getBlockState(top.below()).isSolid()) this.spot = top;
			}
		}

		@Override
		public boolean canContinueToUse() {
			return CoastBird.this.isFlying() && this.ticks < 400;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			this.ticks++;
			if (CoastBird.this.onGround() && this.ticks > 5 || CoastBird.this.isInWater()) {
				CoastBird.this.setFlying(false);
				return;
			}
			if (this.spot == null) {
				// Kein Landeplatz gefunden: Flügel anlegen und hinuntergleiten.
				CoastBird.this.setFlying(false);
				return;
			}
			Vec3 target = Vec3.atBottomCenterOf(this.spot);
			double flat = Math.hypot(target.x - CoastBird.this.getX(), target.z - CoastBird.this.getZ());
			// Erst anfliegen, dann im flachen Winkel absinken.
			double y = target.y + Math.min(flat * 0.5, CoastBird.this.getY() - target.y);
			CoastBird.this.getMoveControl().setWantedPosition(target.x, y, target.z, flat < 3 ? 0.6 : 1.0);
		}

		@Override
		public void stop() {
			if (CoastBird.this.isFlying()) CoastBird.this.setFlying(false);
		}
	}
}

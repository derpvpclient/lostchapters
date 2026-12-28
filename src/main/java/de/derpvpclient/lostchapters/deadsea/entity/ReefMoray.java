package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Riffmuräne: lauert fest in ihrem Loch. Erst glühen die Augen auf, einen Augenblick später schnappt sie zu. Wer rechtzeitig weggeht, dem passiert nichts. */
public class ReefMoray extends Monster {
	private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ReefMoray.class, EntityDataSerializers.INT);
	private static final int HIDDEN = 0, WARNING = 1, SNAPPING = 2, OUT = 3;
	private static final double REACH = 3.6;
	private int time;
	/** Für die Bewegung (nur Client): wie weit sie heraus ist, und der Schnapper. */
	public float out, oOut, snap, oSnap;

	public ReefMoray(EntityType<? extends ReefMoray> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(STATE, HIDDEN);
	}

	private int state() {
		return this.entityData.get(STATE);
	}

	public boolean isHidden() {
		return this.state() == HIDDEN;
	}

	public boolean eyesGlow() {
		return this.state() == WARNING || this.state() == SNAPPING;
	}

	private void set(int state) {
		this.entityData.set(STATE, state);
		this.time = 0;
	}

	private @Nullable Player prey(ServerLevel level, double range) {
		return level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), range, e -> e instanceof Player p && !p.isCreative() && !p.isSpectator() && Math.abs(p.getY() - this.getY()) < 3);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.time++;
		Player near = this.prey(level, REACH);
		if (near != null && this.state() != SNAPPING) {
			float yaw = (float) Math.toDegrees(Math.atan2(this.getX() - near.getX(), near.getZ() - this.getZ()));
			this.setYRot(yaw);
			this.yBodyRot = this.yHeadRot = yaw;
		}
		switch (this.state()) {
			case HIDDEN -> {
				if (near != null && this.time > 20) {
					this.set(WARNING);
					this.playSound(DeadSeaSounds.MORAY_WARN, 1.0F, this.getVoicePitch());
				}
			}
			case WARNING -> {
				if (this.time >= 16) {
					this.set(SNAPPING);
					this.playSound(DeadSeaSounds.MORAY_SNAP, 1.0F, this.getVoicePitch());
				}
			}
			case SNAPPING -> {
				if (this.time == 4) {
					// Trifft nur, was noch vor dem Maul steht.
					Vec3 look = Vec3.directionFromRotation(0, this.getYRot());
					for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(REACH - 0.6, 1, REACH - 0.6), e -> e != this && !(e instanceof ReefMoray) && e.isAlive())) {
						Vec3 way = e.position().subtract(this.position()).multiply(1, 0, 1);
						if (way.length() > REACH || way.normalize().dot(look) < 0.6) continue;
						this.doHurtTarget(level, e);
					}
				}
				if (this.time > 12) this.set(OUT);
			}
			default -> {
				// Nach dem Schnapper bleibt sie kurz draußen: die beste Zeit zurückzuschlagen.
				if (this.time > 45) this.set(near != null ? WARNING : HIDDEN);
			}
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oOut = this.out;
			this.oSnap = this.snap;
			float to = this.isHidden() ? 0.0F : this.state() == WARNING ? 0.35F : 1.0F;
			this.out += Math.clamp(to - this.out, -0.06F, 0.25F);
			this.snap = Math.clamp(this.snap + (this.state() == SNAPPING ? 0.3F : -0.15F), 0.0F, 1.0F);
		}
	}

	/** Im Loch schützt sie der Fels. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return super.hurtServer(level, source, this.isHidden() && source.getEntity() != null ? amount * 0.5F : amount);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void push(double x, double y, double z) {
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return DeadSeaSounds.MORAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return DeadSeaSounds.MORAY_DEATH;
	}
}

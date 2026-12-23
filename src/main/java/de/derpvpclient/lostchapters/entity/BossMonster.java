package de.derpvpclient.lostchapters.entity;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Gemeinsamer Ablauf der Bosse: Angriff wählen, mit eigener Haltung ankündigen, zuschlagen, Pause.
 * Die Richtung steht schon beim Ausholen fest, darum kann man jedem Angriff ausweichen.
 */
public abstract class BossMonster extends Monster {
	/** Ab hier liegen die Ereignisse „neue Haltung“, weit weg von den Nummern des Spiels. */
	private static final int POSE_EVENT = 100;

	protected int attackCooldown = 40;
	private int attackDelay;
	private int attack = -1;
	private int lastAttack = -1;
	/** Ziel und Richtung (waagerecht, Länge 1) beim Ausholen. */
	protected Vec3 aimPos = Vec3.ZERO;
	protected Vec3 aimDir = new Vec3(0, 0, 1);
	/** Für die Animation auf dem Client. */
	public BossPose bossPose = BossPose.NONE;
	public int poseTicks;

	protected BossMonster(EntityType<? extends BossMonster> type, Level level) {
		super(type, level);
	}

	/** Angriffe, die gerade passen. */
	protected abstract List<Integer> attackOptions(LivingEntity target, float distance);

	/** Kündigt den Angriff an (Geräusch) und nennt seine Haltung. */
	protected abstract BossPose prepareAttack(ServerLevel level, int attack);

	protected abstract void fireAttack(ServerLevel level, int attack, @Nullable LivingEntity target);

	/** Pause zwischen zwei Angriffen. */
	protected abstract int attackPause();

	/** Läuft gerade noch ein Angriff, der länger dauert (Sprung, Ansturm)? */
	protected boolean isActing() {
		return false;
	}

	protected void tickAttacks(ServerLevel level) {
		LivingEntity target = this.getTarget();
		if (this.attackDelay > 0) {
			this.holdStill();
			if (--this.attackDelay == 0) {
				int a = this.attack;
				this.attack = -1;
				this.fireAttack(level, a, target);
			}
			return;
		}
		if (this.isActing() || target == null || !target.isAlive() || --this.attackCooldown > 0) return;
		float distance = this.distanceTo(target);
		if (distance > 24.0F) return;
		List<Integer> options = new java.util.ArrayList<>(this.attackOptions(target, distance));
		if (options.size() > 1) options.remove((Integer) this.lastAttack);
		if (options.isEmpty()) return;
		this.startAttack(level, options.get(this.random.nextInt(options.size())), target);
	}

	/** Beginnt einen bestimmten Angriff; der Spieltest ruft das direkt auf. */
	public void startAttack(ServerLevel level, int attack, LivingEntity target) {
		this.attack = attack;
		this.lastAttack = attack;
		this.attackCooldown = this.attackPause();
		this.aimPos = target.position();
		Vec3 flat = new Vec3(target.getX() - this.getX(), 0, target.getZ() - this.getZ());
		if (flat.lengthSqr() > 0.01) this.aimDir = flat.normalize();
		BossPose pose = this.prepareAttack(level, attack);
		this.attackDelay = pose.windup;
		this.strike(level, pose);
	}

	protected void strike(ServerLevel level, BossPose pose) {
		level.broadcastEntityEvent(this, (byte) (POSE_EVENT + pose.ordinal()));
	}

	/** Stehen bleiben und in die gewählte Richtung schauen. */
	protected void holdStill() {
		this.getNavigation().stop();
		float yaw = aimYaw(this.aimDir);
		this.setYRot(yaw);
		this.setYBodyRot(yaw);
		this.setYHeadRot(yaw);
	}

	protected static float aimYaw(Vec3 dir) {
		return (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
	}

	/** Reihe aus Wurzeln oder Glutsäulen, die nacheinander von ihm weg aus dem Boden brechen. */
	protected void line(ServerLevel level, BossHazard.Kind kind, float angle, int count, int delay) {
		Vec3 dir = this.aimDir.yRot(angle);
		for (int i = 0; i < count; i++) {
			Vec3 at = BossHazard.ground(level, this.position().add(dir.scale(2.2 + i * 1.3)));
			if (at != null) BossHazard.spawn(level, kind, this, at, this.random.nextFloat() * 360.0F, delay + i * 2);
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		// Beim Ausholen und während eines Angriffs gibt es keinen normalen Schlag dazu.
		return this.attackDelay <= 0 && !this.isActing() && super.doHurtTarget(level, target);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.bossPose != BossPose.NONE && ++this.poseTicks >= this.bossPose.length) this.bossPose = BossPose.NONE;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id >= POSE_EVENT && id < POSE_EVENT + BossPose.values().length) {
			this.bossPose = BossPose.values()[id - POSE_EVENT];
			this.poseTicks = 0;
		} else super.handleEntityEvent(id);
	}
}

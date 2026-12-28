package de.derpvpclient.lostchapters.silkwood.queen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Nachtfalter, die der Königin helfen. Brennt in der Nähe ein Licht, vergessen sie den Kampf und umkreisen es. */
public class NightMoth extends Monster {
	private @Nullable NightQueen queen;
	private @Nullable BlockPos light;
	private boolean serves;
	private int pause, alone;

	public NightMoth(EntityType<? extends NightMoth> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.xpReward = 2;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FLYING_SPEED, 0.4).add(Attributes.FOLLOW_RANGE, 32.0);
	}

	void serve(NightQueen queen) {
		this.queen = queen;
		this.serves = true;
	}

	/** Mit der Königin vergehen auch ihre Falter. */
	void fade(ServerLevel level) {
		level.sendParticles(NightQueen.GOLD_DUST, this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.3, 0.2, 0.3, 0);
		this.discard();
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.serves && (this.queen == null || !this.queen.isAlive()) && this.tickCount % 20 == 0) {
			this.queen = level.getEntitiesOfClass(NightQueen.class, this.getBoundingBox().inflate(48), e -> e.isAlive()).stream().findFirst().orElse(null);
			if (this.queen == null && ++this.alone > 3) this.fade(level);
		}
		if (this.pause > 0) this.pause--;
		if (this.tickCount % 20 == 0) this.light = this.findLight(level);
		Player prey = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 28, e -> e instanceof Player p && NightQueen.valid(p));
		double t = this.tickCount * 0.17 + this.getId();
		Vec3 to;
		if (this.light != null) to = Vec3.atCenterOf(this.light).add(Math.cos(t) * 1.7, Math.sin(t * 1.7) * 0.8, Math.sin(t) * 1.7);
		else if (prey == null) to = this.queen == null ? this.position().add(Math.cos(t), Math.sin(t * 1.3) * 0.4, Math.sin(t)) : this.queen.position().add(Math.cos(t) * 4, 2, Math.sin(t) * 4);
		else if (this.pause > 0) to = prey.getEyePosition().add(Math.cos(t * 0.6) * 4, 2 + Math.sin(t) * 0.6, Math.sin(t * 0.6) * 4);
		else to = prey.getEyePosition().add(0, -0.4, 0);
		Vec3 way = to.subtract(this.position());
		// Falter taumeln beim Fliegen.
		Vec3 want = way.length() < 0.1 ? Vec3.ZERO : way.normalize().scale(this.pause > 0 || this.light != null ? 0.22 : 0.3).add(0, Math.sin(this.tickCount * 0.6 + this.getId()) * 0.08, 0);
		this.setDeltaMovement(this.getDeltaMovement().lerp(want, 0.2));
		if (way.horizontalDistanceSqr() > 0.01) this.setYRot(net.minecraft.util.Mth.approachDegrees(this.getYRot(), (float) Math.toDegrees(Math.atan2(-this.getDeltaMovement().x, this.getDeltaMovement().z)), 20));
		this.setYBodyRot(this.getYRot());
		this.setYHeadRot(this.getYRot());
		if (this.light != null || prey == null || this.pause > 0 || !this.getBoundingBox().inflate(0.35).intersects(prey.getBoundingBox())) return;
		this.doHurtTarget(level, prey);
		this.pause = 50;
	}

	private @Nullable BlockPos findLight(ServerLevel level) {
		if (this.queen == null) return null;
		return this.queen.ring().stream().filter(p -> level.getBlockState(p).is(QueenBlocks.RING_LANTERN) && level.getBlockState(p).getValue(RingLanternBlock.LIT) && p.distToCenterSqr(this.position()) < 18 * 18)
			.min(java.util.Comparator.comparingDouble(p -> p.distToCenterSqr(this.position()))).orElse(null);
	}

	/** Fliegt frei, ohne Schwerkraft und Reibung am Boden. */
	@Override
	public void travel(Vec3 input) {
		this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return QueenSounds.MOTH_FLUTTER;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return QueenSounds.MOTH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return QueenSounds.MOTH_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Serves", this.serves);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.serves = input.getBooleanOr("Serves", false);
	}
}

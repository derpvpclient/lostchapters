package de.derpvpclient.lostchapters.coast.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Gemeinsame Flatter-Logik der Küstenvögel (wie beim Huhn): Flügel schlagen beim Fallen, kein Fallschaden. */
public abstract class CoastBird extends Animal {
	public float flap;
	public float oFlap;
	public float flapSpeed;
	public float oFlapSpeed;
	private float flapping = 1.0F;

	protected CoastBird(EntityType<? extends CoastBird> type, Level level) {
		super(type, level);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		this.flapSpeed = Math.clamp(this.flapSpeed + (this.onGround() || this.isInWater() ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
		if (!this.onGround() && this.flapping < 1.0F) this.flapping = 1.0F;
		this.flapping *= 0.9F;
		Vec3 movement = this.getDeltaMovement();
		if (!this.onGround() && movement.y < 0.0) this.setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
		this.flap += this.flapping * 2.0F;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}
}

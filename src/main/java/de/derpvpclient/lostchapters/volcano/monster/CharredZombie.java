package de.derpvpclient.lostchapters.volcano.monster;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;

/** Verkohlter Zombie: ein Abenteurer, den der Vulkan erwischt hat. Feuerfest, glimmt noch und setzt in Brand, wen er schlägt. */
public class CharredZombie extends Zombie {
	public CharredZombie(EntityType<? extends CharredZombie> type, Level level) {
		super(type, level);
	}

	@Override
	public void setBaby(boolean baby) {
		// Keine Babys: das Babymodell hat einen anderen Texturaufbau.
	}

	@Override
	protected boolean isSunSensitive() {
		return false;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) target.igniteForSeconds(4.0F);
		return hit;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.random.nextInt(6) == 0)
			this.level().addParticle(ParticleTypes.SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.02, 0.0);
	}
}

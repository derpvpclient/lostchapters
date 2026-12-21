package de.derpvpclient.lostchapters.volcano.monster;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Glutgerippe: Skelett aus glühender Schlacke. Schießt Brandpfeile. Fällt es zum ersten Mal, zerfällt es zu Asche
 * und setzt sich nach ein paar Sekunden mit halber Gesundheit wieder zusammen.
 */
public class EmberSkeleton extends Skeleton {
	private boolean reassembled;
	/** Ticks, die es noch als Aschehaufen daliegt. */
	private int ashTicks;

	public EmberSkeleton(EntityType<? extends EmberSkeleton> type, Level level) {
		super(type, level);
	}

	@Override
	protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
		AbstractArrow arrow = super.getArrow(projectile, power, weapon);
		arrow.igniteForSeconds(100.0F);
		return arrow;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.ashTicks > 0 && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		if (!this.reassembled && amount >= this.getHealth() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			// Erster Tod: zerfällt zu Asche statt zu sterben.
			this.reassembled = true;
			this.ashTicks = 60;
			this.setHealth(1.0F);
			this.setNoAi(true);
			this.setInvisible(true);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 30, 0.3, 0.6, 0.3, 0.02);
			level.playSound(null, this.blockPosition(), SoundEvents.SKELETON_DEATH, this.getSoundSource(), 1.0F, 0.6F);
			return true;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.ashTicks > 0 && this.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.2, this.getZ(), 6, 0.3, 0.1, 0.3, 0.0);
			if (--this.ashTicks == 0) {
				this.setHealth(this.getMaxHealth() / 2);
				this.setNoAi(false);
				this.setInvisible(false);
				level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
				level.playSound(null, this.blockPosition(), SoundEvents.SKELETON_AMBIENT, this.getSoundSource(), 1.0F, 0.5F);
			}
		} else if (this.level().isClientSide() && this.random.nextInt(8) == 0) {
			this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getRandomX(0.4), this.getRandomY(), this.getRandomZ(0.4), 0.0, 0.01, 0.0);
		}
	}
}

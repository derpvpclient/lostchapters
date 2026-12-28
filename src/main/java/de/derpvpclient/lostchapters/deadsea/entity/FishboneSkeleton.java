package de.derpvpclient.lostchapters.deadsea.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Grätenskelett: seine Pfeile bleiben wie Gräten im Boden stecken und stechen noch fünf Sekunden lang jeden, der hineintritt. */
public class FishboneSkeleton extends Skeleton {
	public FishboneSkeleton(EntityType<? extends FishboneSkeleton> type, Level level) {
		super(type, level);
	}

	@Override
	protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
		Arrow arrow = new Arrow(this.level(), this, projectile.copyWithCount(1), weapon) {
			private int stuck;

			@Override
			public void tick() {
				super.tick();
				if (!(this.level() instanceof ServerLevel level) || !this.isInGround() || ++this.stuck > 100) return;
				if (this.stuck % 4 == 0) level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.15, 0.05, 0.15, 0.0);
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.35, 0.2, 0.35), e -> !(e instanceof FishboneSkeleton) && e.isAlive()))
					if (e.hurtServer(level, this.damageSources().thorns(this), 2.0F)) this.stuck += 25;
			}
		};
		arrow.setBaseDamageFromMob(power);
		return arrow;
	}
}

package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.mixin.CreeperAccess;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Die Gewitter-Varianten von Zombie, Skelett, Creeper und Spinne. Jede hat genau eine eigene Idee. */
public final class StormMonsters {
	private StormMonsters() {}

	private static void sparks(Entity e, int chance) {
		if (e.level().isClientSide() && e.getRandom().nextInt(chance) == 0)
			e.level().addParticle(ParticleTypes.ELECTRIC_SPARK, e.getRandomX(0.5), e.getRandomY(), e.getRandomZ(0.5), 0, 0.02, 0);
	}

	/** Sturmzombie: vom Blitz getroffen und wieder aufgestanden. Sein Schlag lähmt für einen Augenblick. */
	public static class StormZombie extends Zombie {
		public StormZombie(EntityType<? extends StormZombie> type, Level level) {
			super(type, level);
		}

		@Override
		public void setBaby(boolean baby) {
			// Keine Babys: das Babymodell hat einen anderen Texturaufbau.
		}

		@Override
		public boolean doHurtTarget(ServerLevel level, Entity target) {
			boolean hit = super.doHurtTarget(level, target);
			if (hit && target instanceof LivingEntity e) {
				e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 4), this);
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY(0.6), e.getZ(), 12, 0.3, 0.4, 0.3, 0.1);
			}
			return hit;
		}

		@Override
		public void thunderHit(ServerLevel level, LightningBolt bolt) {
			this.heal(10.0F);
		}

		@Override
		public void aiStep() {
			super.aiStep();
			sparks(this, 14);
		}
	}

	/** Sturmskelett: wo sein Pfeil im Gewitter stecken bleibt, knistert es, und kurz darauf schlägt der Blitz ein. */
	public static class StormSkeleton extends Skeleton {
		public StormSkeleton(EntityType<? extends StormSkeleton> type, Level level) {
			super(type, level);
		}

		@Override
		protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
			Arrow arrow = new Arrow(this.level(), this, projectile.copyWithCount(1), weapon) {
				private boolean called;

				@Override
				protected void onHitBlock(BlockHitResult hit) {
					super.onHitBlock(hit);
					if (!this.called && this.level() instanceof ServerLevel level && this.random.nextInt(3) == 0 && StormWeather.isStormAt(level, this.blockPosition()) && level.canSeeSky(this.blockPosition().above())) {
						this.called = true;
						StormWeather.announce(level, this.blockPosition());
					}
				}
			};
			arrow.setBaseDamageFromMob(power);
			return arrow;
		}

		@Override
		public void thunderHit(ServerLevel level, LightningBolt bolt) {
			this.heal(10.0F);
		}

		@Override
		public void aiStep() {
			super.aiStep();
			sparks(this, 14);
		}
	}

	/** Sturmcreeper: im Gewitter kommt er schon geladen auf die Welt. */
	public static class StormCreeper extends Creeper {
		public StormCreeper(EntityType<? extends StormCreeper> type, Level level) {
			super(type, level);
		}

		@Override
		public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
			if (StormWeather.isStormAt(level.getLevel(), this.blockPosition())) this.setPowered();
			return super.finalizeSpawn(level, difficulty, reason, group);
		}

		private void setPowered() {
			this.entityData.set(CreeperAccess.lostchapters$powered(), true);
		}

		@Override
		public void thunderHit(ServerLevel level, LightningBolt bolt) {
			this.setPowered();
		}

		@Override
		public void aiStep() {
			super.aiStep();
			sparks(this, 10);
		}
	}

	/** Sturmspinne: springt im Zickzack wie ein Blitz auf ihr Ziel zu. */
	public static class StormSpider extends Spider {
		private int dash;

		public StormSpider(EntityType<? extends StormSpider> type, Level level) {
			super(type, level);
		}

		@Override
		protected void customServerAiStep(ServerLevel level) {
			super.customServerAiStep(level);
			LivingEntity target = this.getTarget();
			if (--this.dash > 0 || target == null || !this.onGround() || this.distanceToSqr(target) < 9 || this.distanceToSqr(target) > 144) return;
			this.dash = 14;
			var way = target.position().subtract(this.position()).normalize().yRot((this.tickCount / 14 % 2 == 0 ? 1 : -1) * 0.7F);
			this.setDeltaMovement(way.x * 0.7, 0.3, way.z * 0.7);
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.4, 0.1, 0.4, 0.05);
		}

		@Override
		public void thunderHit(ServerLevel level, LightningBolt bolt) {
			this.heal(10.0F);
		}

		@Override
		public void aiStep() {
			super.aiStep();
			sparks(this, 14);
		}
	}
}

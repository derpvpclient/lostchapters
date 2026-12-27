package de.derpvpclient.lostchapters.weather.entity;

import de.derpvpclient.lostchapters.weather.WeatherEntities;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Geworfenes Hagelkorn: wie ein Schneeball, macht aber einen halben Herzpunkt Schaden (gegen Lohen mehr). */
public class ThrownHailstone extends ThrowableItemProjectile {
	public ThrownHailstone(EntityType<? extends ThrownHailstone> type, Level level) {
		super(type, level);
	}

	public ThrownHailstone(Level level, LivingEntity owner, ItemStack stack) {
		super(WeatherEntities.HAILSTONE, owner, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return WeatherItems.HAILSTONE;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id != 3) {
			super.handleEntityEvent(id);
			return;
		}
		var shards = new ItemParticleOption(ParticleTypes.ITEM, WeatherItems.HAILSTONE);
		for (int i = 0; i < 8; i++) this.level().addParticle(shards, this.getX(), this.getY(), this.getZ(), this.random.nextGaussian() * 0.06, this.random.nextDouble() * 0.12, this.random.nextGaussian() * 0.06);
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		if (this.level() instanceof ServerLevel level) hit.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), hit.getEntity().is(net.minecraft.tags.EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES) ? 4.0F : 1.0F);
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (this.level().isClientSide()) return;
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), WeatherSounds.HAIL_HIT, SoundSource.NEUTRAL, 0.5F, 0.9F + this.random.nextFloat() * 0.3F);
		this.level().broadcastEntityEvent(this, (byte) 3);
		this.discard();
	}

	public static class HailstoneItem extends Item {
		public HailstoneItem(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
			if (level instanceof ServerLevel server) Projectile.spawnProjectileFromRotation(ThrownHailstone::new, server, stack, player, 0.0F, 1.5F, 1.0F);
			player.awardStat(Stats.ITEM_USED.get(this));
			stack.consume(1, player);
			return InteractionResult.SUCCESS;
		}
	}
}

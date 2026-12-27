package de.derpvpclient.lostchapters.weather.entity;

import de.derpvpclient.lostchapters.weather.Front;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherAdvancements;
import de.derpvpclient.lostchapters.weather.WeatherEntities;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import de.derpvpclient.lostchapters.weather.item.CloudRocketItem;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Fliegende Wolkenrakete. Stößt sie an eine Decke, fällt sie unverbraucht herunter. */
public class CloudRocket extends ThrowableItemProjectile {
	/** Flugzeit bis zum Platzen, sie ist dann gut fünfzig Blöcke hoch. */
	private static final int FLIGHT = 60;

	public CloudRocket(EntityType<? extends CloudRocket> type, Level level) {
		super(type, level);
	}

	public CloudRocket(Level level, @Nullable LivingEntity owner, Vec3 at, ItemStack stack) {
		super(WeatherEntities.CLOUD_ROCKET, at.x, at.y, at.z, level, stack);
		this.setOwner(owner);
		this.setDeltaMovement(0, 0.05, 0);
	}

	@Override
	protected Item getDefaultItem() {
		return WeatherItems.RAIN_ROCKET;
	}

	@Override
	protected double getDefaultGravity() {
		return 0;
	}

	@Override
	protected boolean canHitEntity(Entity target) {
		return false;
	}

	@Override
	public void tick() {
		// Wird immer schneller und trudelt dabei ein wenig.
		double wobble = 0.02 * Math.min(1, this.tickCount / 20.0);
		this.setDeltaMovement(Math.cos(this.tickCount * 0.5) * wobble, Math.min(1.3, 0.05 + this.tickCount * 0.03), Math.sin(this.tickCount * 0.5) * wobble);
		super.tick();
		if (this.level().isClientSide()) {
			for (int i = 0; i < 2; i++) this.level().addParticle(i == 0 ? ParticleTypes.FIREWORK : ParticleTypes.CLOUD, true, true, this.getX(), this.getY() - 0.3, this.getZ(), this.random.nextGaussian() * 0.03, -0.15, this.random.nextGaussian() * 0.03);
		} else if (this.tickCount >= FLIGHT) this.burst((ServerLevel) this.level());
	}

	private void burst(ServerLevel level) {
		Front front = this.getItem().getItem() instanceof CloudRocketItem rocket ? rocket.front : Front.RAIN;
		ParticleOptions drops = switch (front) {
			case RAIN -> ParticleTypes.FALLING_WATER;
			case COLD -> ParticleTypes.SNOWFLAKE;
			case STORM -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());
			case null -> ParticleTypes.WAX_OFF;
		};
		level.sendParticles(ParticleTypes.CLOUD, true, true, this.getX(), this.getY(), this.getZ(), 160, 2.5, 1, 2.5, 0.12);
		level.sendParticles(drops, true, true, this.getX(), this.getY(), this.getZ(), 120, 3, 1, 3, 0.1);
		level.playSound(null, this.getX(), this.getY(), this.getZ(), WeatherSounds.ROCKET_BURST, SoundSource.AMBIENT, 6.0F, 1.0F);
		if (front != null) Fronts.summon(level, front);
		else {
			Fronts.clear(level);
			if (this.getOwner() instanceof ServerPlayer player) WeatherAdvancements.award(player, "sponge_over_it");
		}
		this.discard();
	}

	@Override
	protected void onHit(HitResult hit) {
		if (!(this.level() instanceof ServerLevel level)) return;
		this.spawnAtLocation(level, this.getItem());
		this.discard();
	}
}

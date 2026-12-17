package de.derpvpclient.lostchapters.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sonnentau: kleine fleischfressende Pflanze mit glitzernden Tropfen. Piekst leicht, wenn man hindurchläuft,
 * und lockt nachts Glühwürmchen an (Partikel), die an ihr kleben bleiben.
 */
public class SundewBlock extends BogPlantBlock {
	public SundewBlock(Properties properties) {
		super(properties, 10.0, 5.0);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
		if (entity instanceof LivingEntity && level instanceof ServerLevel serverLevel && entity.tickCount % 30 == 0
			&& entity.getDeltaMovement().horizontalDistanceSqr() > 0.0001) {
			entity.hurtServer(serverLevel, level.damageSources().sweetBerryBush(), 0.5f);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(12) == 0) {
			level.addParticle(ParticleTypes.DRIPPING_HONEY, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.3, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0, 0);
		}
		if (level.isDarkOutside() && random.nextInt(30) == 0) {
			level.addParticle(ParticleTypes.FIREFLY, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 0, 0, 0);
		}
	}
}

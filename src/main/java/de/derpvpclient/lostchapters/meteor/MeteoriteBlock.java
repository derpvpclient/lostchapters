package de.derpvpclient.lostchapters.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Meteorit. Frisch eingeschlagen glüht er und verbrennt die Füße wie Magma, nach ein, zwei Minuten ist er abgekühlt.
 * Beim Abkühlen platzt hier und da die Kruste auf und zeigt, was im Brocken steckt.
 */
public class MeteoriteBlock extends Block {
	public static final BooleanProperty HOT = BooleanProperty.create("hot");

	public MeteoriteBlock(BlockBehaviour.Properties props) {
		super(props);
		this.registerDefaultState(this.stateDefinition.any().setValue(HOT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HOT);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
		if (state.getValue(HOT)) level.scheduleTick(pos, this, 1200 + level.getRandom().nextInt(1200));
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(HOT)) return;
		float f = random.nextFloat();
		level.setBlockAndUpdate(pos, f < 0.05F ? (state.is(Meteors.PURPLE_METEORITE) ? Meteors.PURPLE_STAR_METEORITE : Meteors.STAR_METEORITE).defaultBlockState() : f < 0.17F ? Meteors.IRON_METEORITE.defaultBlockState() : state.setValue(HOT, false));
		level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.4F);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.01);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (state.getValue(HOT) && !entity.isSteppingCarefully() && entity instanceof LivingEntity) entity.hurt(level.damageSources().hotFloor(), 1.0F);
		super.stepOn(level, pos, state, entity);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(HOT) && random.nextInt(3) == 0 && level.getBlockState(pos.above()).isAir())
			level.addParticle(ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0.04, 0);
	}
}

package de.derpvpclient.lostchapters.springs.block;

import de.derpvpclient.lostchapters.springs.SpringBlocks;
import de.derpvpclient.lostchapters.springs.SpringParticles;
import de.derpvpclient.lostchapters.springs.SpringSounds;
import de.derpvpclient.lostchapters.springs.Warmth;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Heißes Quellwasser: verhält sich wie eine Wasserquelle, dampft und heilt. Ohne Quellstein in der Nähe kühlt es zu gewöhnlichem Wasser ab. */
public class HotSpringWaterBlock extends Block implements BucketPickup {
	private static final int DELAY = 4;

	public HotSpringWaterBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return Fluids.WATER.getSource();
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
		if (!level.isClientSide() && entity instanceof LivingEntity living) Warmth.soak(living);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
		level.scheduleTick(pos, this, DELAY);
		level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos besidePos, BlockState beside, RandomSource random) {
		ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		if (!beside.is(this)) ticks.scheduleTick(pos, this, DELAY);
		return state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (HotSprings.isHeated(level, pos)) HotSprings.warmAround(level, pos);
		else level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (level.getBlockState(pos.below()).is(SpringBlocks.SPRING_STONE))
			level.addParticle(net.minecraft.core.particles.BubbleColumnUpParticleOptions.HALF_POP, pos.getX() + random.nextDouble(), pos.getY() + 0.1, pos.getZ() + random.nextDouble(), 0, 0.04, 0);
		if (!level.getBlockState(pos.above()).isAir()) return;
		if (random.nextInt(3) == 0) level.addParticle(SpringParticles.STEAM, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), 0, 0.018 + random.nextDouble() * 0.02, 0);
		if (random.nextInt(260) == 0) level.playLocalSound(pos, SpringSounds.SPRING_AMBIENT, SoundSource.BLOCKS, 0.35F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.2F, false);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public ItemStack pickupBlock(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
		return new ItemStack(Items.WATER_BUCKET);
	}

	@Override
	public Optional<SoundEvent> getPickupSound() {
		return Fluids.WATER.getPickupSound();
	}
}

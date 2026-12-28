package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.WaterFluid;

/**
 * Lauge: fast gesättigtes Salzwasser. Benimmt sich wie Wasser (schwimmen, löschen), verdampft aber nicht im Nether
 * und bildet keine neuen Quellen: jeder Eimer muss aus einem Becken geholt werden.
 */
public class BrineFluid extends WaterFluid {
	public BrineFluid() {
		super(Fluid.Properties.of().bucketItem(ResourceKey.create(Registries.ITEM, Ids.of("brine_bucket"))).soundEvent(SoundEvents.BUCKET_FILL)
			.dripParticle(ParticleTypes.DRIPPING_WATER).explosionResistance(100.0F).drag(0.8F).fogType(FogType.WATER).useCameraPositionForFogDetection()
			.fallDistanceMultiplier(0.0F).pathfindable());
	}

	@Override
	protected boolean canConvertToSource(ServerLevel level) {
		return false;
	}

	@Override
	public BlockState createLegacyBlock(FluidState state) {
		return DeadSeaBlocks.BRINE.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
	}

	/** Zäher als Wasser: fließt nicht so weit. */
	@Override
	public int getDropOff(LevelReader level) {
		return 2;
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return 8;
	}

	@Override
	public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
		return false;
	}
}

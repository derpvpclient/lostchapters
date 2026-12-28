package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.Ostrich;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Straußenei: schlüpft auf Sand, wenn es dort lange genug liegt. Wer es anfasst, bekommt es mit den Eltern zu tun. */
public class OstrichEggBlock extends Block {
	public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
	private static final VoxelShape SHAPE = Block.column(10.0, 0.0, 12.0);

	public OstrichEggBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HATCH);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.getBlockState(pos.below()).is(BlockTags.SAND) || random.nextInt(8) != 0) return;
		float pitch = 0.7F + random.nextFloat() * 0.2F;
		if (state.getValue(HATCH) < 2) {
			level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.8F, pitch);
			level.setBlock(pos, state.cycle(HATCH), Block.UPDATE_CLIENTS);
			return;
		}
		level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.8F, pitch);
		level.removeBlock(pos, false);
		Ostrich chick = CaravanEntities.OSTRICH.create(level, EntitySpawnReason.BREEDING);
		if (chick == null) return;
		chick.setBaby(true);
		chick.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
		level.addFreshEntity(chick);
	}

	/** Eltern in der Nähe gehen auf den los, der ihr Ei nimmt. */
	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
		if (!level.isClientSide() && !player.isCreative()) {
			for (Ostrich o : level.getEntitiesOfClass(Ostrich.class, new AABB(pos).inflate(16))) if (!o.isBaby()) o.setTarget(player);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}
}

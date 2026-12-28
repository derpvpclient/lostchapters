package de.derpvpclient.lostchapters.silkwood.block;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

/** Mondblüte: geht auf und leuchtet ein paar Sekunden, sobald ein Mondfalter sie berührt. */
public class MoonbloomBlock extends MoonPlantBlock {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final int GLOW = 160;

	public MoonbloomBlock(Properties properties) {
		super(properties, 8.0, 12.0);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	/** Über den Namen, weil der Falter in einem anderen Teil des Mods liegt. */
	private static boolean isMoth(Entity e) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).equals(Ids.of("moon_moth"));
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
		if (!level.isClientSide() && !state.getValue(LIT) && isMoth(entity)) light(state, level, pos);
	}

	public static void light(BlockState state, Level level, BlockPos pos) {
		level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
		level.scheduleTick(pos, state.getBlock(), GLOW);
		level.playSound(null, pos, SoundEvents.CHORUS_FLOWER_GROW, SoundSource.BLOCKS, 0.4F, 1.7F);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		if (level.getEntitiesOfClass(Entity.class, new AABB(pos), MoonbloomBlock::isMoth).isEmpty()) level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
		else level.scheduleTick(pos, this, GLOW / 2);
	}
}

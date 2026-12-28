package de.derpvpclient.lostchapters.silkwood.block;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.entity.SilkMobs;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Ausgesaugte Lampe: steht für einige Sekunden anstelle einer Lichtquelle, sieht aus wie sie, leuchtet aber nicht. Danach ist die echte wieder da. */
public class DrainedLampBlock extends BaseEntityBlock {
	/** Lichter, die der Lichtfresser in Ruhe lässt: Lichterkreis und Kokonlaterne. */
	public static final TagKey<Block> UNDRAINABLE = TagKey.create(Registries.BLOCK, Ids.of("undrainable_lights"));
	/** Nachbarn sollen nichts merken, sonst fielen Fackeln und Hebel an der Lampe ab. */
	private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

	public DrainedLampBlock(BlockBehaviour.Properties props) {
		super(props);
	}

	/** Nur gewöhnliche Lampen: keine Blöcke mit Inhalt (Leuchtfeuer, Lagerfeuer), kein Feuer, keine Lava, Portale, Pflanzen oder Signalgeber. */
	public static boolean canDrain(BlockGetter level, BlockPos pos, BlockState state) {
		Block b = state.getBlock();
		return state.getLightEmission() > 6 && !state.hasBlockEntity() && state.getFluidState().isEmpty() && !state.is(UNDRAINABLE) && !state.isSignalSource() && state.getDestroySpeed(level, pos) >= 0
			&& !(b instanceof BaseFireBlock || b instanceof Portal || b instanceof VegetationBlock || b instanceof BonemealableBlock);
	}

	public static boolean drain(ServerLevel level, BlockPos pos, int ticks) {
		BlockState original = level.getBlockState(pos);
		if (!canDrain(level, pos, original)) return false;
		level.setBlock(pos, SilkMobs.DRAINED_LAMP.defaultBlockState(), QUIET);
		if (!(level.getBlockEntity(pos) instanceof DrainedLampBlockEntity lamp)) return false;
		lamp.start(original, ticks);
		level.sendBlockUpdated(pos, lamp.getBlockState(), lamp.getBlockState(), Block.UPDATE_CLIENTS);
		return true;
	}

	static void restore(ServerLevel level, BlockPos pos, BlockState original) {
		if (original.canSurvive(level, pos)) level.setBlock(pos, original, QUIET);
		else {
			level.removeBlock(pos, false);
			Block.dropResources(original, level, pos);
		}
	}

	private static @Nullable BlockState original(BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(pos) instanceof DrainedLampBlockEntity lamp ? lamp.original() : null;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		BlockState o = original(level, pos);
		return o == null ? Shapes.block() : o.getShape(level, pos, context);
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		BlockState o = original(level, pos);
		return o == null ? Shapes.block() : o.getCollisionShape(level, pos, context);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof DrainedLampBlockEntity lamp && lamp.original() != null ? lamp.original().getDrops(params) : List.of();
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		BlockState o = original(level, pos);
		return o == null ? ItemStack.EMPTY : o.getCloneItemStack(level, pos, includeData);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DrainedLampBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, SilkMobs.DRAINED_LAMP_ENTITY, DrainedLampBlockEntity::tick);
	}
}

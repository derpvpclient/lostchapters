package de.derpvpclient.lostchapters.silkwood.queen;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mondsockel in der Mitte des Lichterkreises. Eine Kokonlaterne darauf ruft die Königin der Nacht; sie steht dort, solange die Königin da ist. */
public class MoonDaisBlock extends Block {
	public static final BooleanProperty AWAKE = BooleanProperty.create("awake");
	private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(2, 4, 2, 14, 12, 14), Block.box(0, 12, 0, 16, 16, 16));

	public MoonDaisBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AWAKE, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AWAKE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(QueenBlocks.COCOON_LANTERN.asItem())) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!(level instanceof ServerLevel server) || state.getValue(AWAKE)) return InteractionResult.SUCCESS;
		if (server.getDifficulty() == Difficulty.PEACEFUL) {
			player.sendOverlayMessage(Component.translatable("block.lostchapters.moon_dais.peaceful"));
			return InteractionResult.CONSUME;
		}
		if (NightQueen.summon(server, pos) == null) return InteractionResult.CONSUME;
		stack.consume(1, player);
		server.setBlockAndUpdate(pos, state.setValue(AWAKE, true));
		server.scheduleTick(pos, this, 40);
		server.playSound(null, pos, QueenSounds.DAIS_CALL, SoundSource.BLOCKS, 3.0F, 1.0F);
		server.sendParticles(NightQueen.PALE_DUST, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 40, 0.4, 0.8, 0.4, 0.02);
		return InteractionResult.SUCCESS;
	}

	static void sleep(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.is(QueenBlocks.MOON_DAIS)) level.setBlockAndUpdate(pos, state.setValue(AWAKE, false));
	}

	/** Schaut ab und zu nach, ob die Königin noch da ist. */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(AWAKE)) return;
		if (level.getEntitiesOfClass(NightQueen.class, new AABB(pos).inflate(64), e -> e.isAlive() && pos.equals(e.home())).isEmpty()) sleep(level, pos);
		else level.scheduleTick(pos, this, 40);
	}
}

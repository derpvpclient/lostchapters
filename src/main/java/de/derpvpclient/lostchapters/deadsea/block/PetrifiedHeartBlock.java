package de.derpvpclient.lostchapters.deadsea.block;

import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import de.derpvpclient.lostchapters.deadsea.entity.Leviathan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Versteinertes Herz im großen Gerippe. Ein Salzherz bringt es wieder zum Schlagen und ruft den Leviathan. Es schlägt, solange er lebt. */
public class PetrifiedHeartBlock extends Block {
	public static final BooleanProperty BEATING = BooleanProperty.create("beating");
	private static final int BEAT = 28;

	public PetrifiedHeartBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(BEATING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BEATING);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(DeadSeaItems.SALT_HEART) || state.getValue(BEATING)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		if (server.getDifficulty() == Difficulty.PEACEFUL) {
			player.sendOverlayMessage(Component.translatable("block.lostchapters.petrified_heart.peaceful"));
			return InteractionResult.CONSUME;
		}
		if (Leviathan.summon(server, pos) == null) return InteractionResult.CONSUME;
		stack.consume(1, player);
		server.setBlockAndUpdate(pos, state.setValue(BEATING, true));
		server.scheduleTick(pos, this, BEAT);
		beat(server, pos);
		return InteractionResult.SUCCESS;
	}

	private static void beat(ServerLevel level, BlockPos pos) {
		level.playSound(null, pos, DeadSeaSounds.HEART_BEAT, SoundSource.BLOCKS, 2.5F, 1.0F);
		level.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 12, 0.6, 0.5, 0.6, 0.02);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(BEATING)) return;
		if (level.getEntitiesOfClass(Leviathan.class, new AABB(pos).inflate(64), e -> e.isAlive() && pos.equals(e.home())).isEmpty()) {
			level.setBlockAndUpdate(pos, state.setValue(BEATING, false));
			return;
		}
		beat(level, pos);
		level.scheduleTick(pos, this, BEAT);
	}
}

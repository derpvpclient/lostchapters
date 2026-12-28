package de.derpvpclient.lostchapters.springs.block;

import de.derpvpclient.lostchapters.springs.SpringAdvancements;
import de.derpvpclient.lostchapters.springs.SpringSounds;
import de.derpvpclient.lostchapters.springs.SpringTags;
import de.derpvpclient.lostchapters.springs.entity.FloatingLantern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Papierlaterne: Angezündet steigt sie auf, sobald über ihr Luft ist. Hängt sie irgendwo oder liegt etwas auf ihr, bleibt sie und leuchtet. */
public class PaperLanternBlock extends Block {
	public static final BooleanProperty HANGING = BlockStateProperties.HANGING, LIT = BlockStateProperties.LIT;
	private static final VoxelShape STANDING = Block.column(10, 0, 13), HUNG = Shapes.or(Block.column(10, 1, 14), Block.column(2, 14, 16));
	private static final int LIFT_OFF = 4;
	public final DyeColor color;

	public PaperLanternBlock(DyeColor color, Properties properties) {
		super(properties);
		this.color = color;
		this.registerDefaultState(this.stateDefinition.any().setValue(HANGING, false).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HANGING, LIT);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(HANGING) ? HUNG : STANDING;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		for (Direction d : context.getNearestLookingDirections()) {
			if (d.getAxis() != Direction.Axis.Y) continue;
			BlockState state = this.defaultBlockState().setValue(HANGING, d == Direction.UP);
			if (state.canSurvive(context.getLevel(), context.getClickedPos())) return state;
		}
		return null;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction side = state.getValue(HANGING) ? Direction.UP : Direction.DOWN;
		return Block.canSupportCenter(level, pos.relative(side), side.getOpposite());
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos besidePos, BlockState beside, RandomSource random) {
		if (state.getValue(LIT)) {
			ticks.scheduleTick(pos, this, LIFT_OFF);
			return state;
		}
		return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
	}

	/** Brennt sie und hält sie nichts mehr, fliegt sie los. */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT) || state.getValue(HANGING) && state.canSurvive(level, pos)) return;
		if (level.getBlockState(pos.above()).isAir()) FloatingLantern.launch(level, pos, this.color, null);
		else if (!state.canSurvive(level, pos)) level.destroyBlock(pos, true);
	}

	/** Zündet sie an. Mit freier Luft darüber hebt sie kurz darauf ab. */
	private void light(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
		level.playSound(null, pos, SpringSounds.LANTERN_LIGHT, SoundSource.BLOCKS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
		if (!(level instanceof ServerLevel server)) return;
		server.sendParticles(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5, 5, 0.1, 0.05, 0.1, 0.01);
		if (!state.getValue(HANGING) && level.getBlockState(pos.above()).isAir()) {
			FloatingLantern.launch(server, pos, this.color, player);
			if (player instanceof ServerPlayer p) {
				SpringAdvancements.award(p, "lift_off");
				SpringAdvancements.award(p, "festival", this.color.getSerializedName());
			}
		} else {
			level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		}
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (state.getValue(LIT) || !player.getAbilities().mayBuild || !stack.is(SpringTags.LANTERN_LIGHTERS)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!level.isClientSide()) {
			this.light(level, pos, state, player);
			if (stack.isDamageableItem()) stack.hurtAndBreak(1, player, hand);
			else if (stack.is(net.minecraft.world.item.Items.FIRE_CHARGE)) stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	/** Mit leerer Hand auspusten. */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!state.getValue(LIT) || !player.getAbilities().mayBuild) return InteractionResult.PASS;
		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
		if (!level.isClientSide() && projectile.isOnFire() && !state.getValue(LIT)) this.light(level, hit.getBlockPos(), state, projectile.getOwner() instanceof Player p ? p : null);
	}
}

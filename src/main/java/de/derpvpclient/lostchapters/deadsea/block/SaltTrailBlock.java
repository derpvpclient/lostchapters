package de.derpvpclient.lostchapters.deadsea.block;

import de.derpvpclient.lostchapters.deadsea.DeadSeaAdvancements;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Salzspur: wird wie Redstone gestreut. Untote prallen davon ab, jeder Versuch verweht ein wenig Salz.
 * Nach vier Versuchen ist die Stelle leer.
 */
public class SaltTrailBlock extends Block {
	public static final IntegerProperty WORN = IntegerProperty.create("worn", 0, 3);
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH, EAST = BlockStateProperties.EAST, SOUTH = BlockStateProperties.SOUTH, WEST = BlockStateProperties.WEST;
	private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 1.0);
	/** Wen dieselbe Spur schon aufgehalten hat, je Spieler in der Nähe. Für die Errungenschaft, muss keinen Neustart überleben. */
	private static final Map<UUID, Set<UUID>> STOPPED = new HashMap<>();

	public SaltTrailBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(WORN, 0).setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
	}

	private static BooleanProperty side(Direction d) {
		return switch (d) {
			case NORTH -> NORTH;
			case EAST -> EAST;
			case SOUTH -> SOUTH;
			default -> WEST;
		};
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		VoxelShape shape = SHAPE;
		if (state.getValue(NORTH)) shape = Shapes.or(shape, Block.box(2, 0, 0, 14, 1, 2));
		if (state.getValue(SOUTH)) shape = Shapes.or(shape, Block.box(2, 0, 14, 14, 1, 16));
		if (state.getValue(WEST)) shape = Shapes.or(shape, Block.box(0, 0, 2, 2, 1, 14));
		if (state.getValue(EAST)) shape = Shapes.or(shape, Block.box(14, 0, 2, 16, 1, 14));
		return shape;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState();
		for (Direction d : Direction.Plane.HORIZONTAL) state = state.setValue(side(d), context.getLevel().getBlockState(context.getClickedPos().relative(d)).is(this));
		return state;
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
		BlockState neighbour, RandomSource random) {
		if (direction == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return direction.getAxis().isHorizontal() ? state.setValue(side(direction), neighbour.is(this)) : state;
	}

	@Override
	protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise) {
		if (!(world instanceof ServerLevel level) || !(entity instanceof LivingEntity mob) || !mob.isAlive() || !mob.is(EntityTypeTags.UNDEAD)
			|| entity.is(net.minecraft.world.entity.EntityTypes.WITHER)) return;
		// Zurück dorthin, wo er herkam; steht er schon mittendrin, einfach weg von der Mitte.
		Vec3 out = new Vec3(mob.xo - pos.getX() - 0.5, 0, mob.zo - pos.getZ() - 0.5);
		if (out.lengthSqr() < 0.01) out = new Vec3(mob.getX() - pos.getX() - 0.5, 0, mob.getZ() - pos.getZ() - 0.5);
		if (out.lengthSqr() < 0.0001) out = new Vec3(1, 0, 0);
		out = out.normalize();
		if (mob.getDeltaMovement().dot(out) > 0.2) return;
		mob.setDeltaMovement(out.x * 0.45, 0.12, out.z * 0.45);
		mob.needsSync = true;
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 8, 0.3, 0.15, 0.3, 0.02);
		level.playSound(null, pos, SoundEvents.BRUSH_SAND, SoundSource.BLOCKS, 0.7F, 1.4F);
		if (level.getNearestPlayer(mob, 24) instanceof ServerPlayer player) {
			Set<UUID> seen = STOPPED.computeIfAbsent(player.getUUID(), k -> new HashSet<>());
			if (seen.size() < 10 && seen.add(mob.getUUID()) && seen.size() == 10) DeadSeaAdvancements.award(player, "pinch_of_salt");
		}
		int worn = state.getValue(WORN);
		if (worn == 3) level.removeBlock(pos, false);
		else level.setBlock(pos, state.setValue(WORN, worn + 1), 3);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WORN, NORTH, EAST, SOUTH, WEST);
	}
}

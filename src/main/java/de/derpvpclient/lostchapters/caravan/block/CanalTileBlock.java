package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kanalstein: Rinne im Boden, die man per Rechtsklick dreht. Wasser läuft von einer Quelle weiter, solange die Rinnen aneinanderpassen. */
public class CanalTileBlock extends HorizontalDirectionalBlock {
	public enum Shape implements StringRepresentable {
		STRAIGHT("straight"), CORNER("corner"), END("end"), SPRING("spring");

		private final String name;

		Shape(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);
	public static final BooleanProperty FILLED = BooleanProperty.create("filled");
	private static final VoxelShape BOX = Block.column(16.0, 0.0, 13.0);
	private static final int LIMIT = 256;

	public CanalTileBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SHAPE, Shape.STRAIGHT).setValue(FILLED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.HORIZONTAL_FACING, SHAPE, FILLED);
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return BOX;
	}

	/** Schleichend gesetzt wird es eine Kurve. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(SHAPE, context.isSecondaryUseActive() ? Shape.CORNER : Shape.STRAIGHT);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(SHAPE).ordinal() > Shape.CORNER.ordinal()) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) {
			server.setBlock(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()), Block.UPDATE_CLIENTS);
			server.playSound(null, pos, CaravanSounds.CANAL_TURN, SoundSource.BLOCKS, 0.8F, 0.9F + server.getRandom().nextFloat() * 0.2F);
			flow(server, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
		if (!old.is(this) && level instanceof ServerLevel server) flow(server, pos);
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
		for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(pos.relative(d)).is(this)) flow(level, pos.relative(d));
	}

	public static boolean opensTo(BlockState state, Direction side) {
		Direction f = state.getValue(FACING);
		return side == f || switch (state.getValue(SHAPE)) {
			case STRAIGHT -> side == f.getOpposite();
			case CORNER -> side == f.getClockWise();
			default -> false;
		};
	}

	/** Rechnet das ganze Netz neu: erst alle zusammenhängenden Steine sammeln, dann das Wasser von den Quellen aus verteilen. */
	private void flow(ServerLevel level, BlockPos start) {
		Set<BlockPos> net = new HashSet<>();
		ArrayDeque<BlockPos> open = new ArrayDeque<>();
		net.add(start.immutable());
		open.add(start.immutable());
		while (!open.isEmpty() && net.size() < LIMIT) {
			BlockPos p = open.poll();
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos n = p.relative(d);
				if (level.getBlockState(n).is(this) && net.add(n)) open.add(n);
			}
		}
		Set<BlockPos> wet = new HashSet<>();
		for (BlockPos p : net) {
			BlockState s = level.getBlockState(p);
			if (s.is(this) && s.getValue(SHAPE) == Shape.SPRING) {
				wet.add(p);
				open.add(p);
			}
		}
		while (!open.isEmpty()) {
			BlockPos p = open.poll();
			BlockState s = level.getBlockState(p);
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos n = p.relative(d);
				BlockState o = level.getBlockState(n);
				if (net.contains(n) && o.is(this) && opensTo(s, d) && opensTo(o, d.getOpposite()) && wet.add(n)) open.add(n);
			}
		}
		for (BlockPos p : net) {
			BlockState s = level.getBlockState(p);
			if (!s.is(this) || s.getValue(FILLED) == wet.contains(p)) continue;
			level.setBlock(p, s.setValue(FILLED, wet.contains(p)), Block.UPDATE_CLIENTS);
			if (!wet.contains(p)) continue;
			level.sendParticles(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 5, 0.25, 0.0, 0.25, 0.0);
			if (s.getValue(SHAPE) == Shape.END) level.playSound(null, p, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.7F, 1.2F);
		}
	}
}

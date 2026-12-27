package de.derpvpclient.lostchapters.storm.block;

import de.derpvpclient.lostchapters.storm.DrumColor;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormItems;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormWeather;
import de.derpvpclient.lostchapters.storm.entity.ThunderGod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Die große Donnertrommel. Mit einem Funkenkern geladen, zieht sie im Gewitter einen Blitz an:
 * schlägt er in ihrer Nähe ein, kommt der Donnergott. Das geht beliebig oft.
 */
public class ThunderDrumBlock extends Block {
	public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
	private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 14.0);

	public ThunderDrumBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(CHARGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CHARGED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (state.getValue(CHARGED) || !stack.is(StormItems.SPARK_CORE)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(CHARGED, true), Block.UPDATE_ALL);
			level.playSound(null, pos, StormSounds.CRACKLE, SoundSource.BLOCKS, 1.2F, 0.7F);
			stack.consume(1, player);
			level.scheduleTick(pos, this, 60);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		level.playSound(player, pos, DrumColor.BLUE.sound(), SoundSource.BLOCKS, 1.5F, 0.6F);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(CHARGED)) return;
		if (StormWeather.isStormAt(level, pos) && level.canSeeSky(pos.above())) StormWeather.announce(level, pos.above());
		level.scheduleTick(pos, this, 100);
	}

	/** Schlägt ein Blitz bei einer geladenen Trommel ein, kommt der Donnergott. Nur einer zur selben Zeit. */
	public static void onStrike(ServerLevel level, BlockPos struck) {
		for (BlockPos p : BlockPos.withinBoxByManhattanDistance(struck, 12, 6, 12)) {
			BlockState state = level.getBlockState(p);
			if (!(state.getBlock() instanceof ThunderDrumBlock) || !state.getValue(CHARGED)) continue;
			if (!level.getEntitiesOfClass(ThunderGod.class, new AABB(p).inflate(48)).isEmpty()) return;
			level.setBlock(p, state.setValue(CHARGED, false), Block.UPDATE_ALL);
			level.playSound(null, p, DrumColor.BLUE.sound(), SoundSource.HOSTILE, 4.0F, 0.6F);
			// Er steht neben der Trommel, nicht auf ihr: vier Blöcke daneben, wo Platz ist.
			ThunderGod.summon(level, spot(level, p));
			return;
		}
	}

	private static Vec3 spot(ServerLevel level, BlockPos drum) {
		for (Direction d : Direction.Plane.HORIZONTAL) for (int dy : new int[] {0, -1, 1}) {
			Vec3 at = Vec3.atBottomCenterOf(drum.relative(d, 4).above(dy));
			if (!level.getBlockState(BlockPos.containing(at).below()).getCollisionShape(level, BlockPos.containing(at).below()).isEmpty() && level.noCollision(StormEntities.THUNDER_GOD.getDimensions().makeBoundingBox(at))) return at;
		}
		return Vec3.atBottomCenterOf(drum.above());
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(CHARGED)) {
			level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), 0, 0.15, 0);
		}
	}
}

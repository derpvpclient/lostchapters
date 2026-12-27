package de.derpvpclient.lostchapters.weather.block;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Pfütze: steht nach Regen in kleinen Mulden, spritzt beim Durchlaufen, füllt eine Glasflasche und trocknet wieder weg. */
public class PuddleBlock extends Block {
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 1.0);
	/** So viele Pfützen dürfen im Umkreis von vier Blöcken stehen. */
	private static final int CROWD = 9;

	public PuddleBlock(Properties properties) {
		super(properties);
	}

	/** Legt eine Pfütze an, am liebsten in Mulden und an Stufen im natürlichen Boden. Ersetzt nur Luft. */
	public static boolean fill(ServerLevel level, BlockPos pos) {
		BlockState puddle = WeatherBlocks.PUDDLE.defaultBlockState();
		if (!level.getBlockState(pos).isAir() || !puddle.canSurvive(level, pos)) return false;
		int walls = 0;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos side = pos.relative(d);
			if (level.getBlockState(side).isFaceSturdy(level, side, d.getOpposite())) walls++;
			// Am Rand einer Stufe läuft das Wasser ab.
			else if (!level.getBlockState(side.below()).isFaceSturdy(level, side.below(), Direction.UP)) return false;
		}
		int near = 0;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) if (level.getBlockState(p).is(WeatherBlocks.PUDDLE)) near++;
		boolean joins = Direction.Plane.HORIZONTAL.stream().anyMatch(d -> level.getBlockState(pos.relative(d)).is(WeatherBlocks.PUDDLE));
		// Auf ebenem Boden beginnt nur selten eine neue Pfütze, die dann mit weiterem Regen wächst.
		if (near >= CROWD || walls == 0 && !joins && (near > 0 || level.getRandom().nextInt(12) != 0)) return false;
		return level.setBlockAndUpdate(pos, puddle);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState ground = level.getBlockState(pos.below());
		return ground.is(WeatherTags.PUDDLE_GROUND) && ground.isFaceSturdy(level, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		return state.canSurvive(level, pos) ? super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbour, random) : Blocks.AIR.defaultBlockState();
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Sky sky = Fronts.skyAt(level, pos);
		if (sky != Sky.RAIN && sky != Sky.HAIL && random.nextInt(3) == 0) level.removeBlock(pos, false);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
		if (!(entity instanceof LivingEntity) || entity.isSpectator() || entity.getY() > pos.getY() + 0.2) return;
		double x = entity.getX() - entity.xOld, z = entity.getZ() - entity.zOld;
		if (x * x + z * z < 1.0E-3) return;
		RandomSource random = level.getRandom();
		if (level.isClientSide()) {
			for (int i = 0; i < 3; i++) level.addParticle(ParticleTypes.SPLASH, entity.getRandomX(0.6), pos.getY() + 0.1, entity.getRandomZ(0.6), x * 2, 0.1, z * 2);
		} else if (entity.tickCount % 7 == 0) level.playSound(null, pos, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS, 0.12F, 1.5F + random.nextFloat() * 0.4F);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(Items.GLASS_BOTTLE)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!level.isClientSide()) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
			BottleItem.playGlassBottleFillSound(level, null, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			level.removeBlock(pos, false);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}

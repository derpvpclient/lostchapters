package de.derpvpclient.lostchapters.coast;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Pökelfass: ein Fass Salzlake. Eine Handvoll Salz füllt es für vier Heringe, jeder rohe Hering kommt als Salzhering wieder heraus.
 * Das spart Salz gegenüber dem Rezept an der Werkbank (1 Salz je Hering).
 */
public class BrineBarrelBlock extends Block {
	public static final int MAX_BRINE = 4;
	public static final IntegerProperty BRINE = IntegerProperty.create("brine", 0, MAX_BRINE);

	public BrineBarrelBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(BRINE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BRINE);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		int brine = state.getValue(BRINE);
		if (stack.is(CoastItems.SALT) && brine < MAX_BRINE) {
			if (level instanceof ServerLevel server) {
				server.setBlock(pos, state.setValue(BRINE, MAX_BRINE), Block.UPDATE_ALL);
				server.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(CoastItems.RAW_HERRING) && brine > 0) {
			if (level instanceof ServerLevel server) {
				server.setBlock(pos, state.setValue(BRINE, brine - 1), Block.UPDATE_ALL);
				server.playSound(null, pos, SoundEvents.BUCKET_EMPTY_FISH, SoundSource.BLOCKS, 1.0F, 0.8F);
				server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.25, 0.05, 0.25, 0.0);
				stack.consume(1, player);
				ItemStack salted = new ItemStack(CoastItems.SALTED_HERRING);
				if (!player.getInventory().add(salted)) Block.popResource(server, pos.above(), salted);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
		return state.getValue(BRINE) * 15 / MAX_BRINE;
	}
}

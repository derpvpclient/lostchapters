package de.derpvpclient.lostchapters.crow.block;

import de.derpvpclient.lostchapters.crow.CrowAdvancements;
import de.derpvpclient.lostchapters.crow.CrowSounds;
import de.derpvpclient.lostchapters.crow.entity.Crow;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Krähennest: hier verstecken Krähen ihr Diebesgut. Mit leerer Hand holt man ein Stück nach dem anderen heraus. */
public class CrowNestBlock extends BaseEntityBlock {
	/** Es glitzert etwas darin. */
	public static final BooleanProperty FULL = BooleanProperty.create("full");
	private static final VoxelShape SHAPE = Block.column(14, 0, 6);

	public CrowNestBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FULL, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FULL);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CrowNestBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!state.getValue(FULL)) return InteractionResult.PASS;
		if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof CrowNestBlockEntity nest) {
			ItemStack loot = nest.take(server);
			if (!loot.isEmpty()) {
				player.getInventory().placeItemBackInInventory(loot, Prediction.SERVER_ONLY);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 0.9F);
				if (player instanceof ServerPlayer p) CrowAdvancements.award(p, "nest_egg");
				// Die Krähen ringsum schimpfen und fliegen auf.
				for (Crow crow : level.getEntitiesOfClass(Crow.class, new AABB(pos).inflate(12), c -> !c.isTame())) {
					crow.startle(Vec3.atCenterOf(pos));
					crow.playSound(CrowSounds.CROW_ALARM, 0.8F, crow.getVoicePitch());
				}
			}
		}
		return InteractionResult.SUCCESS;
	}
}

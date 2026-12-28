package de.derpvpclient.lostchapters.roots.block;

import de.derpvpclient.lostchapters.roots.RootSounds;
import de.derpvpclient.lostchapters.roots.entity.EmberBeetle;
import de.derpvpclient.lostchapters.roots.entity.RootEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Glutkäfer im Glas: steht oder hängt wie eine Laterne. Schleichend mit leerer Hand lässt man den Käfer wieder frei. */
public class BeetleJarBlock extends LanternBlock {
	private static final VoxelShape STANDING = Shapes.or(Block.column(8.0, 0.0, 9.0), Block.column(6.0, 9.0, 11.0)), HANGING_SHAPE = STANDING.move(0.0, 0.125, 0.0).optimize();

	public BeetleJarBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(HANGING) ? HANGING_SHAPE : STANDING;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.isSecondaryUseActive() || !player.mayBuild()) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) {
			level.setBlockAndUpdate(pos, state.getFluidState().createLegacyBlock());
			level.playSound(null, pos, RootSounds.BEETLE_CATCH, SoundSource.BLOCKS, 1.0F, 1.2F);
			EmberBeetle beetle = RootEntities.EMBER_BEETLE.create(server, EntitySpawnReason.BUCKET);
			if (beetle != null) {
				beetle.snapTo(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
				beetle.setPersistenceRequired();
				server.addFreshEntity(beetle);
			}
			if (!player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) Block.popResource(level, pos, new ItemStack(Items.GLASS_BOTTLE));
		}
		return InteractionResult.SUCCESS;
	}
}

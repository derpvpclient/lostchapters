package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.entity.BogWarden;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Moor-Altar im Hof des Moorklosters. Legt man eine Bronzefibel aus einem Hünengrab darauf, erwacht der Moorwächter.
 * Solange ein Wächter in der Nähe lebt, nimmt der Altar keine weitere Fibel an.
 */
public class BogAltarBlock extends Block {
	public BogAltarBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(ModItems.BRONZE_FIBULA)) return InteractionResult.TRY_WITH_EMPTY_HAND;
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		if (!server.getEntitiesOfClass(BogWarden.class, new AABB(pos).inflate(48.0)).isEmpty()) {
			player.sendOverlayMessage(Component.translatable("block.lostchapters.bog_altar.busy"));
			return InteractionResult.FAIL;
		}
		BogWarden warden = ModEntities.BOG_WARDEN.create(server, EntitySpawnReason.TRIGGERED);
		if (warden == null) return InteractionResult.FAIL;
		warden.snapTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 3.5, 180.0F, 0.0F);
		server.addFreshEntity(warden);
		server.sendParticles(ParticleTypes.SCULK_SOUL, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 40, 0.4, 0.6, 0.4, 0.05);
		server.playSound(null, pos, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 3.0F, 0.7F);
		if (!player.hasInfiniteMaterials()) stack.shrink(1);
		for (Player near : server.players()) {
			if (near.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) < 64 * 64) near.sendOverlayMessage(Component.translatable("block.lostchapters.bog_altar.awake"));
		}
		return InteractionResult.SUCCESS;
	}
}

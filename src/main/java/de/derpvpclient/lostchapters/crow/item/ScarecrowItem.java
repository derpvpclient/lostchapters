package de.derpvpclient.lostchapters.crow.item;

import de.derpvpclient.lostchapters.crow.CrowSounds;
import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
import de.derpvpclient.lostchapters.crow.entity.Scarecrow;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/** Stellt eine Vogelscheuche auf, mit dem Gesicht zum Spieler. */
public class ScarecrowItem extends Item {
	public ScarecrowItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getClickedFace() == Direction.DOWN) return InteractionResult.FAIL;
		Level level = context.getLevel();
		BlockPos pos = new BlockPlaceContext(context).getClickedPos();
		AABB box = CrowEntities.SCARECROW.getDimensions().makeBoundingBox(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		if (!level.noCollision(null, box) || !level.getEntities(null, box).isEmpty()) return InteractionResult.FAIL;
		if (level instanceof ServerLevel server) {
			Scarecrow scarecrow = CrowEntities.SCARECROW.create(server, EntityType.createDefaultStackConfig(server, context.getItemInHand(), context.getPlayer()), pos, EntitySpawnReason.SPAWN_ITEM_USE, true, true);
			if (scarecrow == null) return InteractionResult.FAIL;
			float turn = Mth.floor((Mth.wrapDegrees(context.getRotation() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
			scarecrow.snapTo(scarecrow.getX(), scarecrow.getY(), scarecrow.getZ(), turn, 0.0F);
			server.addFreshEntityWithPassengers(scarecrow);
			level.playSound(null, scarecrow.getX(), scarecrow.getY(), scarecrow.getZ(), CrowSounds.SCARECROW_PLACE, SoundSource.BLOCKS, 0.75F, 0.9F);
			scarecrow.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
		}
		context.getItemInHand().shrink(1);
		return InteractionResult.SUCCESS;
	}
}

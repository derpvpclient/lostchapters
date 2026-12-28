package de.derpvpclient.lostchapters.caravan.item;

import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.SandSailer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** Stellt den Sandsegler auf den Boden, Bug in Blickrichtung. */
public class SandSailerItem extends Item {
	public SandSailerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getClickedFace() != net.minecraft.core.Direction.UP) return InteractionResult.PASS;
		if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
		SandSailer sailer = CaravanEntities.SAND_SAILER.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
		if (sailer == null) return InteractionResult.FAIL;
		Vec3 at = context.getClickLocation();
		sailer.snapTo(at.x, at.y, at.z, context.getRotation(), 0);
		if (!level.noCollision(sailer, sailer.getBoundingBox().deflate(0.1))) return InteractionResult.FAIL;
		level.addFreshEntity(sailer);
		level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, at);
		context.getItemInHand().consume(1, context.getPlayer());
		return InteractionResult.SUCCESS;
	}
}

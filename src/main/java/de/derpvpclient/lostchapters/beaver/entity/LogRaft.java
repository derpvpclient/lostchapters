package de.derpvpclient.lostchapters.beaver.entity;

import de.derpvpclient.lostchapters.beaver.BeaverItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** Floß: trägt drei, oder zwei und eine Truhe. Die Truhe stellt man einfach darauf. */
public class LogRaft extends AbstractBoat {
	private final RaftRide ride = new RaftRide();

	public LogRaft(EntityType<? extends LogRaft> type, Level level) {
		super(type, level, () -> BeaverItems.LOG_RAFT);
	}

	@Override
	protected double rideHeight(EntityDimensions dimensions) {
		return dimensions.height() * 0.85;
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		return RaftRide.seat(this, passenger, this.rideHeight(dimensions), false);
	}

	@Override
	protected int getMaxPassengers() {
		return 3;
	}

	@Override
	public void tick() {
		super.tick();
		this.ride.tick(this);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.CHEST) || this.getPassengers().size() > 2) return super.interact(player, hand, location);
		if (this.level() instanceof ServerLevel level) {
			LogChestRaft raft = BeaverEntities.LOG_CHEST_RAFT.create(level, EntitySpawnReason.CONVERSION);
			if (raft == null) return InteractionResult.PASS;
			raft.setInitialPos(this.getX(), this.getY(), this.getZ());
			raft.setYRot(this.getYRot());
			raft.setDeltaMovement(this.getDeltaMovement());
			raft.setCustomName(this.getCustomName());
			var riders = java.util.List.copyOf(this.getPassengers());
			this.ejectPassengers();
			this.discard();
			level.addFreshEntity(raft);
			for (Entity e : riders) e.startRiding(raft);
			stack.consume(1, player);
			raft.playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 1.0F, 0.7F);
			raft.gameEvent(GameEvent.ENTITY_INTERACT, player);
		}
		return InteractionResult.SUCCESS;
	}
}

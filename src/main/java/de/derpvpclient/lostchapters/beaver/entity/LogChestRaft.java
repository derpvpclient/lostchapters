package de.derpvpclient.lostchapters.beaver.entity;

import de.derpvpclient.lostchapters.beaver.BeaverItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

/** Floß mit Truhe und zwei Plätzen. Zerlegt fällt beides einzeln heraus. */
public class LogChestRaft extends AbstractChestBoat {
	private final RaftRide ride = new RaftRide();

	public LogChestRaft(EntityType<? extends LogChestRaft> type, Level level) {
		super(type, level, () -> BeaverItems.LOG_RAFT);
	}

	@Override
	protected double rideHeight(EntityDimensions dimensions) {
		return dimensions.height() * 0.85;
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		return RaftRide.seat(this, passenger, this.rideHeight(dimensions), true);
	}

	@Override
	protected int getMaxPassengers() {
		return 2;
	}

	@Override
	public void tick() {
		super.tick();
		this.ride.tick(this);
	}

	@Override
	public void destroy(ServerLevel level, DamageSource source) {
		super.destroy(level, source);
		if (level.getGameRules().get(GameRules.ENTITY_DROPS)) this.spawnAtLocation(level, Items.CHEST);
	}
}

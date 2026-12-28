package de.derpvpclient.lostchapters.beaver.entity;

import de.derpvpclient.lostchapters.beaver.BeaverAdvancements;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.entity.Beaver;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;

/** Was beide Flöße gemeinsam haben: Sitzplätze und die Fahrt durch die Stromschnellen. */
final class RaftRide {
	static final float WIDTH = 1.7F, HEIGHT = 0.5F;
	/** So viele Blöcke Stromschnellen am Stück gelten als Wildwasserfahrt. */
	private static final double WILD = 60;
	private double ridden;
	private int calm;

	/** Der Erste steuert, die anderen sitzen vor ihm. Eine Truhe steht hinten. */
	static Vec3 seat(AbstractBoat raft, Entity passenger, double height, boolean chest) {
		List<Entity> riders = raft.getPassengers();
		int i = Math.max(0, riders.indexOf(passenger));
		double x = 0, z = chest ? 0.0 : riders.size() == 1 ? -0.1 : -0.45;
		if (i > 0) {
			z = chest ? 0.62 : 0.4;
			if (!chest && riders.size() > 2) x = i == 1 ? 0.42 : -0.42;
		}
		if (passenger instanceof Animal) z += 0.05;
		return new Vec3(x, height, z).yRot(-raft.getYRot() * (float) (Math.PI / 180.0));
	}

	void tick(AbstractBoat raft) {
		if (raft.level().isClientSide() || !(raft.getFirstPassenger() instanceof ServerPlayer)) return;
		if (raft.level().getBlockState(raft.blockPosition()).is(BeaverBlocks.RAPIDS) || raft.level().getBlockState(raft.blockPosition().below()).is(BeaverBlocks.RAPIDS)) {
			this.ridden += Math.min(2, Math.hypot(raft.getX() - raft.xo, raft.getZ() - raft.zo));
			this.calm = 0;
		} else if (++this.calm > 200) {
			this.ridden = 0;
		}
		for (Entity e : raft.getPassengers()) if (e instanceof ServerPlayer p) {
			if (this.ridden >= WILD) BeaverAdvancements.award(p, "wild_water");
			if (raft.tickCount % 20 == 0 && raft.getPassengers().stream().anyMatch(a -> a instanceof Beaver || a instanceof Otter)) BeaverAdvancements.award(p, "all_aboard");
		}
	}
}

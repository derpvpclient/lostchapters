package de.derpvpclient.lostchapters.silkwood.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Weiches Lenken der fliegenden Wesen. */
final class Flight {
	private Flight() {}

	/** Zieht das Wesen sanft zum Ziel, dreht es in Flugrichtung und hebt es über Hindernisse. */
	static void steer(Mob mob, Vec3 to, double speed, float turn) {
		Vec3 way = to.subtract(mob.position());
		double d = way.length();
		Vec3 wish = d < 0.05 ? Vec3.ZERO : way.scale(Math.min(speed, d * 0.25) / d);
		Vec3 v = mob.getDeltaMovement().lerp(wish, 0.18);
		if (mob.horizontalCollision) v = v.add(0, 0.06, 0);
		mob.setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 0.0004) face(mob, mob.getX() + v.x, mob.getZ() + v.z, turn);
	}

	static void face(Mob mob, double x, double z, float turn) {
		float yaw = (float) (Mth.atan2(z - mob.getZ(), x - mob.getX()) * Mth.RAD_TO_DEG) - 90;
		mob.setYRot(Mth.approachDegrees(mob.getYRot(), yaw, turn));
		mob.yBodyRot = mob.getYRot();
	}

	/** Zufälliges Ziel zwei bis fünf Blöcke über festem Boden, nie über dem Abgrund. */
	static Vec3 wander(Mob mob, int range) {
		for (int i = 0; i < 8; i++) {
			int x = mob.getBlockX() + mob.getRandom().nextInt(range * 2 + 1) - range, z = mob.getBlockZ() + mob.getRandom().nextInt(range * 2 + 1) - range;
			int ground = mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			if (ground > mob.level().getMinY() && Math.abs(ground - mob.getY()) < 12) return new Vec3(x + 0.5, ground + 2 + mob.getRandom().nextDouble() * 3, z + 0.5);
		}
		return mob.position();
	}
}

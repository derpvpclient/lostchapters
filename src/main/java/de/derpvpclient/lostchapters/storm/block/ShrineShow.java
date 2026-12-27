package de.derpvpclient.lostchapters.storm.block;

import de.derpvpclient.lostchapters.storm.DrumColor;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.entity.StormEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Die Vorführung der Schrein-Trommeln: dieselben Bilder wie im Kampf, kleiner und ohne Schaden. */
final class ShrineShow {
	private ShrineShow() {}

	static void play(ServerLevel level, BlockPos pos, Direction facing, DrumColor color) {
		Vec3 front = Vec3.atBottomCenterOf(pos.relative(facing, 2));
		Vec3 dir = facing.getUnitVec3();
		// Der Schrein steht oft auf einem Sockel: gezeigt wird am Boden davor.
		for (int i = 0; i < 3 && level.getBlockState(BlockPos.containing(front).below()).getCollisionShape(level, BlockPos.containing(front).below()).isEmpty(); i++) front = front.subtract(0, 1, 0);
		switch (color) {
			case BLUE -> StormEffect.ring(level, front, 7, 0.0F, null);
			case YELLOW -> {
				// Der Blitz sucht sich den Blitzableiter auf dem Schrein.
				BlockPos rod = null;
				for (BlockPos p : BlockPos.withinManhattan(pos, 4)) if (level.getBlockState(p).getBlock() instanceof LightningRodBlock) { rod = p.immutable(); break; }
				Vec3 at = rod == null ? front.add(dir.scale(2)) : Vec3.atBottomCenterOf(rod).add(0, 0.9, 0);
				StormEffect.line(level, at, at.add(1, 24, 1), 1.2F);
				if (rod != null && level.getBlockState(rod).getBlock() instanceof LightningRodBlock block) block.onLightningStrike(level.getBlockState(rod), level, rod);
				level.playSound(null, pos, StormSounds.GOD_THUNDER, SoundSource.BLOCKS, 1.0F, 1.4F);
			}
			case RED -> {
				StormEffect.line(level, Vec3.atCenterOf(pos).add(dir.scale(0.6)), front.add(dir.scale(7)).add(0, 0.5, 0), 0.9F);
				level.playSound(null, pos, StormSounds.WEDGE_RECALL, SoundSource.BLOCKS, 1.0F, 1.2F);
			}
			case GREEN -> {
				Vec3 c = Vec3.atCenterOf(pos);
				level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, front.x, front.y + 1, front.z, 1, 0, 0, 0, 0);
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(5, 3, 5), e -> !e.isSpectator())) {
					Vec3 out = new Vec3(e.getX() - c.x, 0, e.getZ() - c.z);
					if (out.dot(dir) <= 0) continue;
					e.setDeltaMovement(out.normalize().scale(0.8).add(0, 0.35, 0));
					e.needsSync = true;
				}
			}
		}
	}
}

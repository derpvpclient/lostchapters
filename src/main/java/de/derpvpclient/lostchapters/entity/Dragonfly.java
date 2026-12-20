package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Libelle: schillernd blau-grün, schießt tagsüber in kurzen, geraden Stößen über Wasser und Moos, steht dann
 * kurz still in der Luft. Harmlos, nur zum Anschauen.
 */
public class Dragonfly extends PathfinderMob {
	private @Nullable Vec3 target;
	private int hover;

	public Dragonfly(EntityType<? extends Dragonfly> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 2.0).add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.FLYING_SPEED, 0.4);
	}

	public static boolean checkDragonflySpawnRules(EntityType<Dragonfly> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, net.minecraft.util.RandomSource random) {
		return reason != EntitySpawnReason.NATURAL || (level instanceof ServerLevel server && server.isBrightOutside() && level.canSeeSky(pos));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() || this.isNoAi()) return;
		if (this.target == null || this.position().distanceToSqr(this.target) < 0.3) {
			if (this.hover-- > 0) {
				this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
				return;
			}
			this.hover = 10 + this.random.nextInt(30);
			BlockPos base = this.blockPosition().offset(this.random.nextInt(13) - 6, 0, this.random.nextInt(13) - 6);
			int ground = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, base.getX(), base.getZ());
			this.target = new Vec3(base.getX() + 0.5, ground + 0.6 + this.random.nextDouble() * 1.8, base.getZ() + 0.5);
		}
		Vec3 to = this.target.subtract(this.position());
		double distance = to.length();
		this.setDeltaMovement(to.scale(Math.min(0.35, distance) / Math.max(distance, 0.001)));
		if (to.horizontalDistanceSqr() > 0.01) {
			this.setYRot((float) (Math.atan2(to.z, to.x) * (180.0 / Math.PI)) - 90.0F);
			this.yBodyRot = this.getYRot();
		}
		if (this.level() instanceof ServerLevel server && server.isDarkOutside() && this.random.nextInt(800) == 0) this.discard();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return ModSounds.DRAGONFLY_BUZZ;
	}

	@Override
	protected float getSoundVolume() {
		return 0.3F;
	}
}

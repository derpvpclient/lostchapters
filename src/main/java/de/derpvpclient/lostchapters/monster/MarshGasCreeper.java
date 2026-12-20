package de.derpvpclient.lostchapters.monster;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/** Sumpfgaskriecher: hinterlässt nach der Explosion eine giftige Gaswolke. */
public class MarshGasCreeper extends Creeper {
	public MarshGasCreeper(EntityType<? extends MarshGasCreeper> type, Level level) {
		super(type, level);
	}


	@Override
	public void remove(RemovalReason reason) {
		// Explodiert ist er, wenn er "tot" ist und verworfen statt getötet wird (Creeper.explodeCreeper ist privat).
		if (reason == RemovalReason.DISCARDED && this.dead && !this.level().isClientSide()) {
			AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
			cloud.setRadius(3.0F);
			cloud.setWaitTime(10);
			cloud.setDuration(200);
			cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
			cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
			this.level().addFreshEntity(cloud);
		}
		super.remove(reason);
	}
}

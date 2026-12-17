package de.derpvpclient.lostchapters.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;

/**
 * Moorleiche: eine uralte, vom Torf erhaltene Gestalt. Langsamer als ein Zombie, aber zäher, verbrennt nicht in
 * der Sonne (der Torf schützt sie) und wird im Wasser nicht zum Ertrunkenen. Ihr Griff zieht einen ins Moor:
 * Wer getroffen wird, ist kurz verlangsamt.
 */
public class BogBody extends Zombie {
	public BogBody(EntityType<? extends BogBody> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.ARMOR, 3.0);
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	protected boolean isSunSensitive() {
		return false;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
		}
		return hit;
	}
}

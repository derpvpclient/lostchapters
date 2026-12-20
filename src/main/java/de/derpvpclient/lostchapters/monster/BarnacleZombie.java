package de.derpvpclient.lostchapters.monster;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;

/** Seepockenleiche: vom Meer angespült, mit Seepocken gepanzert. Langsam, zäh, atmet unter Wasser, verbrennt nicht. */
public class BarnacleZombie extends Zombie {
	public BarnacleZombie(EntityType<? extends BarnacleZombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes().add(Attributes.ARMOR, 5.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
	}

	@Override
	public void setBaby(boolean baby) {
		// Keine Babys: das Babymodell hat einen anderen Texturaufbau.
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	protected boolean isSunSensitive() {
		return false;
	}
}

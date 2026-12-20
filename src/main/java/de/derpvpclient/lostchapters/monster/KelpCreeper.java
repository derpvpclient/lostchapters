package de.derpvpclient.lostchapters.monster;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/** Tangkriecher: in Tang gehüllt, lauert im flachen Wasser und kann dort atmen. */
public class KelpCreeper extends Creeper {
	public KelpCreeper(EntityType<? extends KelpCreeper> type, Level level) {
		super(type, level);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}
}

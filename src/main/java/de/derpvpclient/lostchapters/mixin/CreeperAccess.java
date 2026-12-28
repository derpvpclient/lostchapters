package de.derpvpclient.lostchapters.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Damit der Sturmcreeper geladen erscheinen kann. */
@Mixin(Creeper.class)
public interface CreeperAccess {
	@Accessor("DATA_IS_POWERED")
	static EntityDataAccessor<Boolean> lostchapters$powered() {
		throw new AssertionError();
	}
}

package de.derpvpclient.lostchapters.mixin;

import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Drehung des Boots, damit das Langboot träger wenden kann. */
@Mixin(AbstractBoat.class)
public interface AbstractBoatAccess {
	@Accessor("deltaRotation")
	float lostchapters$getDeltaRotation();

	@Accessor("deltaRotation")
	void lostchapters$setDeltaRotation(float rotation);
}

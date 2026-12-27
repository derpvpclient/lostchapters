package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Im Morgennebel verbrennen Untote noch nicht. Erst wenn er sich lichtet, kommt die Sonne durch. */
@Mixin(Mob.class)
abstract class MistMobMixin {
	@ModifyReturnValue(method = "isSunBurnTick", at = @At("RETURN"))
	private boolean lostchapters$mist(boolean burns) {
		Mob self = (Mob) (Object) this;
		return burns && Fronts.mistAt(self.level(), self.blockPosition()) < 0.35F;
	}
}

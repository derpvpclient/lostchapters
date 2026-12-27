package de.derpvpclient.lostchapters.mixin;

import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Im Gewitter-Gebiet legen Blitze kein Feuer, und Sand wird unter ihnen überall zu Blitzglas. */
@Mixin(LightningBolt.class)
abstract class LightningBoltMixin {
	@Shadow
	private BlockPos getStrikePosition() {
		throw new AssertionError();
	}

	@Inject(method = "spawnFire", at = @At("HEAD"), cancellable = true)
	private void lostchapters$noFire(int additionalSources, CallbackInfo ci) {
		Entity self = (Entity) (Object) this;
		if (StormWeather.isStormBiome(self.level(), self.blockPosition())) ci.cancel();
	}

	@Inject(method = "powerLightningRod", at = @At("TAIL"))
	private void lostchapters$onStrike(CallbackInfo ci) {
		if (((Entity) (Object) this).level() instanceof ServerLevel level) StormWeather.onStrike(level, this.getStrikePosition());
	}
}

package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.client.storm.ClientStorm;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Beim Spieler zählt das örtliche Gewitter zum Regen: dunkler Himmel, Nebel und Regenspritzer. Der Server bleibt unberührt. */
@Mixin(Level.class)
abstract class StormLevelMixin {
	@ModifyReturnValue(method = "getRainLevel", at = @At("RETURN"))
	private float lostchapters$rain(float rain, float partial) {
		return (Object) this instanceof ClientLevel ? Math.max(rain, ClientStorm.rain(partial)) : rain;
	}

	@ModifyReturnValue(method = "getThunderLevel", at = @At("RETURN"))
	private float lostchapters$thunder(float thunder, float partial) {
		return (Object) this instanceof ClientLevel ? Math.max(thunder, ClientStorm.thunder(partial)) : thunder;
	}
}

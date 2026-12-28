package de.derpvpclient.lostchapters.mixin;

import de.derpvpclient.lostchapters.dungeon.Dungeons;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mondbrosche: bei Licht bis 7 sehen Monster den Träger nur aus 40 % der Entfernung. */
@Mixin(LivingEntity.class)
public class MoonBroochMixin {
	@Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
	private void lostchapters$moonBrooch(ServerLevel level, @Nullable Entity looker, CallbackInfoReturnable<Double> cir) {
		if (looker instanceof Enemy && (Object) this instanceof ServerPlayer p && Dungeons.wears(p, Dungeons.MOON_BROOCH) && level.getMaxLocalRawBrightness(p.blockPosition()) <= 7) cir.setReturnValue(cir.getReturnValue() * 0.4);
	}
}

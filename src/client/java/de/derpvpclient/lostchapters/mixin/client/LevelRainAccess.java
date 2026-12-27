package de.derpvpclient.lostchapters.mixin.client;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Der reine Weltregen, ohne das örtliche Gewitter. */
@Mixin(Level.class)
public interface LevelRainAccess {
	@Accessor("rainLevel")
	float lostchapters$worldRain();
}

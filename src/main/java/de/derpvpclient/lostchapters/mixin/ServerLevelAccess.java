package de.derpvpclient.lostchapters.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Wo ein Blitz einschlägt: Blitzableiter zuerst, dann Lebewesen, sonst der Boden. Genau wie bei Vanilla-Blitzen. */
@Mixin(ServerLevel.class)
public interface ServerLevelAccess {
	@Invoker("findLightningTargetAround")
	BlockPos lostchapters$findLightningTarget(BlockPos pos);
}

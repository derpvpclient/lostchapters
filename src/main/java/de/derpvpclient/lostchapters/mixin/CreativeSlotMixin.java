package de.derpvpclient.lostchapters.mixin;

import de.derpvpclient.lostchapters.dungeon.Dungeons;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Kreativmodus darf auch die Artefakt-Slots (46-50) setzen. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class CreativeSlotMixin {
	@ModifyConstant(method = "handleSetCreativeModeSlot", constant = @Constant(intValue = 45))
	private int lostchapters$lastSlot(int last) {
		return last + Dungeons.SLOTS;
	}
}

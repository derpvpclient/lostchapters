package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Unter dem Regenbogen beißen die Fische wie im Regen, und ein Fang im Morgennebel bringt eine Errungenschaft. */
@Mixin(FishingHook.class)
abstract class WeatherFishingMixin {
	@Shadow public abstract net.minecraft.world.entity.player.Player getPlayerOwner();

	@ModifyExpressionValue(method = "catchingFish", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isRainingAt(Lnet/minecraft/core/BlockPos;)Z"))
	private boolean lostchapters$rainbow(boolean raining, BlockPos pos) {
		return raining || Fronts.isRainbowAt(((Entity) (Object) this).level(), pos);
	}

	@ModifyExpressionValue(method = "retrieve", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
	private it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> lostchapters$mistCatch(it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> items) {
		Entity self = (Entity) (Object) this;
		if (this.getPlayerOwner() instanceof ServerPlayer player && Fronts.mistAt(self.level(), self.blockPosition()) > 0.35F && items.stream().anyMatch(i -> i.is(ItemTags.FISHES)))
			WeatherAdvancements.award(player, "fishing_in_the_mist");
		return items;
	}
}

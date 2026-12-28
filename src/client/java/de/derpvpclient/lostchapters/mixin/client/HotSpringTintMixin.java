package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.springs.SpringBlocks;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Heißes Quellwasser ist in jedem Biom türkis, alles andere Wasser behält die Farbe seines Bioms. */
@Mixin(BlockTintSources.class)
abstract class HotSpringTintMixin {
	private static final int LOSTCHAPTERS$TURQUOISE = 0xFF35D0BE;

	@ModifyReturnValue(method = "water", at = @At("RETURN"))
	private static BlockTintSource lostchapters$hotSpring(BlockTintSource water) {
		return new BlockTintSource() {
			@Override
			public int color(BlockState state) {
				return water.color(state);
			}

			@Override
			public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
				return state.is(SpringBlocks.HOT_SPRING_WATER) ? LOSTCHAPTERS$TURQUOISE : water.colorInWorld(state, level, pos);
			}
		};
	}
}

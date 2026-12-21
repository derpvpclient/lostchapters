package de.derpvpclient.lostchapters.volcano.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;

/** Magmakriecher: Creeper mit glühenden Rissen. Seine Explosion lässt ringsum Feuer zurück. */
public class MagmaCreeper extends Creeper {
	public MagmaCreeper(EntityType<? extends MagmaCreeper> type, Level level) {
		super(type, level);
	}

	@Override
	public void remove(RemovalReason reason) {
		// Explodiert ist er, wenn er "tot" ist und verworfen statt getötet wird (wie beim Sumpfgaskriecher).
		if (reason == RemovalReason.DISCARDED && this.dead && !this.level().isClientSide()) {
			BlockPos center = this.blockPosition();
			for (int i = 0; i < 14; i++) {
				BlockPos pos = center.offset(this.random.nextInt(7) - 3, this.random.nextInt(3) - 1, this.random.nextInt(7) - 3);
				if (this.level().getBlockState(pos).isAir() && BaseFireBlock.canBePlacedAt(this.level(), pos, net.minecraft.core.Direction.UP))
					this.level().setBlockAndUpdate(pos, BaseFireBlock.getState(this.level(), pos));
			}
		}
		super.remove(reason);
	}
}

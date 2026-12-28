package de.derpvpclient.lostchapters.meteor;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class StarArrowItem extends ArrowItem {
	public StarArrowItem(Item.Properties props) {
		super(props);
	}

	@Override
	public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity owner, @Nullable ItemStack weapon) {
		return new StarArrow(level, owner, stack.copyWithCount(1), weapon);
	}

	@Override
	public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
		StarArrow arrow = new StarArrow(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
		arrow.pickup = AbstractArrow.Pickup.ALLOWED;
		return arrow;
	}
}

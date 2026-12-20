package de.derpvpclient.lostchapters.monster;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Salzskelett: verkrustet von Salz, seine Pfeile machen durstig und hungrig. */
public class SaltSkeleton extends Skeleton {
	public SaltSkeleton(EntityType<? extends SaltSkeleton> type, Level level) {
		super(type, level);
	}

	@Override
	protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
		AbstractArrow arrow = super.getArrow(projectile, power, weapon);
		if (arrow instanceof Arrow a) a.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300));
		return arrow;
	}
}

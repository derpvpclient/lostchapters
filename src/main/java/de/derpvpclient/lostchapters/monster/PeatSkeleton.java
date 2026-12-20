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

/** Torfskelett: seine Pfeile stecken voller Sumpfgas, wer getroffen wird, dem wird kurz übel. */
public class PeatSkeleton extends Skeleton {
	public PeatSkeleton(EntityType<? extends PeatSkeleton> type, Level level) {
		super(type, level);
	}

	@Override
	protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
		AbstractArrow arrow = super.getArrow(projectile, power, weapon);
		if (arrow instanceof Arrow a) a.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 140));
		return arrow;
	}
}

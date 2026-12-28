package de.derpvpclient.lostchapters.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Sternenpfeil: zieht eine Leuchtspur. Wo er stecken bleibt, ist es eine halbe Minute hell, getroffene Gegner leuchten kurz. */
public class StarArrow extends AbstractArrow {
	private static final int GLOWING_TICKS = 100;

	public StarArrow(EntityType<? extends StarArrow> type, Level level) {
		super(type, level);
	}

	StarArrow(Level level, LivingEntity owner, ItemStack stack, @Nullable ItemStack weapon) {
		super(MeteorItems.STAR_ARROW_ENTITY, owner, level, stack, weapon);
	}

	StarArrow(Level level, double x, double y, double z, ItemStack stack) {
		super(MeteorItems.STAR_ARROW_ENTITY, x, y, z, level, stack, null);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide() || this.isInGround()) return;
		Vec3 step = this.getDeltaMovement();
		for (int i = 0; i < 3; i++) {
			Vec3 p = this.position().subtract(step.scale(i / 3.0));
			this.level().addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 0, 0, 0);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		super.onHitBlock(hit);
		if (!(this.level() instanceof ServerLevel level)) return;
		BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
		if (level.getBlockState(pos).isAir()) level.setBlockAndUpdate(pos, MeteorItems.STAR_GLOW.defaultBlockState());
	}

	@Override
	protected void doPostHurtEffects(LivingEntity mob) {
		super.doPostHurtEffects(mob);
		mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOWING_TICKS), this.getEffectSource());
	}

	@Override
	protected ItemStack getDefaultPickupItem() {
		return new ItemStack(MeteorItems.STAR_ARROW);
	}
}

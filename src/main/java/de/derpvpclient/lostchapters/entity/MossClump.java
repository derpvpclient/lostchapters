package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** Moosbrocken, den der Moorwächter wirft: Schaden, Verlangsamung, kurz Blindheit; auf dem Boden bleibt Moosteppich liegen. */
public class MossClump extends ThrowableBallProjectile {
	public MossClump(EntityType<? extends MossClump> type, Level level) {
		super(type, level);
	}

	public MossClump(Level level, LivingEntity owner) {
		super(ModEntities.MOSS_CLUMP, owner, level, new ItemStack(Items.MOSS_BLOCK));
	}

	@Override
	protected Item getDefaultItem() {
		return Items.MOSS_BLOCK;
	}

	@Override
	protected int getDamage(EntityHitResult hitResult) {
		return 5;
	}

	@Override
	protected void onHitEntity(EntityHitResult hitResult) {
		super.onHitEntity(hitResult);
		if (hitResult.getEntity() instanceof LivingEntity target && !(target instanceof BogWarden)) {
			target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1), this.getOwner());
			target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0), this.getOwner());
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hitResult) {
		super.onHitBlock(hitResult);
		BlockPos above = hitResult.getBlockPos().relative(hitResult.getDirection());
		if (this.level() instanceof ServerLevel level && level.getBlockState(above).isAir()
			&& Blocks.MOSS_CARPET.defaultBlockState().canSurvive(level, above)) {
			level.setBlockAndUpdate(above, Blocks.MOSS_CARPET.defaultBlockState());
		}
	}

	@Override
	protected void onHit(net.minecraft.world.phys.HitResult hitResult) {
		super.onHit(hitResult);
		if (!this.level().isClientSide()) this.discard();
	}
}

package de.derpvpclient.lostchapters.shroom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Sporenbeutel: geworfen platzt er zu einer Wolke, die vergiftet und langsam macht. Beute von Morchelschreck und Schleierling. */
public class SporePouchItem extends Item {
	public SporePouchItem(Item.Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		if (level instanceof ServerLevel server) Projectile.spawnProjectileFromRotation(Thrown::new, server, stack, player, 0.0F, 1.2F, 1.0F);
		player.getCooldowns().addCooldown(stack, 20);
		player.awardStat(Stats.ITEM_USED.get(this));
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}

	/** Der fliegende Beutel. */
	public static class Thrown extends ThrowableBallProjectile {
		public Thrown(EntityType<? extends Thrown> type, Level level) {
			super(type, level);
		}

		public Thrown(Level level, LivingEntity owner, ItemStack stack) {
			super(ShroomMobs.SPORE_POUCH_PROJECTILE, owner, level, stack);
		}

		@Override
		protected Item getDefaultItem() {
			return ShroomMobs.SPORE_POUCH;
		}

		@Override
		protected int getDamage(EntityHitResult hit) {
			return 0;
		}

		@Override
		protected void onHit(HitResult hit) {
			super.onHit(hit);
			if (this.level() instanceof ServerLevel level) {
				ShroomMobs.sporeCloud(level, hit.getLocation(), this.getOwner() instanceof LivingEntity owner ? owner : null, true);
				level.playSound(null, this.blockPosition(), ShroomMobs.VEILCAP_PUFF, SoundSource.NEUTRAL, 1.0F, 1.2F);
			}
		}
	}
}

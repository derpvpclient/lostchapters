package de.derpvpclient.lostchapters.volcano;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Magmahammer: die Waffe des Kraterfürsten. Jeder Treffer setzt in Brand. Rechtsklick schlägt ihn in den Boden:
 * eine Druckwelle aus Glut schleudert Gegner im Umkreis hoch und lässt Feuer zurück.
 */
public class MagmaHammerItem extends Item {
	public MagmaHammerItem(Properties properties) {
		super(properties);
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
		super.postHurtEnemy(stack, mob, attacker);
		mob.igniteForSeconds(5.0F);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			shockwave(server, player, player.position(), 6.0, 7.0F);
			stack.hurtAndBreak(3, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		}
		player.getCooldowns().addCooldown(stack, 100);
		return InteractionResult.SUCCESS;
	}

	/** Druckwelle um center; auch der Kraterfürst stampft damit. */
	public static void shockwave(ServerLevel level, LivingEntity owner, Vec3 center, double radius, float damage) {
		level.playSound(null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
		for (int i = 0; i < 40; i++) {
			double a = i * Math.PI * 2 / 40;
			for (double r = 1.5; r <= radius; r += 1.5)
				level.sendParticles(ParticleTypes.FLAME, center.x + Math.cos(a) * r, center.y + 0.2, center.z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.01);
		}
		level.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.5, center.z, 30, radius / 3, 0.3, radius / 3, 0.0);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius, 3, radius),
			e -> e != owner && e.isAlive() && e.distanceToSqr(center) <= radius * radius && !(e instanceof Player p && p.isSpectator()))) {
			e.hurtServer(level, owner instanceof Player p ? owner.damageSources().playerAttack(p) : owner.damageSources().mobAttack(owner), damage);
			e.igniteForSeconds(4.0F);
			Vec3 out = e.position().subtract(center).normalize();
			e.setDeltaMovement(out.x * 0.8, 0.8, out.z * 0.8);
			e.needsSync = true;
		}
		// Ein paar Flammen bleiben am Boden.
		for (int i = 0; i < 6; i++) {
			BlockPos pos = BlockPos.containing(center.x + level.getRandom().nextInt(9) - 4, center.y, center.z + level.getRandom().nextInt(9) - 4);
			if (level.getBlockState(pos).isAir() && BaseFireBlock.canBePlacedAt(level, pos, net.minecraft.core.Direction.UP))
				level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
		}
	}
}

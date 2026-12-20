package de.derpvpclient.lostchapters.coast;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Gezeitenklinge: die Waffe des Flutkönigs. Ein breites Schwert aus Meerglas an einem Treibholzgriff.
 * Im Wasser oder im Regen schlägt sie härter zu. Rechtsklick schickt eine Welle los, die Gegner mitreißt.
 */
public class TideBladeItem extends Item {
	private static final float WET_BONUS = 4.0F;

	public TideBladeItem(Properties properties) {
		super(properties);
	}

	@Override
	public float getAttackDamageBonus(Entity victim, float damage, DamageSource source) {
		return source.getEntity() instanceof LivingEntity attacker && attacker.isInWaterOrRain() ? WET_BONUS : 0.0F;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(player, player.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.5F, 0.6F);
		if (level instanceof ServerLevel server) {
			Vec3 dir = new Vec3(player.getLookAngle().x, 0, player.getLookAngle().z).normalize();
			List<Entity> hit = new ArrayList<>();
			for (int step = 1; step <= 8; step++) {
				Vec3 p = player.position().add(dir.scale(step * 1.1));
				server.sendParticles(ParticleTypes.SPLASH, p.x, p.y + 0.5, p.z, 20, 0.6, 0.3, 0.6, 0.2);
				server.sendParticles(ParticleTypes.BUBBLE_POP, p.x, p.y + 0.4, p.z, 4, 0.5, 0.2, 0.5, 0.02);
				for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.2, 1.4, 1.2), e -> e != player && !hit.contains(e))) {
					hit.add(e);
					e.hurtServer(server, player.damageSources().playerAttack(player), 6.0F);
					e.setDeltaMovement(dir.x * 1.2, 0.45, dir.z * 1.2);
					e.needsSync = true;
					e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), player);
				}
			}
			stack.hurtAndBreak(2, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		}
		player.getCooldowns().addCooldown(stack, 80);
		return InteractionResult.SUCCESS;
	}
}

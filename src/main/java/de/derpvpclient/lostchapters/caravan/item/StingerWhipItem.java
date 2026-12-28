package de.derpvpclient.lostchapters.caravan.item;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanAdvancements;
import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Stachelpeitsche: reicht zwei Blöcke weiter als ein Schwert, macht weniger Schaden und schlägt dem Getroffenen die Waffe aus der Hand. */
public class StingerWhipItem extends Item {
	private static final int DISARM_PAUSE = 160;

	public StingerWhipItem(Properties properties) {
		super(properties);
	}

	public static Properties properties() {
		return new Properties().durability(420).repairable(CaravanItems.SCORPION_STINGER).enchantable(12).attributes(ItemAttributeModifiers.builder()
			.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 3.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.6, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(Ids.of("stinger_whip_reach"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.build());
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!(target.level() instanceof ServerLevel level)) return;
		level.playSound(null, target.blockPosition(), CaravanSounds.WHIP, SoundSource.PLAYERS, 0.9F, 0.95F + level.getRandom().nextFloat() * 0.1F);
		if (!(attacker instanceof Player player) || player.getCooldowns().isOnCooldown(stack)) return;
		ItemStack weapon = target.getMainHandItem();
		if (weapon.isEmpty() || target instanceof Player p && !player.canHarmPlayer(p)) return;
		target.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		ItemEntity dropped = new ItemEntity(level, target.getX(), target.getEyeY() - 0.4, target.getZ(), weapon.copy());
		dropped.setDeltaMovement(player.position().subtract(target.position()).normalize().scale(0.25).add(0, 0.25, 0));
		dropped.setPickUpDelay(20);
		level.addFreshEntity(dropped);
		player.getCooldowns().addCooldown(stack, DISARM_PAUSE);
		if (player instanceof ServerPlayer sp) CaravanAdvancements.award(sp, "dusted_off");
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
	}
}

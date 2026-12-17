package de.derpvpclient.lostchapters.item;

import de.derpvpclient.lostchapters.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Herz des Moores, die Beute des Moorwächters. In der Zweithand: Regeneration in Moor-Biomen, und man sinkt nirgends
 * im Moorboden ein (siehe BogSoilBlock).
 */
public class HeartOfTheBogItem extends Item {
	public HeartOfTheBogItem(Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		if (slot != EquipmentSlot.OFFHAND || !(owner instanceof LivingEntity living) || level.getGameTime() % 40 != 0) return;
		if (level.getBiome(owner.blockPosition()).is(ModTags.IS_MOOR)) {
			living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
		}
	}
}

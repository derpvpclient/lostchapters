package de.derpvpclient.lostchapters.meteor;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Sternenkompass: zeigt zum nächsten Meteoriten mit Sternensplittern. Gibt es keinen, dreht sich die Nadel. */
public class StarCompassItem extends Item {
	public StarCompassItem(Item.Properties props) {
		super(props);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		if (level.getGameTime() % 20 != 0) return;
		BlockPos nearest = level.dimension() == Level.OVERWORLD ? MeteorImpacts.of(level).nearest(level, owner.blockPosition()) : null;
		LodestoneTracker target = new LodestoneTracker(Optional.ofNullable(nearest).map(p -> GlobalPos.of(Level.OVERWORLD, p)), false);
		if (!target.equals(stack.get(DataComponents.LODESTONE_TRACKER))) stack.set(DataComponents.LODESTONE_TRACKER, target);
	}
}

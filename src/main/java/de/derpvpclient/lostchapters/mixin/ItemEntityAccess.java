package de.derpvpclient.lostchapters.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Alter eines liegenden Gegenstands: Hagelkörner sollen schneller schmelzen als andere Dinge. */
@Mixin(ItemEntity.class)
public interface ItemEntityAccess {
	@Accessor("age")
	void lostchapters$setAge(int age);
}

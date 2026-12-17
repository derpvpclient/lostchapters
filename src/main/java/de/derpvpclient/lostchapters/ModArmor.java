package de.derpvpclient.lostchapters;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Moorstiefel aus Biberfell: halten auf Moorboden oben, mit Biberfell zu reparieren. */
public final class ModArmor {
	public static final TagKey<Item> REPAIRS_BOG_BOOTS = TagKey.create(Registries.ITEM, Ids.of("repairs_bog_boots"));
	public static final ResourceKey<EquipmentAsset> BOG_BOOTS_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Ids.of("bog_boots"));
	public static final ArmorMaterial BEAVER_PELT = new ArmorMaterial(
		9, ArmorMaterials.makeDefense(2, 0, 0, 0, 0), 14, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, REPAIRS_BOG_BOOTS, BOG_BOOTS_ASSET);

	private ModArmor() {
	}
}

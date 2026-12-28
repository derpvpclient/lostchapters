package de.derpvpclient.lostchapters.meteor;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Was man außer Blöcken aus Sternensplittern macht: Sternenpfeil, Sternenkompass und leuchtende Rüstungsverzierung. */
public final class MeteorItems {
	private MeteorItems() {}

	/** Diese beiden Verzierungen leuchten im Dunkeln (siehe GlowingTrimMixin). */
	public static final ResourceKey<TrimMaterial> STAR_TRIM = ResourceKey.create(Registries.TRIM_MATERIAL, Ids.of("star"));
	public static final ResourceKey<TrimMaterial> PURPLE_STAR_TRIM = ResourceKey.create(Registries.TRIM_MATERIAL, Ids.of("purple_star"));

	public static final EntityType<StarArrow> STAR_ARROW_ENTITY = arrowType();
	public static final Item STAR_ARROW = Meteors.item("star_arrow", p -> new StarArrowItem(p.dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.DEFAULT_PROJECTILE)));
	public static final Item STAR_COMPASS = Meteors.item("star_compass", p -> new StarCompassItem(p.stacksTo(1)));
	/** Kein Gegenstand, nur das Licht am gelandeten Pfeil. */
	public static final Block STAR_GLOW = Registry.register(BuiltInRegistries.BLOCK, Ids.of("star_glow"), new StarGlowBlock(BlockBehaviour.Properties.of()
		.setId(ResourceKey.create(Registries.BLOCK, Ids.of("star_glow"))).replaceable().noCollision().noLootTable().noOcclusion().lightLevel(s -> 14)));

	private static EntityType<StarArrow> arrowType() {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of("star_arrow"));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder.<StarArrow>of(StarArrow::new, MobCategory.MISC)
			.noLootTable().sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20).build(key));
	}

	static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(out -> out.accept(STAR_ARROW));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(out -> out.accept(STAR_COMPASS));
	}
}

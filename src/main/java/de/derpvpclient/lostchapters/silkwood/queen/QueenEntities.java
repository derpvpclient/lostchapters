package de.derpvpclient.lostchapters.silkwood.queen;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Die Königin der Nacht, ihre Falter und ihre Fäden. Modelle aus tools/silkwood-queen-textures.py, Beute aus tools/silkwood-queen-data.js. */
public final class QueenEntities {
	private QueenEntities() {}

	public static final EntityType<NightQueen> NIGHT_QUEEN = register("night_queen",
		EntityType.Builder.of(NightQueen::new, MobCategory.MONSTER).sized(2.6F, 5.0F).eyeHeight(4.3F).clientTrackingRange(10).updateInterval(1).fireImmune());
	public static final EntityType<NightMoth> NIGHT_MOTH = register("night_moth", EntityType.Builder.of(NightMoth::new, MobCategory.MONSTER).sized(0.7F, 0.6F).eyeHeight(0.35F).clientTrackingRange(8).updateInterval(2));
	public static final EntityType<SilkThread> SILK_THREAD = register("silk_thread", EntityType.Builder.<SilkThread>of(SilkThread::new, MobCategory.MISC).noLootTable().noSave().noSummon().sized(0.3F, 0.3F).clientTrackingRange(8).updateInterval(20));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(NIGHT_QUEEN, NightQueen.createAttributes());
		FabricDefaultAttributeRegistry.register(NIGHT_MOTH, NightMoth.createAttributes());
		SilkItems.register("night_queen_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(NIGHT_QUEEN));
		SilkItems.register("night_moth_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(NIGHT_MOTH));
	}
}

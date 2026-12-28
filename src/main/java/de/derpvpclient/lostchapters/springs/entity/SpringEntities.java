package de.derpvpclient.lostchapters.springs.entity;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;

/** Marderhund und schwebende Papierlaterne. */
public final class SpringEntities {
	private SpringEntities() {}

	public static final EntityType<Tanuki> TANUKI = register("tanuki", EntityType.Builder.of(Tanuki::new, MobCategory.CREATURE).sized(0.7F, 0.8F).eyeHeight(0.6F).clientTrackingRange(10));
	public static final EntityType<FloatingLantern> FLOATING_LANTERN = register("floating_lantern", EntityType.Builder.<FloatingLantern>of(FloatingLantern::new, MobCategory.MISC).sized(0.65F, 0.8F).eyeHeight(0.1F).fireImmune().clientTrackingRange(12).updateInterval(3));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(TANUKI, Tanuki.createAttributes());
		SpawnPlacements.register(TANUKI, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
	}
}

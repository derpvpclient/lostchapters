package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.entity.Ammonite;
import de.derpvpclient.lostchapters.deadsea.entity.FishboneSkeleton;
import de.derpvpclient.lostchapters.deadsea.entity.Leviathan;
import de.derpvpclient.lostchapters.deadsea.entity.PickledPiglin;
import de.derpvpclient.lostchapters.deadsea.entity.ReefMoray;
import de.derpvpclient.lostchapters.deadsea.entity.SaltRay;
import de.derpvpclient.lostchapters.deadsea.entity.Saltling;
import de.derpvpclient.lostchapters.deadsea.entity.ThrownHarpoon;
import java.util.List;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tiere und Gegner des Nether-Updates. Modelle in client/deadsea, Beute und Spawns in tools/deadsea-worldgen.js. */
public final class DeadSeaEntities {
	private DeadSeaEntities() {}

	public static final EntityType<SaltRay> SALT_RAY = mob("salt_ray", EntityType.Builder.of(SaltRay::new, MobCategory.CREATURE).sized(1.6F, 0.8F).eyeHeight(0.6F).passengerAttachments(0.95F).clientTrackingRange(10).fireImmune());
	public static final EntityType<Ammonite> AMMONITE = mob("ammonite", EntityType.Builder.of(Ammonite::new, MobCategory.CREATURE).sized(0.95F, 1.25F).eyeHeight(0.45F).clientTrackingRange(8).fireImmune());
	public static final EntityType<Saltling> SALTLING = mob("saltling", EntityType.Builder.of(Saltling::new, MobCategory.MONSTER).sized(0.85F, 1.1F).eyeHeight(0.5F).clientTrackingRange(8).fireImmune());
	public static final EntityType<PickledPiglin> PICKLED_PIGLIN = mob("pickled_piglin", EntityType.Builder.of(PickledPiglin::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.79F).clientTrackingRange(8));
	public static final EntityType<ReefMoray> REEF_MORAY = mob("reef_moray", EntityType.Builder.of(ReefMoray::new, MobCategory.MONSTER).sized(1.5F, 0.9F).eyeHeight(0.7F).clientTrackingRange(8).fireImmune());
	public static final EntityType<FishboneSkeleton> FISHBONE_SKELETON = mob("fishbone_skeleton", EntityType.Builder.of(FishboneSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8).fireImmune());

	public static final EntityType<Leviathan> LEVIATHAN = mob("leviathan", EntityType.Builder.of(Leviathan::new, MobCategory.MONSTER).sized(4.6F, 3.2F).eyeHeight(2.0F).clientTrackingRange(10).updateInterval(1).fireImmune());
	public static final EntityType<ThrownHarpoon> THROWN_HARPOON = register("thrown_harpoon", EntityType.Builder.<ThrownHarpoon>of(ThrownHarpoon::new, MobCategory.MISC).noLootTable().noSave().noSummon().sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(1).fireImmune());

	private static <T extends Mob> EntityType<T> mob(String name, EntityType.Builder<T> builder) {
		EntityType<T> type = register(name, builder);
		DeadSeaItems.register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	/** Alles hier lebt auf dem Meeresboden, bei jedem Licht. */
	private static boolean onSeabed(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getBlockState(pos.below()).is(DeadSeaTags.SEABED) || EntitySpawnReason.isSpawner(reason);
	}

	private static boolean monsterOnSeabed(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getDifficulty() != Difficulty.PEACEFUL && onSeabed(type, level, reason, pos, random);
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(SALT_RAY, SaltRay.createAttributes());
		FabricDefaultAttributeRegistry.register(AMMONITE, Ammonite.createAttributes());
		FabricDefaultAttributeRegistry.register(SALTLING, Saltling.createAttributes());
		FabricDefaultAttributeRegistry.register(PICKLED_PIGLIN, PickledPiglin.createAttributes());
		FabricDefaultAttributeRegistry.register(REEF_MORAY, ReefMoray.createAttributes());
		FabricDefaultAttributeRegistry.register(FISHBONE_SKELETON, Skeleton.createAttributes());
		FabricDefaultAttributeRegistry.register(LEVIATHAN, Leviathan.createAttributes());
		for (EntityType<? extends Animal> type : List.of(SALT_RAY, AMMONITE))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DeadSeaEntities::onSeabed);
		for (EntityType<? extends Monster> type : List.of(SALTLING, PICKLED_PIGLIN, REEF_MORAY, FISHBONE_SKELETON))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DeadSeaEntities::monsterOnSeabed);
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel server) Saltling.disturb(server, pos, player);
		});
	}
}

package de.derpvpclient.lostchapters.silkwood.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.SilkTags;
import de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlock;
import de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlockEntity;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tiere und Gegner des Seidenwalds mit ihren Items. Modelle in client/silkwood, Beute und Tags in tools/silkwood-mob-data.js. */
public final class SilkMobs {
	private SilkMobs() {}

	// --- Beute ---
	public static final Item RAW_SILKWORM = SilkItems.food("raw_silkworm", 2, 0.3F);
	public static final Item COOKED_SILKWORM = SilkItems.food("cooked_silkworm", 5, 0.6F);
	public static final Item RAW_MOTH = SilkItems.food("raw_moth", 2, 0.3F);
	public static final Item COOKED_MOTH = SilkItems.food("cooked_moth", 5, 0.6F);
	public static final Item RAW_BEETLE = SilkItems.food("raw_beetle", 3, 0.3F);
	public static final Item COOKED_BEETLE = SilkItems.food("cooked_beetle", 7, 0.8F);
	/** Flügelstaub: lässt Pflanzen wachsen wie Knochenmehl. */
	public static final Item WING_DUST = SilkItems.register("wing_dust", BoneMealItem::new, new Item.Properties());
	/** Finsterstaub: tönt Glas und ergibt schwarzen Farbstoff. */
	public static final Item DARK_DUST = SilkItems.register("dark_dust", Item::new, new Item.Properties());
	/** Flügeldecke eines Käfers: flickt Elytren oder schmückt sie. */
	public static final Item WING_CASE = SilkItems.register("wing_case", Item::new, new Item.Properties());

	// --- Ausgesaugte Lampe ---
	public static final Block DRAINED_LAMP = VolcanoBlocks.registerNoItem("drained_lamp", DrainedLampBlock::new,
		BlockBehaviour.Properties.of().strength(0.3F).noOcclusion().dynamicShape().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false));
	public static final BlockEntityType<DrainedLampBlockEntity> DRAINED_LAMP_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ids.of("drained_lamp"),
		FabricBlockEntityTypeBuilder.create(DrainedLampBlockEntity::new, DRAINED_LAMP).build());

	// --- Tiere ---
	public static final EntityType<Silkworm> SILKWORM = mob("silkworm", EntityType.Builder.of(Silkworm::new, MobCategory.CREATURE).sized(1.2F, 1.0F).eyeHeight(0.6F).clientTrackingRange(8));
	public static final EntityType<MoonMoth> MOON_MOTH = mob("moon_moth", EntityType.Builder.of(MoonMoth::new, MobCategory.CREATURE).sized(0.8F, 0.6F).eyeHeight(0.35F).clientTrackingRange(8));
	public static final EntityType<BallBeetle> BALL_BEETLE = mob("ball_beetle", EntityType.Builder.of(BallBeetle::new, MobCategory.CREATURE).sized(1.3F, 1.0F).eyeHeight(0.5F).clientTrackingRange(8));

	// --- Gegner ---
	public static final EntityType<LightEater> LIGHT_EATER = mob("light_eater", EntityType.Builder.of(LightEater::new, MobCategory.MONSTER).sized(1.1F, 1.1F).eyeHeight(0.75F).clientTrackingRange(8));
	public static final EntityType<SilkSpinner> SILK_SPINNER = mob("silk_spinner", EntityType.Builder.of(SilkSpinner::new, MobCategory.MONSTER).sized(0.95F, 1.1F).eyeHeight(0.4F).clientTrackingRange(8));
	public static final EntityType<EmptyHusk> EMPTY_HUSK = mob("empty_husk", EntityType.Builder.of(EmptyHusk::new, MobCategory.MONSTER).sized(0.95F, 2.4F).eyeHeight(2.0F).clientTrackingRange(8));
	public static final EntityType<ShroudedEnderman> SHROUDED_ENDERMAN = mob("shrouded_enderman",
		EntityType.Builder.of(ShroudedEnderman::new, MobCategory.MONSTER).sized(0.6F, 2.9F).eyeHeight(2.55F).passengerAttachments(2.80625F).clientTrackingRange(8));

	private static <T extends Mob> EntityType<T> mob(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
		SilkItems.register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	private static boolean onSilkGround(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		BlockState below = level.getBlockState(pos.below());
		return below.is(SilkTags.SILK_GROUND) || below.is(Blocks.END_STONE) || EntitySpawnReason.isSpawner(reason);
	}

	/** Gegner bei jedem Licht: im End ist es überall gleich dunkel, und Licht lockt sie sogar an. */
	private static boolean monsterOnSilkGround(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getDifficulty() != Difficulty.PEACEFUL && onSilkGround(type, level, reason, pos, random);
	}

	public static void init() {
		SilkMobSounds.init();
		FabricDefaultAttributeRegistry.register(SILKWORM, Silkworm.createAttributes());
		FabricDefaultAttributeRegistry.register(MOON_MOTH, MoonMoth.createAttributes());
		FabricDefaultAttributeRegistry.register(BALL_BEETLE, BallBeetle.createAttributes());
		FabricDefaultAttributeRegistry.register(LIGHT_EATER, LightEater.createAttributes());
		FabricDefaultAttributeRegistry.register(SILK_SPINNER, SilkSpinner.createAttributes());
		FabricDefaultAttributeRegistry.register(EMPTY_HUSK, EmptyHusk.createAttributes());
		FabricDefaultAttributeRegistry.register(SHROUDED_ENDERMAN, ShroudedEnderman.createAttributes());
		for (EntityType<? extends Animal> type : List.of(SILKWORM, MOON_MOTH, BALL_BEETLE))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SilkMobs::onSilkGround);
		for (EntityType<? extends Monster> type : List.of(LIGHT_EATER, SILK_SPINNER, EMPTY_HUSK, SHROUDED_ENDERMAN))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SilkMobs::monsterOnSilkGround);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> List.of(RAW_SILKWORM, COOKED_SILKWORM, RAW_MOTH, COOKED_MOTH, RAW_BEETLE, COOKED_BEETLE).forEach(out::accept));
		DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Items.ELYTRA,
			b -> b.set(DataComponents.REPAIRABLE, new Repairable(HolderSet.direct(Items.PHANTOM_MEMBRANE.builtInRegistryHolder(), WING_CASE.builtInRegistryHolder())))));
	}
}

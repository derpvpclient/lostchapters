package de.derpvpclient.lostchapters.prehistoric;

import de.derpvpclient.lostchapters.Ids;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Urzeittal: Teer, Baumfarn-Wedel, Bernstein und die Riesenlibelle. Biom und Welt als Daten (tools/prehistoric-worldgen.js). */
public final class PrehistoricSetup {
	private PrehistoricSetup() {}

	public static final Block TAR = register("tar", TarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.6F).sound(BlockSoundSets.MUD).speedFactor(0.4F).jumpFactor(0.5F).noOcclusion());
	public static final Block FERN_FROND = register("fern_frond", p -> new TintedParticleLeavesBlock(0.01F, p),
		BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES).mapColor(MapColor.PLANT));
	public static final Block AMBER_ORE = register("amber_ore", p -> new DropExperienceBlock(UniformInt.of(1, 3), p),
		BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA).requiresCorrectToolForDrops());

	public static final EntityType<Meganeura> MEGANEURA = registerEntity("meganeura",
		EntityType.Builder.of(Meganeura::new, MobCategory.AMBIENT).sized(1.2F, 0.5F).eyeHeight(0.25F).clientTrackingRange(10));
	public static final Item MEGANEURA_SPAWN_EGG = registerItem("meganeura_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(MEGANEURA));

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
		registerItem(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()), new Item.Properties());
		de.derpvpclient.lostchapters.ModBlocks.CREATIVE.add(block);
		return block;
	}

	private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}

	private static <T extends net.minecraft.world.entity.Mob> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("giant_fern"), PrehistoricFeatures.GiantFern.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("tar_pit"), PrehistoricFeatures.TarPit.CODEC);
		FabricDefaultAttributeRegistry.register(MEGANEURA, Meganeura.createAttributes());
		net.minecraft.world.entity.SpawnPlacements.register(MEGANEURA, net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (t, l, r, p, rnd) -> true);
	}
}

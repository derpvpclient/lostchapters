package de.derpvpclient.lostchapters.shroom;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Riesenpilzwald: Leuchtpilz (wächst mit Knochenmehl zum Riesen-Leuchtpilz) und sein Hutblock. Biom und Welt als Daten (tools/shroom-worldgen.js). */
public final class ShroomSetup {
	private ShroomSetup() {}

	public static final ResourceKey<Feature> GIANT_GLOWCAP = ResourceKey.create(Registries.FEATURE, Ids.of("giant_glowcap"));

	public static final Block GLOWCAP_BLOCK = register("glowcap_block", HugeMushroomBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.2F).sound(BlockSoundSets.WOOD).lightLevel(s -> 10).ignitedByLava());
	public static final Block GLOWSHROOM = register("glowshroom", p -> new MushroomBlock(GIANT_GLOWCAP, p),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS)
			.lightLevel(s -> 7).pushReaction(PushReaction.POPPED));
	public static final Block POTTED_GLOWSHROOM = registerBlock("potted_glowshroom", p -> new FlowerPotBlock(GLOWSHROOM, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().lightLevel(s -> 7).pushReaction(PushReaction.POPPED));

	private static Block registerBlock(String name, java.util.function.Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	private static Block register(String name, java.util.function.Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		Block block = registerBlock(name, factory, props);
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
		return block;
	}

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("giant_mushroom"), GiantMushroomFeature.CODEC);
		ShroomMobs.init();
		de.derpvpclient.lostchapters.ModBlocks.CREATIVE.add(GLOWSHROOM);
		de.derpvpclient.lostchapters.ModBlocks.CREATIVE.add(GLOWCAP_BLOCK);
	}
}

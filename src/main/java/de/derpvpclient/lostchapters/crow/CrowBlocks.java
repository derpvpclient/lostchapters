package de.derpvpclient.lostchapters.crow;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.crow.block.CrowNestBlock;
import de.derpvpclient.lostchapters.crow.block.CrowNestBlockEntity;
import de.derpvpclient.lostchapters.crow.block.WildGrainBlock;
import de.derpvpclient.lostchapters.crow.block.WindChimeBlock;
import de.derpvpclient.lostchapters.crow.block.WindChimeBlockEntity;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamily;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Krähenfelder-Updates. */
public final class CrowBlocks {
	private CrowBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	public static final Block WILD_GRAIN = register("wild_grain", WildGrainBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));

	public static final Block STRAW_THATCH = register("straw_thatch", Block::new, thatch());
	public static final Block STRAW_THATCH_STAIRS = register("straw_thatch_stairs", p -> new StairBlock(STRAW_THATCH.defaultBlockState(), p), thatch());
	public static final Block STRAW_THATCH_SLAB = register("straw_thatch_slab", SlabBlock::new, thatch());
	public static final BlockFamily THATCH = new BlockFamily.Builder(STRAW_THATCH).stairs(STRAW_THATCH_STAIRS).slab(STRAW_THATCH_SLAB).getFamily();

	public static final Block CROW_NEST = register("crow_nest", CrowNestBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.4F).noOcclusion().sound(BlockSoundSets.GRASS).ignitedByLava());
	public static final BlockEntityType<CrowNestBlockEntity> NEST_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ids.of("crow_nest"),
		FabricBlockEntityTypeBuilder.create(CrowNestBlockEntity::new, CROW_NEST).build());

	public static final Block BAMBOO_WIND_CHIME = chime("bamboo", MapColor.PLANT, BlockSoundSets.BAMBOO_WOOD);
	public static final Block COPPER_WIND_CHIME = chime("copper", MapColor.COLOR_ORANGE, BlockSoundSets.COPPER);
	public static final Block AMETHYST_WIND_CHIME = chime("amethyst", MapColor.COLOR_PURPLE, BlockSoundSets.AMETHYST_CLUSTER);
	public static final BlockEntityType<WindChimeBlockEntity> CHIME_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ids.of("wind_chime"),
		FabricBlockEntityTypeBuilder.create(WindChimeBlockEntity::new, BAMBOO_WIND_CHIME, COPPER_WIND_CHIME, AMETHYST_WIND_CHIME).build());

	private static BlockBehaviour.Properties thatch() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5F).sound(BlockSoundSets.GRASS).ignitedByLava();
	}

	private static Block chime(String material, MapColor color, ResourceKey<BlockSoundSet> sound) {
		return register(material + "_wind_chime", p -> new WindChimeBlock(material, p),
			BlockBehaviour.Properties.of().mapColor(color).strength(0.4F).noOcclusion().noCollision().sound(sound).pushReaction(PushReaction.POPPED));
	}

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}

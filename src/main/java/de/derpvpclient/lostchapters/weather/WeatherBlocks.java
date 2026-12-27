package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import de.derpvpclient.lostchapters.weather.block.AntlersBlock;
import de.derpvpclient.lostchapters.weather.block.FreshSnowBlock;
import de.derpvpclient.lostchapters.weather.block.PuddleBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.weather.block.WeatherGlassBlock;
import de.derpvpclient.lostchapters.weather.block.WeatherVaneBlock;
import de.derpvpclient.lostchapters.weather.block.WindBlockEntity;
import de.derpvpclient.lostchapters.weather.block.WindmillSailsBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Wetter-Updates. Texturen malt tools/weather-textures.py, Modelle schreibt tools/weather-models.py. */
public final class WeatherBlocks {
	private WeatherBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	// --- Legt das Wetter hin ---
	public static final Block FRESH_SNOW = VolcanoBlocks.registerNoItem("fresh_snow", FreshSnowBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).replaceable().forceSolidOff().randomTicks().strength(0.1F).requiresCorrectToolForDrops()
			.noOcclusion().sound(BlockSoundSets.SNOW).pushReaction(PushReaction.POPPED));
	public static final Block PUDDLE = VolcanoBlocks.registerNoItem("puddle", PuddleBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollision().instabreak().randomTicks().noLootTable().noOcclusion()
			.sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));

	// --- Hagel ---
	/** Heller Baustein aus gepressten Hagelkörnern. Schmilzt nicht und ist nicht glatt. */
	public static final Block HAIL_BLOCK = register("hail_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.ICE).instrument(NoteBlockInstrument.CHIME).strength(0.8F).sound(BlockSoundSets.CALCITE));

	/** Abgeworfenes Geweih: Schmuck für die Wand, oder zu Knochenmehl zerstoßen. */
	public static final Block ANTLERS = register("antlers", AntlersBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.4F).noOcclusion().noCollision().sound(BlockSoundSets.BONE_BLOCK).pushReaction(PushReaction.POPPED));

	// --- Vorhersage ---
	/** Wetterhähne in den vier Farben des Kupfers, danach dieselben gewachst. */
	public static final List<Block> VANES = vanes(false), WAXED_VANES = vanes(true);
	public static final Block WEATHER_GLASS = register("weather_glass", WeatherGlassBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.5F).noOcclusion().sound(BlockSoundSets.GLASS));
	public static final Block WINDMILL_SAILS = register("windmill_sails", WindmillSailsBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).noOcclusion().sound(BlockSoundSets.WOOD).ignitedByLava());
	/** Alles, was sich im Wind dreht. */
	public static final BlockEntityType<WindBlockEntity> WIND = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ids.of("wind"),
		FabricBlockEntityTypeBuilder.create(WindBlockEntity::new, Stream.concat(Stream.of(WINDMILL_SAILS), Stream.concat(VANES.stream(), WAXED_VANES.stream())).toArray(Block[]::new)).build());

	private static List<Block> vanes(boolean waxed) {
		List<Block> list = new ArrayList<>();
		for (WeatherState age : WeatherState.values()) {
			String name = (waxed ? "waxed_" : "") + (age == WeatherState.UNAFFECTED ? "" : age.getSerializedName() + "_") + "weather_vane";
			list.add(register(name, p -> waxed ? new WeatherVaneBlock(age, p) : new WeatherVaneBlock.Weathering(age, p),
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).noOcclusion().sound(BlockSoundSets.COPPER).pushReaction(PushReaction.POPPED)));
		}
		return List.copyOf(list);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {
		for (int i = 0; i < 4; i++) {
			if (i < 3) OxidizableBlocksRegistry.registerNextStage(VANES.get(i), VANES.get(i + 1));
			OxidizableBlocksRegistry.registerWaxable(VANES.get(i), WAXED_VANES.get(i));
		}
	}
}

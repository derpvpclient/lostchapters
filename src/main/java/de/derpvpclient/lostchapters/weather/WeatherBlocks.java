package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import de.derpvpclient.lostchapters.weather.block.AntlersBlock;
import de.derpvpclient.lostchapters.weather.block.FreshSnowBlock;
import de.derpvpclient.lostchapters.weather.block.PuddleBlock;
import java.util.ArrayList;
import java.util.List;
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

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}

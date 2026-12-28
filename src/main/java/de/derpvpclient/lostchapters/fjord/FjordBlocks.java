package de.derpvpclient.lostchapters.fjord;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.block.RuneStoneBlock;
import de.derpvpclient.lostchapters.fjord.block.TrollMossBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Fjord-Updates. */
public final class FjordBlocks {
	private FjordBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	/** Trollmoos: liegt auf Felsen und auf Trollen. Rentiere sind verrückt danach. */
	public static final Block TROLL_MOSS = register("troll_moss", TrollMossBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1F).sound(BlockSoundSets.MOSS_CARPET).pushReaction(PushReaction.POPPED));
	/** Runenstein: leuchtet, sobald in der Nähe ein Troll wach ist. Trolle meiden ihn. */
	public static final Block RUNE_STONE = register("rune_stone", RuneStoneBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F).noOcclusion()
			.lightLevel(s -> s.getValue(RuneStoneBlock.LIT) ? 9 : 0).sound(BlockSoundSets.STONE).pushReaction(PushReaction.IMMOVEABLE));

	/** So findet ein Troll die Runensteine in seiner Nähe, ohne die Welt abzusuchen. */
	public static final ResourceKey<PoiType> RUNE_STONE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Ids.of("rune_stone"));
	static {
		PoiTypes.register(RUNE_STONE_POI, RUNE_STONE.getStateDefinition().getPossibleStates().stream().filter(s -> s.getValue(RuneStoneBlock.HALF) == DoubleBlockHalf.LOWER).collect(Collectors.toSet()), 0, 1);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}

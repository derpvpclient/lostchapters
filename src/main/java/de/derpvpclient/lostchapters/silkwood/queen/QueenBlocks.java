package de.derpvpclient.lostchapters.silkwood.queen;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Kokonlaterne und die Teile des Lichterkreises. */
public final class QueenBlocks {
	private QueenBlocks() {}

	/** Kokonlaterne: lockt Monster an und ruft im Lichterkreis die Königin der Nacht. */
	public static final Block COCOON_LANTERN = SilkBlocks.register("cocoon_lantern", LanternBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).forceSolidOn().strength(1.0f).sound(BlockSoundSets.LANTERN).lightLevel(s -> 15).noOcclusion().pushReaction(PushReaction.POPPED));
	/** Laterne des Lichterkreises: steht auf einem Pfahl, lässt sich anzünden. */
	public static final Block RING_LANTERN = SilkBlocks.register("ring_lantern", RedstoneLampBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(50.0f, 1200.0f).sound(BlockSoundSets.LANTERN).lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? 15 : 0).noOcclusion());
	/** Mondsockel in der Mitte des Kreises: hier stellt man die Kokonlaterne ab. */
	public static final Block MOON_DAIS = SilkBlocks.register("moon_dais", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(50.0f, 1200.0f).sound(BlockSoundSets.DEEPSLATE_TILES));

	public static void init() {}
}

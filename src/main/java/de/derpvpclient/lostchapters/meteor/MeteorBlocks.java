package de.derpvpclient.lostchapters.meteor;

import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.data.BlockFamily;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HangingRootsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Bau- und Dekoblöcke aus Meteorit und Sternensplittern, je einmal normal und einmal lila. */
public final class MeteorBlocks {
	private MeteorBlocks() {}

	/** Alle Bau- und Dekoblöcke einer Farbe. raw und shard sind Block und Splitter, aus denen sie gemacht werden. */
	public static final class Colour {
		public final Block raw;
		public final Item shard;
		public final Block polished, bricks, stairs, slab, wall, chiseled;
		public final Block tile, sky, glass, hangingStar;
		public final BlockFamily family;

		private Colour(String prefix, Block raw, Item shard, MapColor map) {
			this.raw = raw;
			this.shard = shard;
			this.polished = rock(prefix + "polished_meteorite", Block::new, map);
			this.bricks = rock(prefix + "meteorite_bricks", Block::new, map);
			this.stairs = rock(prefix + "meteorite_brick_stairs", p -> new StairBlock(this.bricks.defaultBlockState(), p), map);
			this.slab = rock(prefix + "meteorite_brick_slab", SlabBlock::new, map);
			this.wall = rock(prefix + "meteorite_brick_wall", WallBlock::new, map);
			this.chiseled = rock(prefix + "chiseled_meteorite_bricks", Block::new, map);
			this.tile = Meteors.block(prefix + "star_tile", StarTileBlock::new, stoneProps(map).lightLevel(s -> s.getValue(StarTileBlock.LIT) ? 12 : 0)
				.emissiveRendering(s -> s.getValue(StarTileBlock.LIT)));
			// Leuchtet kaum, wird aber immer voll hell gezeichnet: ein Stück Nachthimmel, das auch im Dunkeln funkelt.
			this.sky = Meteors.block(prefix + "night_sky_block", Block::new, stoneProps(map).lightLevel(s -> 4).emissiveRendering(s -> true));
			this.glass = Meteors.block(prefix + "star_glass", TransparentBlock::new, BlockBehaviour.Properties.of().mapColor(map).strength(0.3F).sound(BlockSoundSets.GLASS)
				.noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false));
			this.hangingStar = Meteors.block(prefix + "hanging_star", HangingRootsBlock::new, BlockBehaviour.Properties.of().mapColor(map).noCollision().instabreak()
				.sound(BlockSoundSets.GLASS).lightLevel(s -> 13));
			this.family = new BlockFamily.Builder(this.bricks).stairs(this.stairs).slab(this.slab).wall(this.wall).chiseled(this.chiseled).getFamily();
		}

		/** Alles, was eine Spitzhacke braucht und sich selbst fallen lässt (die Stufe zählt doppelt, siehe BlockLootGen). */
		public List<Block> stone() {
			return List.of(this.polished, this.bricks, this.stairs, this.slab, this.wall, this.chiseled, this.tile, this.sky);
		}
	}

	private static BlockBehaviour.Properties stoneProps(MapColor map) {
		return BlockBehaviour.Properties.of().mapColor(map).requiresCorrectToolForDrops().strength(3.0F, 9.0F).sound(BlockSoundSets.DEEPSLATE);
	}

	private static Block rock(String name, Function<BlockBehaviour.Properties, Block> factory, MapColor map) {
		return Meteors.block(name, factory, name.endsWith("_wall") ? stoneProps(map).forceSolidOn() : stoneProps(map));
	}

	public static final Colour BLUE = new Colour("", Meteors.METEORITE, Meteors.STAR_SHARD, MapColor.COLOR_BLACK);
	public static final Colour PURPLE = new Colour("purple_", Meteors.PURPLE_METEORITE, Meteors.PURPLE_STAR_SHARD, MapColor.COLOR_PURPLE);
	public static final List<Colour> ALL = List.of(BLUE, PURPLE);

	/** Der Sternennebel und der polierte Stein, der dazu passt. */
	public static final Block NEBULA = Meteors.block("nebula_block", NebulaBlock::new, stoneProps(MapColor.COLOR_PURPLE).lightLevel(s -> 6).emissiveRendering(s -> true));
	public static final Block NEBULA_STONE = rock("polished_nebula_stone", Block::new, MapColor.COLOR_PURPLE);
	public static final Block NEBULA_STAIRS = rock("polished_nebula_stone_stairs", p -> new StairBlock(NEBULA_STONE.defaultBlockState(), p), MapColor.COLOR_PURPLE);
	public static final Block NEBULA_SLAB = rock("polished_nebula_stone_slab", SlabBlock::new, MapColor.COLOR_PURPLE);
	public static final Block NEBULA_WALL = rock("polished_nebula_stone_wall", WallBlock::new, MapColor.COLOR_PURPLE);
	public static final BlockFamily NEBULA_FAMILY = new BlockFamily.Builder(NEBULA_STONE).stairs(NEBULA_STAIRS).slab(NEBULA_SLAB).wall(NEBULA_WALL).getFamily();
	public static final List<Block> NEBULA_ALL = List.of(NEBULA, NEBULA_STONE, NEBULA_STAIRS, NEBULA_SLAB, NEBULA_WALL);

	static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> NEBULA_ALL.forEach(out::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> ALL.forEach(c -> c.stone().forEach(out::accept)));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS).register(out -> ALL.forEach(c -> out.accept(c.glass)));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> ALL.forEach(c -> {
			out.accept(c.tile);
			out.accept(c.hangingStar);
		}));
	}
}

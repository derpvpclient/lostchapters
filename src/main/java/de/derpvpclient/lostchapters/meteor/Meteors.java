package de.derpvpclient.lostchapters.meteor;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Meteorschauer: Sternschnuppe, Meteorit, Sternensplitter und Sternenlampe. Der Ablauf steht in MeteorShowers. */
public final class Meteors {
	private Meteors() {}

	public static final EntityType<Meteor> METEOR = entity("meteor", EntityType.Builder.<Meteor>of(Meteor::new, MobCategory.MISC)
		.noLootTable().noSave().noSummon().sized(1.0F, 1.0F).fireImmune().clientTrackingRange(16).updateInterval(10));

	public static final Block METEORITE = block("meteorite", MeteoriteBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
		.requiresCorrectToolForDrops().strength(4.0F, 9.0F).sound(BlockSoundSets.DEEPSLATE).lightLevel(s -> s.getValue(MeteoriteBlock.HOT) ? 9 : 0));
	/** Das Innere des Brockens: Eisen und Sternensplitter. */
	public static final Block IRON_METEORITE = block("iron_meteorite", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
		.requiresCorrectToolForDrops().strength(4.5F, 9.0F).sound(BlockSoundSets.DEEPSLATE));
	public static final Block STAR_METEORITE = block("star_meteorite", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
		.requiresCorrectToolForDrops().strength(4.5F, 9.0F).sound(BlockSoundSets.DEEPSLATE).lightLevel(s -> 7));
	public static final Block SCORCHED_EARTH = block("scorched_earth", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
		.strength(0.5F).sound(BlockSoundSets.GRAVEL));
	public static final Block STAR_LAMP = block("star_lamp", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
		.strength(0.3F).sound(BlockSoundSets.GLASS).lightLevel(s -> 15));
	public static final Item STAR_SHARD = item("star_shard", p -> new Item(p.trimMaterial(MeteorItems.STAR_TRIM)));

	/** Der seltene lila Meteor. */
	public static final Block PURPLE_METEORITE = block("purple_meteorite", MeteoriteBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
		.requiresCorrectToolForDrops().strength(4.0F, 9.0F).sound(BlockSoundSets.DEEPSLATE).lightLevel(s -> s.getValue(MeteoriteBlock.HOT) ? 9 : 0));
	public static final Block PURPLE_STAR_METEORITE = block("purple_star_meteorite", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
		.requiresCorrectToolForDrops().strength(4.5F, 9.0F).sound(BlockSoundSets.DEEPSLATE).lightLevel(s -> 7));
	public static final Block PURPLE_STAR_LAMP = block("purple_star_lamp", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
		.strength(0.3F).sound(BlockSoundSets.GLASS).lightLevel(s -> 15));
	public static final Item PURPLE_STAR_SHARD = item("purple_star_shard", p -> new Item(p.trimMaterial(MeteorItems.PURPLE_STAR_TRIM)));

	public static final SoundEvent SHOWER = sound("event.meteor_shower.start");
	public static final SoundEvent FALL = sound("event.meteor.fall");
	public static final SoundEvent IMPACT = sound("event.meteor.impact");

	public static void init() {
		MeteorShowers.init();
		MeteorBlocks.init();
		MeteorItems.init();
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> {
			out.accept(METEORITE);
			out.accept(IRON_METEORITE);
			out.accept(STAR_METEORITE);
			out.accept(PURPLE_METEORITE);
			out.accept(PURPLE_STAR_METEORITE);
			out.accept(SCORCHED_EARTH);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> {
			out.accept(STAR_LAMP);
			out.accept(PURPLE_STAR_LAMP);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(out -> {
			out.accept(STAR_SHARD);
			out.accept(PURPLE_STAR_SHARD);
		});
		// Für Spielleiter: /meteorshower startet den Schauer sofort (bei Nacht und klarem Himmel zu sehen).
		// /meteorshower purple lässt dazu gleich einen lila Meteoriten in der Nähe einschlagen.
		CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(Commands.literal("meteorshower")
			.requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.executes(context -> {
				MeteorShowers.force(context.getSource().getServer().overworld());
				context.getSource().sendSuccess(() -> Component.translatable("commands.lostchapters.meteorshower.start"), true);
				return 1;
			})
			.then(Commands.literal("purple").executes(context -> {
				var player = context.getSource().getPlayerOrException();
				MeteorShowers.force(context.getSource().getServer().overworld());
				if (player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD || !MeteorShowers.impactNear(player.level(), player, true)) {
					context.getSource().sendFailure(Component.translatable("commands.lostchapters.meteorshower.no_spot"));
					return 0;
				}
				context.getSource().sendSuccess(() -> Component.translatable("commands.lostchapters.meteorshower.purple"), true);
				return 1;
			}))));
	}

	private static EntityType<Meteor> entity(String name, EntityType.Builder<Meteor> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static Block block(String name, java.util.function.Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		Block block = Registry.register(BuiltInRegistries.BLOCK, Ids.of(name), factory.apply(props.setId(ResourceKey.create(Registries.BLOCK, Ids.of(name)))));
		item(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()));
		return block;
	}

	static Item item(String name, java.util.function.Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
	}

	private static SoundEvent sound(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Ids.of(name), SoundEvent.createVariableRangeEvent(Ids.of(name)));
	}
}

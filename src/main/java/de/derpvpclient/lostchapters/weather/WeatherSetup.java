package de.derpvpclient.lostchapters.weather;

import com.mojang.brigadier.context.CommandContext;
import de.derpvpclient.lostchapters.Ids;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Einstieg für das Wetter-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class WeatherSetup {
	private WeatherSetup() {}

	public static void init() {
		WeatherConfig.load();
		WeatherSounds.init();
		WeatherParticles.init();
		WeatherBlocks.init();
		WeatherItems.init();
		WeatherEntities.init();
		Fronts.init();
		WeatherEffects.init();
		WeatherSpawns.init();

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("weather"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
			.title(Component.translatable("itemGroup.lostchapters.weather"))
			.icon(() -> new ItemStack(WeatherBlocks.VANES.getFirst()))
			.displayItems((params, out) -> WeatherBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
			.build());
		CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> {
			var root = Commands.literal("weatherfront").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS));
			Map<String, Consumer<ServerLevel>> kinds = Map.of("rain", l -> Fronts.summon(l, Front.RAIN), "cold", l -> Fronts.summon(l, Front.COLD), "storm", l -> Fronts.summon(l, Front.STORM),
				"clear", Fronts::clear, "mist", Fronts::forceMist, "rainbow", Fronts::forceRainbow);
			kinds.forEach((name, action) -> root.then(Commands.literal(name).executes(c -> run(c, name, action))));
			dispatcher.register(root);
		});
	}

	/** Für Spielleiter: /weatherfront ruft eine Front, Morgennebel oder einen Regenbogen herbei. */
	private static int run(CommandContext<CommandSourceStack> context, String name, Consumer<ServerLevel> action) {
		action.accept(context.getSource().getServer().overworld());
		context.getSource().sendSuccess(() -> Component.translatable("commands.lostchapters.weatherfront." + name), true);
		return 1;
	}
}

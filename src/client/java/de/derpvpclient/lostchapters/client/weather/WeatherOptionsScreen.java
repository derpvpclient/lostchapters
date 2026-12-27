package de.derpvpclient.lostchapters.client.weather;

import de.derpvpclient.lostchapters.weather.WeatherConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** Einstellungen des Wetters, erreichbar über Mod Menu. */
public class WeatherOptionsScreen extends OptionsSubScreen {
	private static final int STEP = 25;
	private final OptionInstance<Integer> frequency = new OptionInstance<>("options.lostchapters.frequency",
		OptionInstance.cachedConstantTooltip(Component.translatable("options.lostchapters.frequency.tooltip")),
		(caption, value) -> Component.translatable("options.percent_value", caption, value * STEP),
		new OptionInstance.IntRange(WeatherConfig.MIN / STEP, WeatherConfig.MAX / STEP, false), WeatherConfig.frequency() / STEP, OptionInstance.NO_ACTION);
	private final OptionInstance<Boolean> hailDamage = OptionInstance.createBoolean("options.lostchapters.hail_damage",
		OptionInstance.cachedConstantTooltip(Component.translatable("options.lostchapters.hail_damage.tooltip")), WeatherConfig.hailDamage());

	public WeatherOptionsScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable("options.lostchapters.title"));
	}

	@Override
	protected void addOptions() {
		this.list.addSmall(new OptionInstance[] {this.frequency, this.hailDamage});
	}

	@Override
	public void removed() {
		super.removed();
		WeatherConfig.set(this.frequency.get() * STEP, this.hailDamage.get());
	}
}

package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Wetter-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class WeatherLang {
	private WeatherLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.weather", "Lost Chapters: Wind und Wetter", "Lost Chapters: Wind and Weather"},
		// Blöcke
		{"block.lostchapters.fresh_snow", "Neuschnee", "Fresh Snow"},
		{"block.lostchapters.puddle", "Pfütze", "Puddle"},
		{"block.lostchapters.hail_block", "Hagelblock", "Hail Block"},
		{"block.lostchapters.weather_vane", "Wetterhahn", "Weather Vane"},
		{"block.lostchapters.weather_vane.desc", "Zeigt auf die nächste Front: Westen Regen, Norden Kälte, Süden Sturm.", "Points at the next front: west for rain, north for cold, south for storm."},
		{"block.lostchapters.exposed_weather_vane", "Angelaufener Wetterhahn", "Exposed Weather Vane"},
		{"block.lostchapters.weathered_weather_vane", "Verwitterter Wetterhahn", "Weathered Weather Vane"},
		{"block.lostchapters.oxidized_weather_vane", "Oxidierter Wetterhahn", "Oxidized Weather Vane"},
		{"block.lostchapters.waxed_weather_vane", "Gewachster Wetterhahn", "Waxed Weather Vane"},
		{"block.lostchapters.waxed_exposed_weather_vane", "Gewachster angelaufener Wetterhahn", "Waxed Exposed Weather Vane"},
		{"block.lostchapters.waxed_weathered_weather_vane", "Gewachster verwitterter Wetterhahn", "Waxed Weathered Weather Vane"},
		{"block.lostchapters.waxed_oxidized_weather_vane", "Gewachster oxidierter Wetterhahn", "Waxed Oxidized Weather Vane"},
		{"block.lostchapters.weather_glass", "Wetterglas", "Weather Glass"},
		{"block.lostchapters.weather_glass.desc", "Setze einen Laubfrosch hinein. Sitzt er oben, bleibt es schön.", "Put a tree frog inside. As long as it sits at the top, the weather stays fine."},
		{"block.lostchapters.antlers", "Geweih", "Antlers"},
		{"block.lostchapters.windmill_sails", "Windmühlenflügel", "Windmill Sails"},
		// Items
		{"item.lostchapters.hailstone", "Hagelkorn", "Hailstone"},
		{"item.lostchapters.raw_venison", "Rohes Wildbret", "Raw Venison"},
		{"item.lostchapters.cooked_venison", "Gebratenes Wildbret", "Cooked Venison"},
		{"item.lostchapters.raw_frog_legs", "Rohe Froschschenkel", "Raw Frog Legs"},
		{"item.lostchapters.cooked_frog_legs", "Gebratene Froschschenkel", "Cooked Frog Legs"},
		{"item.lostchapters.tree_frog_bottle", "Laubfrosch in der Flasche", "Tree Frog in a Bottle"},
		{"item.lostchapters.rain_rocket", "Wolkenrakete (Regen)", "Cloud Rocket (Rain)"},
		{"item.lostchapters.rain_rocket.desc", "Ruft eine Regenfront herbei.", "Calls a rain front."},
		{"item.lostchapters.cold_rocket", "Wolkenrakete (Kälte)", "Cloud Rocket (Cold)"},
		{"item.lostchapters.cold_rocket.desc", "Ruft eine Kältefront herbei.", "Calls a cold front."},
		{"item.lostchapters.storm_rocket", "Wolkenrakete (Sturm)", "Cloud Rocket (Storm)"},
		{"item.lostchapters.storm_rocket.desc", "Ruft eine Sturmfront herbei.", "Calls a storm front."},
		{"item.lostchapters.clear_rocket", "Wolkenrakete (klarer Himmel)", "Cloud Rocket (Clear Sky)"},
		{"item.lostchapters.clear_rocket.desc", "Saugt die Wolken auf und macht den Himmel klar.", "Soaks up the clouds and clears the sky."},
		{"item.lostchapters.cloud_rocket.no_sky", "Hier gibt es keine Wolken", "There are no clouds here"},
		// Wesen
		{"entity.lostchapters.hailstone", "Hagelkorn", "Hailstone"},
		{"entity.lostchapters.cloud_rocket", "Wolkenrakete", "Cloud Rocket"},
		{"entity.lostchapters.deer", "Hirsch", "Deer"},
		{"item.lostchapters.deer_spawn_egg", "Hirsch-Spawn-Ei", "Deer Spawn Egg"},
		{"entity.lostchapters.tree_frog", "Laubfrosch", "Tree Frog"},
		{"item.lostchapters.tree_frog_spawn_egg", "Laubfrosch-Spawn-Ei", "Tree Frog Spawn Egg"},
		{"entity.lostchapters.dust_devil", "Staubteufel", "Dust Devil"},
		{"item.lostchapters.dust_devil_spawn_egg", "Staubteufel-Spawn-Ei", "Dust Devil Spawn Egg"},
		// Tod
		{"death.attack.lostchapters.hail", "%1$s wurde vom Hagel erschlagen", "%1$s was pelted to death by hail"},
		{"death.attack.lostchapters.hail.player", "%1$s wurde im Kampf gegen %2$s vom Hagel erschlagen", "%1$s was pelted to death by hail while fighting %2$s"},
		// Untertitel
		{"subtitles.lostchapters.weather.hail", "Hagel prasselt", "Hail patters"},
		{"subtitles.lostchapters.weather.hail.hit", "Hagelkorn schlägt auf", "Hailstone hits"},
		{"subtitles.lostchapters.weather.hail.helmet", "Hagel klopft auf Helm", "Hail knocks on helmet"},
		{"subtitles.lostchapters.weather.sandstorm", "Sandsturm tobt", "Sandstorm rages"},
		{"subtitles.lostchapters.weather.blizzard", "Schneesturm heult", "Blizzard howls"},
		{"subtitles.lostchapters.weather.storm.approach", "Sturm zieht auf", "Storm approaches"},
		{"subtitles.lostchapters.entity.deer.ambient", "Hirsch schnaubt", "Deer snorts"},
		{"subtitles.lostchapters.entity.deer.alarm", "Hirsch bellt warnend", "Deer barks a warning"},
		{"subtitles.lostchapters.entity.deer.hurt", "Hirsch nimmt Schaden", "Deer hurts"},
		{"subtitles.lostchapters.entity.deer.death", "Hirsch stirbt", "Deer dies"},
		{"subtitles.lostchapters.entity.tree_frog.croak", "Laubfrosch quakt", "Tree frog croaks"},
		{"subtitles.lostchapters.entity.tree_frog.hurt", "Laubfrosch nimmt Schaden", "Tree frog hurts"},
		{"subtitles.lostchapters.entity.tree_frog.death", "Laubfrosch stirbt", "Tree frog dies"},
		{"subtitles.lostchapters.entity.tree_frog.stick", "Laubfrosch hüpft", "Tree frog hops"},
		{"subtitles.lostchapters.entity.dust_devil.whirl", "Staubteufel wirbelt", "Dust devil whirls"},
		{"subtitles.lostchapters.entity.dust_devil.launch", "Staubteufel schleudert", "Dust devil launches"},
		{"subtitles.lostchapters.entity.dust_devil.hurt", "Staubteufel nimmt Schaden", "Dust devil hurts"},
		{"subtitles.lostchapters.entity.dust_devil.death", "Staubteufel zerfällt", "Dust devil falls apart"},
		{"subtitles.lostchapters.block.weather_vane.creak", "Wetterhahn quietscht", "Weather vane creaks"},
		{"subtitles.lostchapters.item.umbrella.open", "Regenschirm geht auf", "Umbrella opens"},
		{"subtitles.lostchapters.item.cloud_rocket.launch", "Wolkenrakete startet", "Cloud rocket launches"},
		{"subtitles.lostchapters.item.cloud_rocket.burst", "Wolkenrakete platzt", "Cloud rocket bursts"},
		// Befehl
		{"commands.lostchapters.weatherfront.rain", "Eine Regenfront zieht auf", "A rain front moves in"},
		{"commands.lostchapters.weatherfront.cold", "Eine Kältefront zieht auf", "A cold front moves in"},
		{"commands.lostchapters.weatherfront.storm", "Eine Sturmfront zieht auf", "A storm front moves in"},
		{"commands.lostchapters.weatherfront.clear", "Der Himmel klart auf", "The sky clears up"},
		{"commands.lostchapters.weatherfront.mist", "Am Morgen kommt Nebel", "There will be mist in the morning"},
		{"commands.lostchapters.weatherfront.rainbow", "Ein Regenbogen erscheint", "A rainbow appears"},
		// Einstellungen
		{"options.lostchapters.title", "Lost Chapters: Wetter", "Lost Chapters: Weather"},
		{"options.lostchapters.frequency", "Wetterhäufigkeit", "Weather Frequency"},
		{"options.lostchapters.frequency.tooltip", "Wie oft Fronten durchziehen. Gilt für Welten auf diesem Computer.", "How often fronts pass through. Applies to worlds on this computer."},
		{"options.lostchapters.hail_damage", "Hagelschaden", "Hail Damage"},
		{"options.lostchapters.hail_damage.tooltip", "Hagel macht nie mehr Schaden als bis auf drei Herzen. Hier lässt er sich ganz abschalten.", "Hail never takes you below three hearts. This turns its damage off completely."},
		// Errungenschaften
		{"advancements.lostchapters.weather.root.title", "Wind und Wetter", "Wind and Weather"},
		{"advancements.lostchapters.weather.root.description", "Drei Fronten bringen Regen, Kälte und Sturm", "Three fronts bring rain, cold and storm"},
		{"advancements.lostchapters.weather.no_bad_weather.title", "Es gibt kein schlechtes Wetter", "No Such Thing as Bad Weather"},
		{"advancements.lostchapters.weather.no_bad_weather.description", "Erlebe draußen Regen, Schneefall, Hagel, Sandsturm, Schneesturm, Morgennebel und einen Regenbogen", "Be outside during rain, snowfall, hail, a sandstorm, a blizzard, morning mist and a rainbow"},
		{"advancements.lostchapters.weather.hit_by_hail.title", "Eins auf den Deckel", "Right on the Head"},
		{"advancements.lostchapters.weather.hit_by_hail.description", "Werde von einem Hagelkorn getroffen", "Get hit by a hailstone"},
		{"advancements.lostchapters.weather.under_the_umbrella.title", "Aufgespannt", "Under Cover"},
		{"advancements.lostchapters.weather.under_the_umbrella.description", "Warte einen ganzen Hagelschauer unter dem Regenschirm ab", "Wait out a whole hail shower under an umbrella"},
		{"advancements.lostchapters.weather.fishing_in_the_mist.title", "Im Trüben fischen", "Fishing in Murky Waters"},
		{"advancements.lostchapters.weather.fishing_in_the_mist.description", "Fange im Morgennebel einen Fisch", "Catch a fish in the morning mist"},
		{"advancements.lostchapters.weather.snow_of_yesterday.title", "Schnee von gestern", "Yesterday's Snow"},
		{"advancements.lostchapters.weather.snow_of_yesterday.description", "Laufe über tauenden Neuschnee", "Walk across melting fresh snow"},
		{"advancements.lostchapters.weather.croak_ahead.title", "Quak voraus", "Croak Ahead"},
		{"advancements.lostchapters.weather.croak_ahead.description", "Setze einen Laubfrosch in ein Wetterglas", "Put a tree frog into a weather glass"},
		{"advancements.lostchapters.weather.sand_in_the_gears.title", "Sand im Getriebe", "Dust to Dust"},
		{"advancements.lostchapters.weather.sand_in_the_gears.description", "Löse einen Staubteufel mit Wasser auf", "Dissolve a dust devil with water"},
		{"advancements.lostchapters.weather.sponge_over_it.title", "Schwamm drüber", "Wipe the Slate Clean"},
		{"advancements.lostchapters.weather.sponge_over_it.description", "Mach den Himmel mit einer Wolkenrakete klar", "Clear the sky with a cloud rocket"},
	};
	/** Farbe, Deutsch, Englisch. */
	private static final String[][] COLORS = {
		{"white", "Weißer", "White"}, {"orange", "Oranger", "Orange"}, {"magenta", "Magenta", "Magenta"}, {"light_blue", "Hellblauer", "Light Blue"}, {"yellow", "Gelber", "Yellow"},
		{"lime", "Hellgrüner", "Lime"}, {"pink", "Rosa", "Pink"}, {"gray", "Grauer", "Gray"}, {"light_gray", "Hellgrauer", "Light Gray"}, {"cyan", "Türkiser", "Cyan"},
		{"purple", "Violetter", "Purple"}, {"blue", "Blauer", "Blue"}, {"brown", "Brauner", "Brown"}, {"green", "Grüner", "Green"}, {"red", "Roter", "Red"}, {"black", "Schwarzer", "Black"}};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
		for (String[] c : COLORS) t.add("item.lostchapters." + c[0] + "_umbrella", c[1] + " Regenschirm");
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
		for (String[] c : COLORS) t.add("item.lostchapters." + c[0] + "_umbrella", c[2] + " Umbrella");
	}
}

package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Gewitter-Updates. Die Dateien erzeugt tools/storm-sounds.py, die Untertitel stehen in StormLang. */
public final class StormSounds {
	private StormSounds() {}

	public static final SoundEvent CRACKLE = register("block.lightning.crackle");
	public static final SoundEvent WIND = register("ambient.storm.wind");
	/** Die vier Trommeln in der Reihenfolge blau, gelb, rot, grün: je eigene Tonhöhe. */
	public static final SoundEvent[] DRUMS = {register("entity.thunder_god.drum_blue"), register("entity.thunder_god.drum_yellow"),
		register("entity.thunder_god.drum_red"), register("entity.thunder_god.drum_green")};

	static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

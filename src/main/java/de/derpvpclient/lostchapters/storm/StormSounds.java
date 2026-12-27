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

	public static final SoundEvent BISON_AMBIENT = register("entity.storm_bison.ambient");
	public static final SoundEvent BISON_HURT = register("entity.storm_bison.hurt");
	public static final SoundEvent BISON_DEATH = register("entity.storm_bison.death");
	public static final SoundEvent MARMOT_AMBIENT = register("entity.marmot.ambient");
	public static final SoundEvent MARMOT_WHISTLE = register("entity.marmot.whistle");
	public static final SoundEvent MARMOT_DIG = register("entity.marmot.dig");
	public static final SoundEvent MARMOT_HURT = register("entity.marmot.hurt");
	public static final SoundEvent MARMOT_DEATH = register("entity.marmot.death");
	public static final SoundEvent BALL_HUM = register("entity.ball_lightning.hum");
	public static final SoundEvent BALL_POP = register("entity.ball_lightning.pop");
	public static final SoundEvent GUARD_STEP = register("entity.temple_guard.step");
	public static final SoundEvent GUARD_HURT = register("entity.temple_guard.hurt");
	public static final SoundEvent GUARD_DEATH = register("entity.temple_guard.death");
	public static final SoundEvent GOD_THUNDER = register("entity.thunder_god.thunder");
	public static final SoundEvent GOD_BREAK = register("entity.thunder_god.drum_break");
	public static final SoundEvent GOD_STEP = register("entity.thunder_god.step");
	public static final SoundEvent GOD_HURT = register("entity.thunder_god.hurt");
	public static final SoundEvent GOD_DEATH = register("entity.thunder_god.death");
	public static final SoundEvent GOD_AMBIENT = register("entity.thunder_god.ambient");
	public static final SoundEvent WEDGE_THROW = register("item.thunder_wedge.throw");
	public static final SoundEvent WEDGE_RECALL = register("item.thunder_wedge.recall");

	static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

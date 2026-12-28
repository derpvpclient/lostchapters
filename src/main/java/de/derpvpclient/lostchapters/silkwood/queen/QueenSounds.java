package de.derpvpclient.lostchapters.silkwood.queen;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge rund um die Königin der Nacht. Die Dateien erzeugt tools/silkwood-queen-sounds.py, die Untertitel stehen in QueenLang. */
public final class QueenSounds {
	private QueenSounds() {}

	public static final SoundEvent AMBIENT = register("entity.night_queen.ambient");
	public static final SoundEvent FLAP = register("entity.night_queen.flap");
	public static final SoundEvent SCREECH = register("entity.night_queen.screech");
	public static final SoundEvent DIVE = register("entity.night_queen.dive");
	public static final SoundEvent CRASH = register("entity.night_queen.crash");
	public static final SoundEvent DUST = register("entity.night_queen.dust");
	public static final SoundEvent GAZE = register("entity.night_queen.gaze");
	public static final SoundEvent WEAVE = register("entity.night_queen.weave");
	public static final SoundEvent GUST = register("entity.night_queen.gust");
	public static final SoundEvent HURT = register("entity.night_queen.hurt");
	public static final SoundEvent DEATH = register("entity.night_queen.death");
	public static final SoundEvent MOTH_FLUTTER = register("entity.night_moth.flutter");
	public static final SoundEvent MOTH_HURT = register("entity.night_moth.hurt");
	public static final SoundEvent MOTH_DEATH = register("entity.night_moth.death");
	public static final SoundEvent THREAD_SNAP = register("entity.silk_thread.snap");
	public static final SoundEvent LANTERN_LIGHT = register("block.ring_lantern.light");
	public static final SoundEvent LANTERN_FADE = register("block.ring_lantern.fade");
	public static final SoundEvent DAIS_CALL = register("block.moon_dais.call");
	public static final SoundEvent FAN_GUST = register("item.wing_fan.gust");
	public static final SoundEvent FAN_SWEEP = register("item.wing_fan.sweep");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

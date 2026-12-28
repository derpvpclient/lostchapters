package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Heiße-Quellen-Updates. Die Dateien erzeugt tools/springs-sounds.py, die Untertitel stehen in SpringLang. */
public final class SpringSounds {
	private SpringSounds() {}

	public static final SoundEvent SPRING_AMBIENT = register("block.hot_spring_water.ambient");
	public static final SoundEvent LANTERN_LIGHT = register("block.paper_lantern.light");
	public static final SoundEvent LANTERN_RISE = register("entity.floating_lantern.rise");
	public static final SoundEvent LANTERN_FADE = register("entity.floating_lantern.fade");
	public static final SoundEvent TANUKI_AMBIENT = register("entity.tanuki.ambient");
	/** Wohliges Seufzen im Bad. */
	public static final SoundEvent TANUKI_RELAX = register("entity.tanuki.relax");
	public static final SoundEvent TANUKI_HURT = register("entity.tanuki.hurt");
	public static final SoundEvent TANUKI_DEATH = register("entity.tanuki.death");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

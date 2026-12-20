package de.derpvpclient.lostchapters;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Eigene Klänge. Die Dateien selbst stehen in assets/lostchapters/sounds.json (teils Vanilla-Klänge, anders gestimmt). */
public final class ModSounds {
	private ModSounds() {}

	public static final SoundEvent OWL_HOOT = register("entity.owl.hoot");
	public static final SoundEvent OWL_HURT = register("entity.owl.hurt");
	public static final SoundEvent GROUSE_AMBIENT = register("entity.black_grouse.ambient");
	public static final SoundEvent GROUSE_LEK = register("entity.black_grouse.lek");
	public static final SoundEvent GROUSE_HURT = register("entity.black_grouse.hurt");
	public static final SoundEvent DRAGONFLY_BUZZ = register("entity.dragonfly.buzz");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

package de.derpvpclient.lostchapters.beaver;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Biberfluss-Updates. Die Dateien erzeugt tools/beaver-sounds.py, die Untertitel stehen in BeaverLang. */
public final class BeaverSounds {
	private BeaverSounds() {}

	public static final SoundEvent BEAVER_AMBIENT = register("entity.beaver.ambient");
	public static final SoundEvent BEAVER_HURT = register("entity.beaver.hurt");
	public static final SoundEvent BEAVER_DEATH = register("entity.beaver.death");
	public static final SoundEvent BEAVER_GNAW = register("entity.beaver.gnaw");
	public static final SoundEvent BEAVER_BUILD = register("entity.beaver.build");
	public static final SoundEvent TAIL_SLAP = register("entity.beaver.tail_slap");
	public static final SoundEvent OTTER_AMBIENT = register("entity.otter.ambient");
	public static final SoundEvent OTTER_HURT = register("entity.otter.hurt");
	public static final SoundEvent OTTER_DEATH = register("entity.otter.death");
	public static final SoundEvent OTTER_CRACK = register("entity.otter.crack");
	public static final SoundEvent RAPIDS = register("block.rapids.ambient");
	public static final SoundEvent POND_RISE = register("block.beaver_dam.rise");
	public static final SoundEvent POND_DRAIN = register("block.beaver_dam.drain");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

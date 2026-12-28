package de.derpvpclient.lostchapters.crow;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Krähenfelder-Updates. Die Dateien erzeugt tools/crow-sounds.py, die Untertitel stehen in CrowLang. */
public final class CrowSounds {
	private CrowSounds() {}

	public static final SoundEvent CROW_AMBIENT = register("entity.crow.ambient");
	public static final SoundEvent CROW_HURT = register("entity.crow.hurt");
	public static final SoundEvent CROW_DEATH = register("entity.crow.death");
	/** Warnt vor einem wachen Strohmann. */
	public static final SoundEvent CROW_ALARM = register("entity.crow.alarm");
	public static final SoundEvent CROW_FLAP = register("entity.crow.flap");
	public static final SoundEvent CROW_PECK = register("entity.crow.peck");
	public static final SoundEvent SCARECROW_PLACE = register("entity.scarecrow.place");
	public static final SoundEvent SCARECROW_HIT = register("entity.scarecrow.hit");
	public static final SoundEvent SCARECROW_BREAK = register("entity.scarecrow.break");
	/** Stroh raschelt: so verrät er sich, wenn man nicht hinsieht. */
	public static final SoundEvent STRAWMAN_RUSTLE = register("entity.strawman.rustle");
	public static final SoundEvent STRAWMAN_WAKE = register("entity.strawman.wake");
	public static final SoundEvent STRAWMAN_FREEZE = register("entity.strawman.freeze");
	public static final SoundEvent STRAWMAN_ATTACK = register("entity.strawman.attack");
	public static final SoundEvent STRAWMAN_HURT = register("entity.strawman.hurt");
	public static final SoundEvent STRAWMAN_DEATH = register("entity.strawman.death");
	public static final SoundEvent BAMBOO_CHIME = register("block.bamboo_wind_chime.ring");
	public static final SoundEvent COPPER_CHIME = register("block.copper_wind_chime.ring");
	public static final SoundEvent AMETHYST_CHIME = register("block.amethyst_wind_chime.ring");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

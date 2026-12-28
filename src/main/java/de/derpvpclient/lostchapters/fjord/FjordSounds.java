package de.derpvpclient.lostchapters.fjord;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Fjord-Updates. Die Dateien erzeugt tools/fjord-sounds.py, die Untertitel stehen in FjordLang. */
public final class FjordSounds {
	private FjordSounds() {}

	public static final SoundEvent REINDEER_AMBIENT = register("entity.reindeer.ambient");
	public static final SoundEvent REINDEER_ANGRY = register("entity.reindeer.angry");
	public static final SoundEvent REINDEER_HURT = register("entity.reindeer.hurt");
	public static final SoundEvent REINDEER_DEATH = register("entity.reindeer.death");
	public static final SoundEvent ORCA_AMBIENT = register("entity.orca.ambient");
	/** Atemstoß an der Oberfläche. */
	public static final SoundEvent ORCA_BLOW = register("entity.orca.blow");
	public static final SoundEvent ORCA_SPLASH = register("entity.orca.splash");
	public static final SoundEvent ORCA_HURT = register("entity.orca.hurt");
	public static final SoundEvent ORCA_DEATH = register("entity.orca.death");
	public static final SoundEvent TROLL_SNORE = register("entity.troll.snore");
	/** Knirschende Steine: die Warnung, bevor er aufsteht, und seine Schritte. */
	public static final SoundEvent TROLL_CRUNCH = register("entity.troll.crunch");
	public static final SoundEvent TROLL_AMBIENT = register("entity.troll.ambient");
	public static final SoundEvent TROLL_WINDUP = register("entity.troll.windup");
	public static final SoundEvent TROLL_SLAM = register("entity.troll.slam");
	public static final SoundEvent TROLL_HARDEN = register("entity.troll.harden");
	public static final SoundEvent TROLL_HURT = register("entity.troll.hurt");
	public static final SoundEvent TROLL_DEATH = register("entity.troll.death");
	public static final SoundEvent RUNE_STONE_GLOW = register("block.rune_stone.glow");
	public static final SoundEvent RUNE_STONE_FADE = register("block.rune_stone.fade");
	public static final SoundEvent LONGSHIP_ROW = register("entity.longship.row");
	public static final SoundEvent LONGSHIP_CREAK = register("entity.longship.creak");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

package de.derpvpclient.lostchapters.roots;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Wurzelhöhlen-Updates. Die Dateien erzeugt tools/roots-sounds.py, die Untertitel stehen in RootLang. */
public final class RootSounds {
	private RootSounds() {}

	public static final SoundEvent MOLE_AMBIENT = register("entity.mole.ambient");
	public static final SoundEvent MOLE_HURT = register("entity.mole.hurt");
	public static final SoundEvent MOLE_DEATH = register("entity.mole.death");
	public static final SoundEvent MOLE_EAT = register("entity.mole.eat");
	public static final SoundEvent MOLE_SNIFF = register("entity.mole.sniff");
	public static final SoundEvent MOLE_DIG = register("entity.mole.dig");
	/** Fund gemeldet: hier ist das Erz. */
	public static final SoundEvent MOLE_FIND = register("entity.mole.find");
	public static final SoundEvent BEETLE_BUZZ = register("entity.ember_beetle.ambient");
	public static final SoundEvent BEETLE_HURT = register("entity.ember_beetle.hurt");
	public static final SoundEvent BEETLE_DEATH = register("entity.ember_beetle.death");
	public static final SoundEvent BEETLE_CATCH = register("entity.ember_beetle.catch");
	public static final SoundEvent SPIDER_AMBIENT = register("entity.root_spider.ambient");
	/** Die Wurzeln knarren: gleich lässt sie sich fallen. */
	public static final SoundEvent SPIDER_WARN = register("entity.root_spider.warn");
	public static final SoundEvent SPIDER_DROP = register("entity.root_spider.drop");
	public static final SoundEvent SPIDER_STUCK = register("entity.root_spider.stuck");
	public static final SoundEvent SPIDER_HURT = register("entity.root_spider.hurt");
	public static final SoundEvent SPIDER_DEATH = register("entity.root_spider.death");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

package de.derpvpclient.lostchapters.caravan;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Karawanen-Updates. Die Dateien erzeugt tools/caravan-sounds.py, die Untertitel stehen in CaravanLang. */
public final class CaravanSounds {
	private CaravanSounds() {}

	public static final SoundEvent GIANT_AMBIENT = register("entity.load_giant.ambient");
	public static final SoundEvent GIANT_HURT = register("entity.load_giant.hurt");
	public static final SoundEvent GIANT_DEATH = register("entity.load_giant.death");
	public static final SoundEvent GIANT_STEP = register("entity.load_giant.step");
	public static final SoundEvent BELL = register("block.caravan_bell.ring");
	public static final SoundEvent OSTRICH_AMBIENT = register("entity.ostrich.ambient");
	public static final SoundEvent OSTRICH_STOMP = register("entity.ostrich.stomp");
	public static final SoundEvent OSTRICH_HURT = register("entity.ostrich.hurt");
	public static final SoundEvent OSTRICH_DEATH = register("entity.ostrich.death");
	public static final SoundEvent JERBOA_AMBIENT = register("entity.jerboa.ambient");
	public static final SoundEvent JERBOA_HURT = register("entity.jerboa.hurt");
	public static final SoundEvent JAR_RATTLE = register("entity.jar_crawler.rattle");
	public static final SoundEvent JAR_HURT = register("entity.jar_crawler.hurt");
	public static final SoundEvent JAR_BREAK = register("entity.jar_crawler.break");
	public static final SoundEvent SCORPION_CLACK = register("entity.sand_scorpion.clack");
	public static final SoundEvent SCORPION_STING = register("entity.sand_scorpion.sting");
	public static final SoundEvent SCORPION_HURT = register("entity.sand_scorpion.hurt");
	public static final SoundEvent WHIP = register("item.stinger_whip.crack");
	public static final SoundEvent SLUICE = register("block.sluice.open");
	public static final SoundEvent SAND_RUSH = register("block.city.sand_rush");
	public static final SoundEvent CANAL_TURN = register("block.canal.turn");
	public static final SoundEvent SAILER_GLIDE = register("entity.sand_sailer.glide");

	static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

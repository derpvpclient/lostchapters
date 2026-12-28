package de.derpvpclient.lostchapters.silkwood.entity;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge der Tiere und Gegner des Seidenwalds. Die Dateien erzeugt tools/silkwood-mob-sounds.py, die Untertitel stehen in SilkMobLang. */
public final class SilkMobSounds {
	private SilkMobSounds() {}

	public static final SoundEvent WORM_AMBIENT = register("entity.silkworm.ambient");
	public static final SoundEvent WORM_EAT = register("entity.silkworm.eat");
	public static final SoundEvent WORM_SPIN = register("entity.silkworm.spin");
	public static final SoundEvent WORM_HATCH = register("entity.silkworm.hatch");
	public static final SoundEvent WORM_HURT = register("entity.silkworm.hurt");
	public static final SoundEvent WORM_DEATH = register("entity.silkworm.death");
	public static final SoundEvent MOTH_FLUTTER = register("entity.moon_moth.flutter");
	public static final SoundEvent MOTH_HURT = register("entity.moon_moth.hurt");
	public static final SoundEvent MOTH_DEATH = register("entity.moon_moth.death");
	public static final SoundEvent BEETLE_AMBIENT = register("entity.ball_beetle.ambient");
	public static final SoundEvent BEETLE_ROLL = register("entity.ball_beetle.roll");
	public static final SoundEvent BEETLE_BREAK = register("entity.ball_beetle.ball_break");
	public static final SoundEvent BEETLE_HURT = register("entity.ball_beetle.hurt");
	public static final SoundEvent BEETLE_DEATH = register("entity.ball_beetle.death");
	public static final SoundEvent EATER_AMBIENT = register("entity.light_eater.ambient");
	public static final SoundEvent EATER_DRAIN = register("entity.light_eater.drain");
	public static final SoundEvent EATER_BITE = register("entity.light_eater.bite");
	public static final SoundEvent EATER_HURT = register("entity.light_eater.hurt");
	public static final SoundEvent EATER_DEATH = register("entity.light_eater.death");
	public static final SoundEvent LAMP_RETURN = register("block.drained_lamp.return");
	public static final SoundEvent SPINNER_AMBIENT = register("entity.silk_spinner.ambient");
	public static final SoundEvent SPINNER_DROP = register("entity.silk_spinner.drop");
	public static final SoundEvent SPINNER_CUT = register("entity.silk_spinner.thread_cut");
	public static final SoundEvent SPINNER_HURT = register("entity.silk_spinner.hurt");
	public static final SoundEvent SPINNER_DEATH = register("entity.silk_spinner.death");
	public static final SoundEvent HUSK_AMBIENT = register("entity.empty_husk.ambient");
	public static final SoundEvent HUSK_BLOCK = register("entity.empty_husk.block");
	public static final SoundEvent HUSK_OPEN = register("entity.empty_husk.open");
	public static final SoundEvent HUSK_STAB = register("entity.empty_husk.stab");
	public static final SoundEvent HUSK_HURT = register("entity.empty_husk.hurt");
	public static final SoundEvent HUSK_DEATH = register("entity.empty_husk.death");
	public static final SoundEvent ENDERMAN_LISTEN = register("entity.shrouded_enderman.listen");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

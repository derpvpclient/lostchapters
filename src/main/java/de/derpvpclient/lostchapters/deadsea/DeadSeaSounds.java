package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Nether-Updates. Die Dateien erzeugt tools/deadsea-sounds.py, die Untertitel stehen in DeadSeaLang. */
public final class DeadSeaSounds {
	private DeadSeaSounds() {}

	public static final SoundEvent RAY_AMBIENT = register("entity.salt_ray.ambient");
	public static final SoundEvent RAY_HURT = register("entity.salt_ray.hurt");
	public static final SoundEvent RAY_DEATH = register("entity.salt_ray.death");
	public static final SoundEvent AMMONITE_HIDE = register("entity.ammonite.hide");
	public static final SoundEvent AMMONITE_HURT = register("entity.ammonite.hurt");
	public static final SoundEvent AMMONITE_DEATH = register("entity.ammonite.death");
	public static final SoundEvent SALTLING_AMBIENT = register("entity.saltling.ambient");
	public static final SoundEvent SALTLING_WAKE = register("entity.saltling.wake");
	public static final SoundEvent SALTLING_HURT = register("entity.saltling.hurt");
	public static final SoundEvent SALTLING_DEATH = register("entity.saltling.death");
	public static final SoundEvent PIGLIN_AMBIENT = register("entity.pickled_piglin.ambient");
	public static final SoundEvent PIGLIN_WAKE = register("entity.pickled_piglin.wake");
	public static final SoundEvent PIGLIN_HURT = register("entity.pickled_piglin.hurt");
	public static final SoundEvent PIGLIN_DEATH = register("entity.pickled_piglin.death");
	public static final SoundEvent MORAY_WARN = register("entity.reef_moray.warn");
	public static final SoundEvent MORAY_SNAP = register("entity.reef_moray.snap");
	public static final SoundEvent MORAY_HURT = register("entity.reef_moray.hurt");
	public static final SoundEvent MORAY_DEATH = register("entity.reef_moray.death");
	public static final SoundEvent HEART_BEAT = register("block.petrified_heart.beat");
	public static final SoundEvent LEVIATHAN_AMBIENT = register("entity.leviathan.ambient");
	public static final SoundEvent LEVIATHAN_RUMBLE = register("entity.leviathan.rumble");
	public static final SoundEvent LEVIATHAN_BREACH = register("entity.leviathan.breach");
	public static final SoundEvent LEVIATHAN_ROAR = register("entity.leviathan.roar");
	public static final SoundEvent LEVIATHAN_SNAP = register("entity.leviathan.snap");
	public static final SoundEvent LEVIATHAN_CRUST = register("entity.leviathan.crust_break");
	public static final SoundEvent LEVIATHAN_HURT = register("entity.leviathan.hurt");
	public static final SoundEvent LEVIATHAN_DEATH = register("entity.leviathan.death");
	public static final SoundEvent HARPOON_THROW = register("item.bone_harpoon.throw");
	public static final SoundEvent HARPOON_HIT = register("item.bone_harpoon.hit");
	public static final SoundEvent HARPOON_REEL = register("item.bone_harpoon.reel");

	private static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}

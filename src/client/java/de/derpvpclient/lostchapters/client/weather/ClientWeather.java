package de.derpvpclient.lostchapters.client.weather;

import de.derpvpclient.lostchapters.weather.Front;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import de.derpvpclient.lostchapters.weather.WeatherParticles;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Wie das Wetter beim Spieler aussieht und klingt. Jeder Wert blendet weich ein und aus, auch an Biomgrenzen. */
public final class ClientWeather {
	private ClientWeather() {}

	/** Ein Wert, der sich je Tick nur um einen kleinen Schritt ändert. */
	static final class Eased {
		private float value, old;

		void tick(float target, float step) {
			this.old = this.value;
			this.value = Mth.approach(this.value, target, step);
		}

		void jump(float target) {
			this.old = this.value = target;
		}

		public float at(float partial) {
			return Mth.lerp(partial, this.old, this.value);
		}
	}

	static final Eased MIST = new Eased(), SAND = new Eased(), SNOW = new Eased(), HAIL = new Eased(), RAINBOW = new Eased();
	/** Wie viel Himmel über der Kamera ist: in Häusern und Höhlen bleibt die Sicht klar. */
	private static final Eased OPEN = new Eased();
	private static boolean fresh = true;

	static void init() {
		ClientTickEvents.END_LEVEL_TICK.register(ClientWeather::tick);
	}

	private static void tick(ClientLevel level) {
		Minecraft mc = Minecraft.getInstance();
		var camera = mc.getCameraEntity();
		if (camera == null) {
			fresh = true;
			return;
		}
		BlockPos at = BlockPos.containing(camera.getEyePosition());
		Sky storm = Fronts.stormAt(level, at), sky = Fronts.skyAt(level, at);
		float approach = Fronts.approach(level, 0);
		// Ankündigung: Der Himmel verfärbt sich, bevor etwas herunterkommt. Die Wand am Horizont zeichnet WeatherSkyDrawing.
		float near = Math.clamp((approach - 0.8F) * 5, 0.0F, 1.0F);
		MIST.tick(Fronts.mistAt(level, at) * waterFactor(level, at), 0.004F);
		SAND.tick(storm == Sky.SANDSTORM ? near : 0, 0.02F);
		SNOW.tick(storm == Sky.BLIZZARD ? near : 0, 0.02F);
		HAIL.tick(storm == Sky.HAIL ? approach : 0, 0.01F);
		RAINBOW.tick(Fronts.isRainbowAt(level, at) ? 1 : 0, 0.005F);
		OPEN.tick(level.getBrightness(LightLayer.SKY, at) / 15F, 0.05F);
		if (fresh) {
			// Beim Betreten der Welt sofort das richtige Bild zeigen.
			MIST.jump(Fronts.mistAt(level, at));
			OPEN.jump(level.getBrightness(LightLayer.SKY, at) / 15F);
			fresh = false;
		}
		if (mc.isPaused()) return;
		RandomSource random = level.getRandom();
		Vec3 wind = Fronts.wind(level);
		particles(level, at, sky, wind, random);
		sounds(level, at, sky, storm, approach, random);
		if (mc.player != null) push(level, mc.player, sky, wind);
	}

	/** Über Wasser ist der Nebel dichter. */
	private static float waterFactor(ClientLevel level, BlockPos at) {
		BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at).below();
		return level.getFluidState(ground).is(FluidTags.WATER) ? 1.25F : 1;
	}

	// ---------- Partikel ----------

	private static void particles(ClientLevel level, BlockPos at, Sky sky, Vec3 wind, RandomSource random) {
		switch (sky) {
			case HAIL -> {
				for (int i = 0; i < 26; i++) fall(level, at, random, 14, WeatherParticles.HAIL, wind.scale(0.12), -1.0);
			}
			case SNOW -> {
				if (Fronts.state(level).front() == Front.COLD) for (int i = 0; i < 9; i++) fall(level, at, random, 16, WeatherParticles.BIG_FLAKE, wind.scale(0.015), -0.07);
			}
			case SANDSTORM -> gust(level, at, random, WeatherParticles.SAND_GUST, wind, 26);
			case BLIZZARD -> gust(level, at, random, WeatherParticles.SNOW_GUST, wind, 26);
			default -> {}
		}
		float mist = Fronts.mistAt(level, at);
		if (mist > 0 || Fronts.isMistComing(level)) {
			for (int i = 0; i < 3; i++) {
				BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at.offset(random.nextInt(49) - 24, 0, random.nextInt(49) - 24));
				if (Math.abs(top.getY() - at.getY()) > 20 || !level.getFluidState(top.below()).is(FluidTags.WATER)) continue;
				level.addParticle(WeatherParticles.MIST, top.getX() + random.nextDouble(), top.getY() + 0.2, top.getZ() + random.nextDouble(), (random.nextDouble() - 0.5) * 0.01, 0.001, (random.nextDouble() - 0.5) * 0.01);
			}
		}
		// Eisnebel glitzert in der Morgensonne.
		if (mist > 0.1F && isColdLand(level, at) && Math.floorMod(level.getOverworldClockTime(), 24000L) < 6000) {
			for (int i = 0; i < 2; i++) {
				Vec3 p = Vec3.atCenterOf(at).add((random.nextDouble() - 0.5) * 18, random.nextDouble() * 5 - 1.5, (random.nextDouble() - 0.5) * 18);
				if (Fronts.isExposed(level, BlockPos.containing(p))) level.addParticle(WeatherParticles.ICE_GLINT, p.x, p.y, p.z, 0, -0.01, 0);
			}
		}
		if (level.getGameTime() % 10 == 0 && (sky == Sky.SNOW || sky == Sky.BLIZZARD || mist > 0.3F)) breath(level, at, random);
	}

	private static boolean isColdLand(ClientLevel level, BlockPos pos) {
		return level.getBiome(pos).value().coldEnoughToSnow(pos, level.getSeaLevel());
	}

	private static void fall(ClientLevel level, BlockPos at, RandomSource random, int radius, SimpleParticleType type, Vec3 drift, double speed) {
		double x = at.getX() + 0.5 + (random.nextDouble() * 2 - 1) * radius, z = at.getZ() + 0.5 + (random.nextDouble() * 2 - 1) * radius;
		int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
		double y = at.getY() + (speed < -0.5 ? 9 + random.nextDouble() * 6 : random.nextDouble() * 12 - 3);
		if (y > ground + 0.5) level.addParticle(type, x, y, z, drift.x, speed, drift.z);
	}

	private static void gust(ClientLevel level, BlockPos at, RandomSource random, SimpleParticleType type, Vec3 wind, int count) {
		for (int i = 0; i < count; i++) {
			double x = at.getX() + 0.5 - wind.x * 7 + (random.nextDouble() * 2 - 1) * 13, z = at.getZ() + 0.5 - wind.z * 7 + (random.nextDouble() * 2 - 1) * 13;
			int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
			double y = Math.max(ground, at.getY() - 4) + 0.1 + random.nextDouble() * random.nextDouble() * 9;
			if (y > at.getY() - 6 && y < at.getY() + 14) level.addParticle(type, x, y, z, wind.x * (0.55 + random.nextDouble() * 0.35), (random.nextDouble() - 0.5) * 0.06, wind.z * (0.55 + random.nextDouble() * 0.35));
		}
	}

	private static void breath(ClientLevel level, BlockPos at, RandomSource random) {
		for (Animal animal : level.getEntitiesOfClass(Animal.class, new net.minecraft.world.phys.AABB(at).inflate(20))) {
			// Jedes Tier atmet in seinem eigenen Takt.
			if ((level.getGameTime() / 10 + animal.getId()) % 6 != 0 || animal.isInWater()) continue;
			Vec3 look = Vec3.directionFromRotation(animal.getXRot() * 0.5F, animal.yHeadRot);
			Vec3 mouth = animal.getEyePosition().add(look.scale(animal.getBbWidth() * 0.75)).add(0, -0.12, 0);
			for (int i = 0; i < 2; i++) level.addParticle(WeatherParticles.BREATH, mouth.x, mouth.y, mouth.z, look.x * 0.03 + random.nextGaussian() * 0.004, 0.008, look.z * 0.03 + random.nextGaussian() * 0.004);
		}
	}

	// ---------- Klang ----------

	private static void sounds(ClientLevel level, BlockPos at, Sky sky, Sky storm, float approach, RandomSource random) {
		long time = level.getGameTime();
		float open = 0.35F + 0.65F * OPEN.at(1);
		if (approach > 0 && approach < 1 && time % 110 == 0 && storm != Sky.CLOUDS) {
			Vec3 from = Fronts.wind(level).scale(-20 * (1.2 - approach));
			play(level, at.offset((int) from.x, 4, (int) from.z), WeatherSounds.RUMBLE, (0.4F + 0.5F * approach) * open, random);
		}
		if (sky == Sky.HAIL && time % 28 == 0) play(level, at.offset(random.nextInt(7) - 3, 3, random.nextInt(7) - 3), WeatherSounds.HAIL, 0.55F * open, random);
		if (sky == Sky.SANDSTORM && time % 58 == 0) play(level, at.offset(0, 2, 0), WeatherSounds.SANDSTORM, 0.7F * open, random);
		if (sky == Sky.BLIZZARD && time % 58 == 0) play(level, at.offset(0, 2, 0), WeatherSounds.BLIZZARD, 0.7F * open, random);
	}

	private static void play(ClientLevel level, BlockPos pos, SoundEvent sound, float volume, RandomSource random) {
		level.playLocalSound(pos, sound, SoundSource.WEATHER, volume, 0.92F + random.nextFloat() * 0.16F, false);
	}

	/** Gegen den Sturm kommt man langsamer voran, mit ihm etwas schneller. Wer steht, wird nicht weggeschoben. */
	private static void push(ClientLevel level, LocalPlayer player, Sky sky, Vec3 wind) {
		if (!sky.isGale() || !player.onGround() || player.isSpectator() || player.getAbilities().flying || player.isPassenger()
			|| !Fronts.isExposed(level, BlockPos.containing(player.getEyePosition()))) return;
		Vec3 v = player.getDeltaMovement();
		double along = v.x * wind.x + v.z * wind.z;
		if (v.horizontalDistanceSqr() < 4.0E-4) return;
		double change = along < 0 ? -along * 0.45 : along * 0.08;
		player.setDeltaMovement(v.add(wind.x * change, 0, wind.z * change));
	}

	// ---------- Nebel und Himmel, aufgerufen aus den Mixins ----------

	/** Helligkeit des Himmels über den Tag: 1 mittags, fast 0 nachts. */
	static float daylight(ClientLevel level) {
		double angle = Math.floorMod(level.getOverworldClockTime(), 24000L) / 24000.0 * Math.PI * 2;
		return Math.clamp((float) Math.sin(angle) * 2 + 0.5F, 0.07F, 1.0F);
	}

	public static void fog(FogData fog, ClientLevel level, float partial) {
		float open = OPEN.at(partial), day = daylight(level);
		if (open <= 0) return;
		// Nebel leuchtet schon in der Dämmerung heller als der übrige Himmel.
		float dawn = Mth.sqrt(day);
		float mist = Math.min(1.25F, MIST.at(partial)) * open, sand = SAND.at(partial) * open, snow = SNOW.at(partial) * open, hail = HAIL.at(partial) * open;
		if (hail > 0) tint(fog, 0.55F * day, 0.66F * day, 0.52F * day, 0.55F * hail);
		if (mist > 0) blend(fog, mist, 0, 34, 0.82F * dawn, 0.85F * dawn, 0.87F * dawn);
		if (sand > 0) blend(fog, sand, 2, 24, 0.82F * day, 0.67F * day, 0.45F * day);
		if (snow > 0) blend(fog, snow, 2, 27, 0.80F * day, 0.84F * day, 0.89F * day);
	}

	private static void blend(FogData fog, float amount, float start, float end, float r, float g, float b) {
		tint(fog, r, g, b, Math.min(1, amount * 1.6F));
		// Die Sichtweite schrumpft im Verhältnis, sonst wäre der Nebel sofort ganz da.
		fog.environmentalEnd = shrink(fog.environmentalEnd, end, amount);
		fog.environmentalStart = Math.min(fog.environmentalEnd * 0.6F, Mth.lerp(Math.min(1, amount), fog.environmentalStart, start));
		fog.skyEnd = shrink(fog.skyEnd, end * 1.5F, amount);
		fog.cloudEnd = shrink(fog.cloudEnd, end * 2, amount);
	}

	private static float shrink(float from, float to, float amount) {
		return from <= to ? from : (float) (Math.min(from, 400) * Math.pow(to / Math.min(from, 400), amount));
	}

	private static void tint(FogData fog, float r, float g, float b, float amount) {
		fog.color.set(Mth.lerp(amount, fog.color.x, r), Mth.lerp(amount, fog.color.y, g), Mth.lerp(amount, fog.color.z, b), fog.color.w);
	}

	/** Im dichten Nebel und im Sturm sieht man kein Morgenrot. */
	public static float clearness(float partial) {
		return 1 - Math.clamp(MIST.at(partial) * 1.3F + SAND.at(partial) + SNOW.at(partial), 0.0F, 1.0F);
	}

	/** Grünlicher Himmel vor dem Hagel, sandfarbener oder weißer im Sturm. */
	public static Vector3fc sky(Vector3fc usual, ClientLevel level, float partial) {
		float day = daylight(level), hail = HAIL.at(partial), sand = SAND.at(partial), snow = SNOW.at(partial);
		if (hail + sand + snow <= 0) return usual;
		Vector3f c = new Vector3f(usual);
		c.lerp(new Vector3f(0.36F, 0.50F, 0.38F).mul(day), 0.7F * hail);
		c.lerp(new Vector3f(0.82F, 0.67F, 0.45F).mul(day), sand);
		return c.lerp(new Vector3f(0.80F, 0.84F, 0.89F).mul(day), snow);
	}
}

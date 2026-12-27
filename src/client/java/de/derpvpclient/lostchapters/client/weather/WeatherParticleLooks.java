package de.derpvpclient.lostchapters.client.weather;

import de.derpvpclient.lostchapters.weather.WeatherParticles;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/** Aussehen und Bewegung der Wetter-Partikel. Sie prüfen den Boden über die Höhenkarte, das ist bei vielen Partikeln billiger. */
final class WeatherParticleLooks {
	private WeatherParticleLooks() {}

	private interface Maker {
		Falling make(ClientLevel level, double x, double y, double z, SpriteSet sprites);
	}

	static void init() {
		register(WeatherParticles.HAIL, Hail::new);
		register(WeatherParticles.BIG_FLAKE, Flake::new);
		register(WeatherParticles.SAND_GUST, Gust::new);
		register(WeatherParticles.SNOW_GUST, Gust::new);
		register(WeatherParticles.MIST, (l, x, y, z, s) -> new Puff(l, x, y, z, s, 1.3F, 140, 0.2F));
		register(WeatherParticles.BREATH, (l, x, y, z, s) -> new Puff(l, x, y, z, s, 0.09F, 24, 0.5F));
		register(WeatherParticles.ICE_GLINT, Glint::new);
	}

	private static void register(SimpleParticleType type, Maker maker) {
		ParticleProviderRegistry.getInstance().register(type, sprites -> (options, level, x, y, z, xa, ya, za, random) -> {
			Falling p = maker.make(level, x, y, z, sprites);
			p.setParticleSpeed(xa, ya, za);
			return p;
		});
	}

	/** Gemeinsame Bewegung: fliegt mit fester Geschwindigkeit, kennt nur den Boden unter dem offenen Himmel. */
	private abstract static class Falling extends SingleQuadParticle {
		Falling(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
			super(level, x, y, z, sprites.get(level.getRandom()));
		}

		@Override
		protected Layer getLayer() {
			return Layer.OPAQUE;
		}

		boolean step() {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;
			this.oRoll = this.roll;
			if (this.age++ >= this.lifetime) this.remove();
			return !this.removed;
		}

		double ground() {
			return this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(this.x), Mth.floor(this.z));
		}
	}

	private static class Hail extends Falling {
		private int bounces;

		Hail(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.lifetime = 60;
			this.quadSize = 0.055F + this.random.nextFloat() * 0.045F;
		}

		@Override
		public void tick() {
			if (!this.step()) return;
			this.yd -= 0.05;
			double ground = this.ground(), y = this.y + this.yd;
			if (y <= ground && this.y >= ground - 0.5) {
				boolean water = !this.level.getFluidState(net.minecraft.core.BlockPos.containing(this.x, ground - 0.5, this.z)).isEmpty();
				if (water) {
					this.level.addParticle(ParticleTypes.SPLASH, this.x, ground, this.z, 0, 0.1, 0);
					this.remove();
					return;
				}
				y = ground + 0.03;
				if (this.bounces++ == 0) {
					// Prallt einmal ordentlich ab und kullert dann aus.
					this.yd = 0.2 + this.random.nextDouble() * 0.14;
					this.xd = this.xd * 0.5 + this.random.nextGaussian() * 0.05;
					this.zd = this.zd * 0.5 + this.random.nextGaussian() * 0.05;
					this.lifetime = this.age + 26;
					if (this.random.nextInt(12) == 0) this.level.playLocalSound(this.x, ground, this.z, WeatherSounds.HAIL_HIT, SoundSource.WEATHER, 0.12F, 0.9F + this.random.nextFloat() * 0.5F, false);
				} else {
					this.yd *= -0.3;
					this.xd *= 0.6;
					this.zd *= 0.6;
				}
			}
			this.setPos(this.x + this.xd, y, this.z + this.zd);
		}
	}

	private static class Flake extends Falling {
		private final float phase = this.random.nextFloat() * Mth.TWO_PI, spin = (this.random.nextFloat() - 0.5F) * 0.06F;

		Flake(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.lifetime = 200;
			this.quadSize = 0.09F + this.random.nextFloat() * 0.06F;
		}

		@Override
		public void tick() {
			if (!this.step()) return;
			double ground = this.ground();
			if (this.y + this.yd <= ground + 0.05) {
				if (this.lifetime > this.age + 12) this.lifetime = this.age + 12;
				return;
			}
			// Schaukelt beim Fallen hin und her.
			this.roll += this.spin;
			double sway = Math.sin(this.age * 0.09 + this.phase) * 0.018;
			this.setPos(this.x + this.xd + sway, this.y + this.yd, this.z + this.zd + sway * 0.6);
		}
	}

	private static class Gust extends Falling {
		Gust(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.lifetime = 22 + this.random.nextInt(10);
			this.quadSize = 0.05F + this.random.nextFloat() * this.random.nextFloat() * 0.1F;
		}

		@Override
		public void tick() {
			if (!this.step()) return;
			double y = Math.max(this.ground() + 0.06, this.y + this.yd);
			if (y > this.y + 1.2) this.remove();
			this.yd += (this.random.nextDouble() - 0.5) * 0.02;
			this.setPos(this.x + this.xd, y, this.z + this.zd);
		}
	}

	private static class Puff extends Falling {
		private final float strength, size;

		Puff(ClientLevel level, double x, double y, double z, SpriteSet sprites, float size, int life, float strength) {
			super(level, x, y, z, sprites);
			this.lifetime = life + this.random.nextInt(life / 2);
			this.size = size * (0.7F + this.random.nextFloat() * 0.6F);
			this.strength = strength;
			this.alpha = 0;
			this.quadSize = this.size;
		}

		@Override
		protected Layer getLayer() {
			return Layer.TRANSLUCENT;
		}

		@Override
		public void tick() {
			if (!this.step()) return;
			float t = (float) this.age / this.lifetime;
			this.alpha = this.strength * Mth.sin(t * Mth.PI);
			this.quadSize = this.size * (0.7F + 0.6F * t);
			this.setPos(this.x + this.xd, this.y + this.yd, this.z + this.zd);
		}
	}

	private static class Glint extends Falling {
		Glint(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.lifetime = 14 + this.random.nextInt(14);
			this.quadSize = 0.05F;
		}

		@Override
		public void tick() {
			if (!this.step()) return;
			// Blitzt kurz auf, wie eine Eisnadel, die sich in der Sonne dreht.
			this.quadSize = 0.06F * Math.abs(Mth.sin(this.age * 0.4F));
			this.setPos(this.x, this.y + this.yd, this.z);
		}

		@Override
		protected int getLightCoords(float partial) {
			return 15728880;
		}
	}
}

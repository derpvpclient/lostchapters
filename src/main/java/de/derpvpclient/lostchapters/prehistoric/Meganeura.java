package de.derpvpclient.lostchapters.prehistoric;

import de.derpvpclient.lostchapters.entity.Dragonfly;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Riesenlibelle (Meganeura): zwei Blöcke Spannweite. Fliegt wie die Moorlibelle, aber weiter und höher,
 * und jagt kleines Getier aus dem Tag meganeura_prey im Flug.
 */
public class Meganeura extends Dragonfly {
	private @Nullable LivingEntity prey;
	/** Nach einem Fang eine Minute satt, damit sie ihr Revier nicht leer frisst. */
	private int fullUntil;

	public Meganeura(EntityType<? extends Meganeura> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Dragonfly.createAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.ATTACK_DAMAGE, 3.0);
	}

	@Override
	protected double cruiseSpeed() {
		return 0.45;
	}

	@Override
	protected int dashRange() {
		return 12;
	}

	@Override
	protected double maxHeight() {
		return 5.0;
	}

	@Override
	protected @Nullable LivingEntity findPrey(ServerLevel level) {
		if (this.prey != null && !this.prey.isAlive()) this.fullUntil = this.tickCount + 1200;
		if (this.prey != null && (!this.prey.isAlive() || this.prey.isInWater() || this.distanceToSqr(this.prey) > 400 || !this.hasLineOfSight(this.prey))) this.prey = null;
		if (this.prey == null && this.tickCount >= this.fullUntil && this.tickCount % 20 == 0) {
			this.prey = level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(12.0, 6.0, 12.0), e -> e.is(PrehistoricSetup.MEGANEURA_PREY) && !e.isInWater() && this.hasLineOfSight(e))
				.stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
		}
		return this.prey;
	}
}

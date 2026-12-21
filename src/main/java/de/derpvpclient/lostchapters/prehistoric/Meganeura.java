package de.derpvpclient.lostchapters.prehistoric;

import de.derpvpclient.lostchapters.entity.Dragonfly;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Meganeura: Riesenlibelle aus der Urzeit, so groß wie ein Huhn. Fliegt wie die Moorlibelle, nur dreimal so groß. */
public class Meganeura extends Dragonfly {
	public Meganeura(EntityType<? extends Meganeura> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Dragonfly.createAttributes().add(Attributes.MAX_HEALTH, 8.0);
	}
}

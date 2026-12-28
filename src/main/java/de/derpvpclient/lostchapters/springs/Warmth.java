package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.springs.entity.Tanuki;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/**
 * Wohlig warm: im heißen Quellwasser heilt man langsam, in Gesellschaft schneller. Danach hält die Wärme noch eine Weile an und schützt vor dem Erfrieren,
 * dreimal so lange wie das Bad, höchstens drei Minuten.
 */
public class Warmth extends MobEffect {
	private static final int START = 200, MOST = 3600, HEAL = 50, CALM = 100;
	private static final double COMPANY = 5;
	public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Ids.of("warmth"), new Warmth());
	/** Wie viel Leben dieses Bad schon gebracht hat. */
	private static final Map<LivingEntity, Float> HEALED = new WeakHashMap<>();

	private Warmth() {
		super(MobEffectCategory.BENEFICIAL, 0xF2A65A, SpringParticles.STEAM);
	}

	static void init() {}

	public static boolean isBathing(LivingEntity entity) {
		return entity.isAlive() && entity.level().getBlockState(entity.blockPosition()).is(SpringBlocks.HOT_SPRING_WATER);
	}

	/** Vom Quellwasser gerufen, solange jemand darin ist. */
	public static void soak(LivingEntity entity) {
		if (entity instanceof Enemy || entity.hasEffect(EFFECT) || !isBathing(entity)) return;
		HEALED.remove(entity);
		entity.addEffect(new MobEffectInstance(EFFECT, START, 0, true, false, true));
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int left, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity.getTicksFrozen() > 0) entity.setTicksFrozen(0);
		if (!isBathing(entity)) {
			HEALED.remove(entity);
			return true;
		}
		if (entity.tickCount % 20 == 0) {
			MobEffectInstance now = entity.getEffect(EFFECT);
			// Läuft ständig ab, deshalb 20 Ticks zum Ausgleich und 60 dazu.
			if (now != null) entity.addEffect(new MobEffectInstance(EFFECT, Math.min(MOST, now.getDuration() + 80), 0, true, false, true));
		}
		// Kein Heilbad mitten im Kampf.
		if (entity.getLastHurtByMob() != null && entity.tickCount - entity.getLastHurtByMobTimestamp() < CALM) return true;
		if (entity.tickCount % 5 != 0) return true;
		List<LivingEntity> company = level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(COMPANY), e -> e != entity && (e instanceof Player p && !p.isSpectator() || e instanceof Tanuki) && isBathing(e));
		if (entity instanceof ServerPlayer player && company.stream().anyMatch(e -> e instanceof Tanuki t && t.isBathing() && t.hasLeaf())) SpringAdvancements.award(player, "bath_company");
		int pause = switch (Math.min(3, company.size())) {
			case 0 -> HEAL;
			case 1 -> 40;
			case 2 -> 30;
			default -> 25;
		};
		if (entity.tickCount % pause != 0 || entity.getHealth() >= entity.getMaxHealth()) return true;
		float before = entity.getHealth();
		entity.heal(1);
		float healed = HEALED.merge(entity, entity.getHealth() - before, Float::sum);
		if (entity instanceof ServerPlayer player && healed >= 10 && player.getHealth() >= player.getMaxHealth()) SpringAdvancements.award(player, "good_as_new");
		return true;
	}
}

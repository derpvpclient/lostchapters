package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModTags;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Moorboden: nasser, weicher Torfschlamm. Wer darauf läuft, kommt nur schwer voran. Wer stehen bleibt, sinkt langsam ein.
 * Springen hilft raus, Moorstiefel (Tag lostchapters:prevents_sinking) verhindern das Einsinken ganz.
 */
public class BogSoilBlock extends Block {
	private static final VoxelShape SINKING = Shapes.empty();
	private static final int STILL_TICKS = 30;
	/** Pro Wesen: letzter gezählter Tick und Ticks ohne Bewegung (nur für Tiere und Monster, nur auf dem Server sinnvoll). */
	private static final java.util.Map<Entity, int[]> STILL = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
	/** Spieler: letzte Position und Ticks ohne Bewegung, vom Server gezählt. */
	private static final java.util.Map<ServerPlayer, double[]> PLAYER_STILL = new java.util.WeakHashMap<>();

	/**
	 * Einsinken bei Spielern als Effekt: Der Server entscheidet, der Effekt wird an den Client geschickt.
	 * So sehen Client und Server dieselbe Kollision, sonst setzt der Server den Spieler zurück und die Kamera wackelt.
	 */
	public static final Holder<MobEffect> SINKING_EFFECT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
		ResourceKey.create(Registries.MOB_EFFECT, Ids.of("sinking")), new MobEffect(MobEffectCategory.HARMFUL, 0x5a3e1e) {});

	public BogSoilBlock(Properties properties) {
		super(properties);
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) tickPlayer(player);
		});
	}

	private static void tickPlayer(ServerPlayer player) {
		BlockPos below = BlockPos.containing(player.getX(), player.getY() - 0.05, player.getZ());
		boolean onSoil = player.level().getBlockState(below).getBlock() instanceof BogSoilBlock && player.getY() - below.getY() >= 0.99;
		double[] last = PLAYER_STILL.computeIfAbsent(player, p -> new double[] {p.getX(), p.getY(), p.getZ(), 0});
		boolean moved = Math.abs(player.getX() - last[0]) > 0.02 || Math.abs(player.getZ() - last[2]) > 0.02 || player.getY() - last[1] > 0.02;
		last[0] = player.getX(); last[1] = player.getY(); last[2] = player.getZ();
		last[3] = onSoil && !moved && !protectedFromSinking(player) ? last[3] + 1 : 0;
		if (last[3] >= STILL_TICKS) player.addEffect(new MobEffectInstance(SINKING_EFFECT, 10, 0, false, false, true));
	}

	private static boolean protectedFromSinking(LivingEntity living) {
		if (living.getItemBySlot(EquipmentSlot.FEET).is(ModTags.PREVENTS_SINKING)) return true;
		if (living.getItemBySlot(EquipmentSlot.OFFHAND).is(de.derpvpclient.lostchapters.ModItems.HEART_OF_THE_BOG)) return true;
		return living.isSpectator();
	}

	public static boolean holdsUp(Entity entity) {
		if (!(entity instanceof LivingEntity living)) return true;
		// Spieler: nur der vom Server gesetzte Effekt zählt, damit beide Seiten gleich rechnen.
		if (living instanceof Player) return !living.hasEffect(SINKING_EFFECT);
		if (protectedFromSinking(living)) return true;
		// Tiere und Monster rechnet nur der Server. Wer sich bewegt oder springt, bleibt oben; Einsinken erst nach Stillstand.
		Vec3 motion = entity.getDeltaMovement();
		boolean moving = motion.horizontalDistanceSqr() > 0.0004 || motion.y > 0.05;
		int[] still = STILL.computeIfAbsent(entity, e -> new int[] {e.tickCount, 0});
		if (still[0] != entity.tickCount) {
			still[0] = entity.tickCount;
			still[1] = moving ? 0 : still[1] + 1;
		} else if (moving) {
			still[1] = 0;
		}
		return still[1] < STILL_TICKS;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (context instanceof EntityCollisionContext ec && ec.getEntity() != null) { // auch im Platzierungs-Kontext: den nutzt der Server beim Prüfen von Spielerbewegungen
			Entity entity = ec.getEntity();
			if (!holdsUp(entity) && context.isAbove(Shapes.block(), pos, false)) {
				return SINKING;
			}
			if (entity.getBoundingBox().minY < pos.getY() + 0.99) {
				return SINKING; // schon drin: nicht nach oben schieben, man muss rausspringen
			}
		}
		return Shapes.block();
	}

	@Override
	protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
		if (!(entity instanceof LivingEntity)) return;
		entity.makeStuckInBlock(state, new Vec3(0.6, 0.12, 0.6));
		if (level instanceof ServerLevel serverLevel && entity.tickCount % 20 == 0) {
			BlockPos eyes = BlockPos.containing(entity.getEyePosition());
			if (eyes.equals(pos)) {
				entity.hurtServer(serverLevel, level.damageSources().inWall(), 1.0f);
			}
		}
	}
}

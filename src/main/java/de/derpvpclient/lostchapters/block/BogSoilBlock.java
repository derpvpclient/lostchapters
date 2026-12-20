package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.ModTags;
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
	/** Pro Wesen: letzter gezählter Tick und Ticks ohne Bewegung. Client und Server zählen getrennt. */
	private static final java.util.Map<Entity, int[]> STILL = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

	public BogSoilBlock(Properties properties) {
		super(properties);
	}

	public static boolean holdsUp(Entity entity) {
		if (!(entity instanceof LivingEntity living)) return true;
		if (living.getItemBySlot(EquipmentSlot.FEET).is(ModTags.PREVENTS_SINKING)) return true;
		if (living.getItemBySlot(EquipmentSlot.OFFHAND).is(de.derpvpclient.lostchapters.ModItems.HEART_OF_THE_BOG)) return true;
		if (living.isSpectator()) return true;
		// Wer sich bewegt oder springt, bleibt oben. Einsinken erst nach STILL_TICKS Stillstand,
		// sonst kippt die Kollision bei langsamem Laufen jeden Tick um und die Kamera wackelt.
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
		if (context instanceof EntityCollisionContext ec && ec.getEntity() != null && !context.isPlacement()) {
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

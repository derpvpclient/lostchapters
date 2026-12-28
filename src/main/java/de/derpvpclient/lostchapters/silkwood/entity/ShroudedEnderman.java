package de.derpvpclient.lostchapters.silkwood.entity;

import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Verhüllter Enderman: Seide über den Augen, Anstarren stört ihn nicht. Dafür hört er rennen, springen und Blockgeräusche. Wer schleicht, bleibt unbemerkt. */
public class ShroudedEnderman extends Enderman {
	private static final EntityDataAccessor<Boolean> LISTENING = SynchedEntityData.defineId(ShroudedEnderman.class, EntityDataSerializers.BOOLEAN);
	public static final int HEARING = 14, LISTEN = 22, FORGET = 240;
	private static final java.util.Set<Holder<GameEvent>> LOUD = java.util.Set.of(GameEvent.HIT_GROUND, GameEvent.BLOCK_PLACE, GameEvent.BLOCK_DESTROY, GameEvent.BLOCK_OPEN, GameEvent.BLOCK_CLOSE,
		GameEvent.BLOCK_ACTIVATE, GameEvent.CONTAINER_OPEN, GameEvent.CONTAINER_CLOSE, GameEvent.INSTRUMENT_PLAY, GameEvent.EXPLODE);
	private final DynamicGameEventListener<Ears> ears = new DynamicGameEventListener<>(new Ears());
	private @Nullable Player heard;
	private int listen, quiet;
	/** Für die weiche Bewegung (nur Client): 1 = Kopf lauschend geneigt. */
	public float tilt, oTilt;

	public ShroudedEnderman(EntityType<? extends ShroudedEnderman> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8, 0.0F));
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(LISTENING, false);
	}

	public boolean isListening() {
		return this.entityData.get(LISTENING);
	}

	@Override
	public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> action) {
		if (this.level() instanceof ServerLevel level) action.accept(this.ears, level);
	}

	/** Laut ist: rennen, aufkommen, Blöcke setzen, abbauen und bedienen. Schleichen macht alles leise, was mit den Füßen passiert. */
	private static boolean loud(Holder<GameEvent> event, Player p) {
		if (event.is(GameEvent.STEP)) return p.isSprinting() && !p.isCrouching();
		if (event.is(GameEvent.HIT_GROUND)) return !p.isCrouching();
		return LOUD.contains(event);
	}

	private boolean hear(Player p) {
		if (this.isNoAi() || !this.isAlive() || p.isCreative() || p.isSpectator()) return false;
		this.quiet = 0;
		if (this.getTarget() != null || this.listen > 0) return true;
		this.heard = p;
		this.listen = LISTEN;
		this.entityData.set(LISTENING, true);
		this.getNavigation().stop();
		this.playSound(SilkMobSounds.ENDERMAN_LISTEN, 1.2F, 1.0F);
		return true;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.listen > 0) {
			this.getNavigation().stop();
			if (this.heard != null) Flight.face(this, this.heard.getX(), this.heard.getZ(), 8);
			if (--this.listen > 0) return;
			this.entityData.set(LISTENING, false);
			if (this.heard != null && this.heard.isAlive() && this.heard.distanceTo(this) < HEARING * 2) this.setTarget(this.heard);
			this.heard = null;
			this.quiet = 0;
			return;
		}
		LivingEntity target = this.getTarget();
		if (target == null) return;
		// Bleibt es lange still, verliert er die Spur.
		if (++this.quiet > FORGET && target.distanceTo(this) > 3) {
			this.stopBeingAngry();
			this.setTarget(null);
		} else if (this.tickCount % 50 == 0 && this.quiet < 60 && target.distanceTo(this) > 8) {
			Vec3 near = target.position().add(this.position().subtract(target.position()).normalize().scale(3));
			this.teleport(near.x, near.y + 1, near.z);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) return;
		this.oTilt = this.tilt;
		this.tilt = Math.clamp(this.tilt + (this.isListening() ? 0.2F : -0.1F), 0.0F, 1.0F);
	}

	private class Ears implements GameEventListener {
		private final PositionSource source = new EntityPositionSource(ShroudedEnderman.this, 2.5F);

		@Override
		public PositionSource getListenerSource() {
			return this.source;
		}

		@Override
		public int getListenerRadius() {
			return HEARING;
		}

		@Override
		public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 at) {
			return context.sourceEntity() instanceof Player p && loud(event, p) && hear(p);
		}
	}
}

package de.derpvpclient.lostchapters.springs.entity;

import de.derpvpclient.lostchapters.springs.SpringAdvancements;
import de.derpvpclient.lostchapters.springs.SpringBlocks;
import de.derpvpclient.lostchapters.springs.SpringSounds;
import de.derpvpclient.lostchapters.springs.SpringTags;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Marderhund: badet gern in heißen Quellen und legt sich dabei ein Blatt auf den Kopf. Wer mit ihm badet, heilt schneller. Man kann ihm auch selbst Laub aufsetzen. */
public class Tanuki extends Animal {
	private static final EntityDataAccessor<Boolean> BATHING = SynchedEntityData.defineId(Tanuki.class, EntityDataSerializers.BOOLEAN);
	private int bathDelay = 100;
	/** Nur Client: 0 steht, 1 sitzt im Bad. */
	public float sit, oSit;

	public Tanuki(EntityType<? extends Tanuki> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 2.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.15, s -> s.is(SpringTags.TANUKI_FOOD), false));
		this.goalSelector.addGoal(4, new BathGoal());
		this.goalSelector.addGoal(5, new FloatGoal(this));
		this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 7.0F));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(BATHING, false);
	}

	public boolean isBathing() {
		return this.entityData.get(BATHING);
	}

	public void setBathing(boolean bathing) {
		this.entityData.set(BATHING, bathing);
	}

	// ---------- Blatt ----------

	public boolean hasLeaf() {
		return this.leaf() != null;
	}

	/** Laub auf dem Kopf, null ohne. */
	public @Nullable BlockState leaf() {
		ItemStack stack = this.getItemBySlot(EquipmentSlot.HEAD);
		return stack.is(ItemTags.LEAVES) && stack.getItem() instanceof BlockItem item ? item.getBlock().defaultBlockState() : null;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean put = stack.is(ItemTags.LEAVES) && !stack.is(this.getItemBySlot(EquipmentSlot.HEAD).getItem()), take = stack.isEmpty() && player.isSecondaryUseActive() && this.hasLeaf();
		if (!put && !take) return super.mobInteract(player, hand);
		if (this.level() instanceof ServerLevel level) {
			ItemStack old = this.getItemBySlot(EquipmentSlot.HEAD);
			// Was er selbst gefunden hat, ist nur ein Blatt und kein ganzer Laubblock.
			if (!old.isEmpty() && this.getDropChances().byEquipment(EquipmentSlot.HEAD) > 0) this.spawnAtLocation(level, old.copy());
			this.setItemSlot(EquipmentSlot.HEAD, put ? stack.copyWithCount(1) : ItemStack.EMPTY);
			this.setGuaranteedDrop(EquipmentSlot.HEAD);
			this.playSound(SoundEvents.AZALEA_LEAVES.placeSound().orElseThrow().value(), 1.0F, 1.1F);
			if (put) {
				stack.consume(1, player);
				this.setPersistenceRequired();
				if (player instanceof ServerPlayer p) SpringAdvancements.award(p, "leaf_hat");
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** Pflückt sich ein Blatt von einem Baum in der Nähe, sonst findet er ein Eichenblatt. Der Baum behält seinen Block. */
	private void findLeaf() {
		Block leaf = Blocks.OAK_LEAVES;
		for (int i = 0; i < 60; i++) {
			BlockState state = this.level().getBlockState(this.blockPosition().offset(this.random.nextInt(17) - 8, this.random.nextInt(9) - 1, this.random.nextInt(17) - 8));
			if (new ItemStack(state.getBlock()).is(ItemTags.LEAVES)) {
				leaf = state.getBlock();
				break;
			}
		}
		this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(leaf));
		this.setDropChance(EquipmentSlot.HEAD, 0);
		this.playSound(SoundEvents.AZALEA_LEAVES.placeSound().orElseThrow().value(), 0.7F, 1.2F);
	}

	// ---------- Tier ----------

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) {
			if (this.bathDelay > 0) this.bathDelay--;
			return;
		}
		this.oSit = this.sit;
		this.sit = Math.clamp(this.sit + (this.isBathing() ? 0.1F : -0.15F), 0.0F, 1.0F);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(SpringTags.TANUKI_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return SpringEntities.TANUKI.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isBathing() ? SpringSounds.TANUKI_RELAX : SpringSounds.TANUKI_AMBIENT;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SpringSounds.TANUKI_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SpringSounds.TANUKI_DEATH;
	}

	/** Sucht sich einen flachen Platz in der Quelle, setzt sich hinein und genießt. */
	private class BathGoal extends Goal {
		private @Nullable BlockPos seat;
		private int ticks, way;

		BathGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		private boolean isSeat(BlockPos p) {
			Level level = Tanuki.this.level();
			return level.getBlockState(p).is(SpringBlocks.HOT_SPRING_WATER) && level.getBlockState(p.above()).isAir() && level.getBlockState(p.below()).isCollisionShapeFullBlock(level, p.below())
				&& level.getEntitiesOfClass(Tanuki.class, new net.minecraft.world.phys.AABB(p), t -> t != Tanuki.this && t.isBathing()).isEmpty();
		}

		@Override
		public boolean canUse() {
			if (Tanuki.this.bathDelay > 0 || Tanuki.this.isInLove()) return false;
			Tanuki.this.bathDelay = 60;
			BlockPos best = null;
			for (BlockPos p : BlockPos.betweenClosed(Tanuki.this.blockPosition().offset(-12, -4, -12), Tanuki.this.blockPosition().offset(12, 3, 12))) {
				if (!Tanuki.this.level().getBlockState(p).is(SpringBlocks.HOT_SPRING_WATER) || !this.isSeat(p)) continue;
				// Etwas Zufall, damit nicht alle an derselben Stelle sitzen.
				if (best == null || p.distSqr(Tanuki.this.blockPosition()) < best.distSqr(Tanuki.this.blockPosition()) && Tanuki.this.random.nextInt(3) > 0) best = p.immutable();
			}
			this.seat = best;
			return best != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.seat != null && this.ticks > 0 && this.way < 300 && Tanuki.this.hurtTime == 0 && !Tanuki.this.isInLove();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 900 + Tanuki.this.random.nextInt(1200);
			this.way = 0;
		}

		@Override
		public void tick() {
			if (this.seat == null) return;
			Vec3 to = Vec3.atBottomCenterOf(this.seat), off = to.subtract(Tanuki.this.position());
			if (!Tanuki.this.isBathing()) {
				if (off.horizontalDistanceSqr() > 0.6 || Math.abs(off.y) > 1.2) {
					if (this.way++ % 10 == 0) {
						if (off.horizontalDistanceSqr() > 6) Tanuki.this.getNavigation().moveTo(to.x, to.y, to.z, 0, 1.0);
						else {
							// Die letzten Schritte ins Wasser ohne Wegsuche.
							Tanuki.this.getNavigation().stop();
							Tanuki.this.getMoveControl().setWantedPosition(to.x, to.y, to.z, 0.9);
						}
					}
					return;
				}
				if (!this.isSeat(this.seat)) {
					this.seat = null;
					return;
				}
				Tanuki.this.getNavigation().stop();
				Tanuki.this.setBathing(true);
			}
			if (this.ticks % 40 == 0 && !this.isSeat(this.seat)) {
				this.seat = null;
				return;
			}
			this.ticks--;
			// Sanft an den Platz ziehen, das Wasser trägt ihn sonst fort.
			Tanuki.this.setDeltaMovement(off.x * 0.1, Math.clamp(off.y * 0.2, -0.1, 0.1), off.z * 0.1);
			Player guest = Tanuki.this.level().getNearestPlayer(Tanuki.this, 7);
			if (guest != null) Tanuki.this.getLookControl().setLookAt(guest, 10, 20);
			// Kommt ein Spieler dazu, bleibt er länger sitzen.
			if (guest != null && this.ticks < 200 && guest.isInWater()) this.ticks = 200;
			if (!Tanuki.this.hasLeaf() && !Tanuki.this.isBaby() && Tanuki.this.random.nextInt(120) == 0) Tanuki.this.findLeaf();
			if (Tanuki.this.hasLeaf() && Tanuki.this.random.nextInt(200) == 0 && Tanuki.this.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.HEART, Tanuki.this.getX(), Tanuki.this.getY() + 1.3, Tanuki.this.getZ(), 1, 0.1, 0.05, 0.1, 0);
		}

		@Override
		public void stop() {
			Tanuki.this.setBathing(false);
			Tanuki.this.bathDelay = 1200 + Tanuki.this.random.nextInt(2400);
			this.seat = null;
		}
	}
}

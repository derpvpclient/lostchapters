package de.derpvpclient.lostchapters.prehistoric;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Brachiosaurus: friedlicher Riese, fünf Blöcke hoch. Zupft hoch oben in den Baumkronen, dabei fallen Setzlinge und Stöcke herunter.
 * Der Baum bleibt heil. Wer ihn schlägt, steht unter seinen Füßen: Er stampft auf und stößt alles um sich weg.
 */
public class Brachiosaurus extends PrehistoricAnimal {
	public static final int BROWSE = 1;
	public static final int STOMP = 2;
	private static final int STOMP_TICKS = 24;

	public Brachiosaurus(EntityType<? extends Brachiosaurus> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.MOVEMENT_SPEED, 0.16).add(Attributes.ATTACK_DAMAGE, 8.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.1);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, s -> s.is(PrehistoricSetup.PLANT_EATER_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(5, new BrowseGoal());
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(PrehistoricSetup.PLANT_EATER_FOOD);
	}

	@Override
	protected Block egg() {
		return PrehistoricSetup.BRACHIOSAURUS_EGG;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.action() != STOMP) return;
		this.getNavigation().stop();
		int t = this.tickCount - this.actionStart;
		if (t == 15) this.stomp(level);
		if (t >= STOMP_TICKS) this.setAction(IDLE);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		// Er hebt erst die Vorderbeine: Zeit genug, wegzulaufen.
		if (hurt && this.isAlive() && !this.isBaby() && this.action() != STOMP && source.getEntity() instanceof LivingEntity attacker && this.distanceToSqr(attacker) < 36) {
			this.setAction(STOMP);
			this.playSound(PrehistoricSetup.sound("brachiosaurus", "warn"), 2.0F, 1.0F);
		}
		return hurt;
	}

	private void stomp(ServerLevel level) {
		this.playSound(SoundEvents.RAVAGER_STUNNED, 2.0F, 0.5F);
		BlockState ground = level.getBlockState(this.getBlockPosBelowThatAffectsMyMovement());
		if (!ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1, this.getZ(), 80, 2.0, 0.1, 2.0, 0.2);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5, 0.5, 2.5), e -> !(e instanceof PrehistoricAnimal) && e.onGround())) {
			float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
			if (!e.hurtServer(level, this.damageSources().mobAttack(this), damage)) continue;
			e.knockback(1.4, this.getX() - e.getX(), this.getZ() - e.getZ(), this.damageSources().mobAttack(this), damage);
		}
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.RAVAGER_STEP, this.isBaby() ? 0.2F : 0.8F, 0.6F);
	}

	/** Sucht Laub in Kopfhöhe, geht hin und zupft vier Sekunden daran. */
	private class BrowseGoal extends Goal {
		private @Nullable BlockPos leaves;
		private int eating;
		private int walking;

		BrowseGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			Brachiosaurus self = Brachiosaurus.this;
			if (self.isBaby() || self.action() != IDLE || self.getRandom().nextInt(reducedTickDelay(160)) != 0) return false;
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int i = 0; i < 80; i++) {
				pos.set(self.getBlockX() + self.getRandom().nextInt(21) - 10, self.getBlockY() + 3 + self.getRandom().nextInt(4), self.getBlockZ() + self.getRandom().nextInt(21) - 10);
				if (self.level().getBlockState(pos).getBlock() instanceof LeavesBlock) {
					this.leaves = pos.immutable();
					return true;
				}
			}
			return false;
		}

		@Override
		public void start() {
			this.eating = 0;
			this.walking = 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.leaves != null && this.eating < 80 && this.walking < 200 && Brachiosaurus.this.action() != STOMP
				&& Brachiosaurus.this.level().getBlockState(this.leaves).getBlock() instanceof LeavesBlock;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			Brachiosaurus self = Brachiosaurus.this;
			Vec3 at = Vec3.atCenterOf(this.leaves);
			self.getLookControl().setLookAt(at.x, self.getEyeY(), at.z);
			double dx = at.x - self.getX(), dz = at.z - self.getZ();
			if (dx * dx + dz * dz > 16.0) {
				this.walking++;
				if (this.walking % 20 == 1) self.getNavigation().moveTo(at.x, self.getY(), at.z, 1.0);
				return;
			}
			self.getNavigation().stop();
			self.setAction(BROWSE);
			this.eating++;
			ServerLevel level = (ServerLevel) self.level();
			BlockState state = level.getBlockState(this.leaves);
			if (this.eating % 16 == 0) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, 12, 0.4, 0.4, 0.4, 0.05);
				self.playSound(SoundEvents.SNIFFER_EAT, 1.0F, 0.6F);
				// Nur die normale Beute von Laub, mehrmals gewürfelt. Der Block bleibt stehen.
				Block.dropResources(state, level, this.leaves);
			}
			if (this.eating == 80) self.heal(4.0F);
		}

		@Override
		public void stop() {
			this.leaves = null;
			if (Brachiosaurus.this.action() == BROWSE) Brachiosaurus.this.setAction(IDLE);
		}
	}
}

package de.derpvpclient.lostchapters.silkwood.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Kugelkäfer: rollt eine Kugel aus Endstein vor sich her. Zerbricht sie, liegt manchmal eine Enderperle darin, und er rollt sich eine neue. */
public class BallBeetle extends Animal {
	private static final EntityDataAccessor<Integer> BALL = SynchedEntityData.defineId(BallBeetle.class, EntityDataSerializers.INT);
	public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, de.derpvpclient.lostchapters.Ids.of("ball_beetle_food"));
	/** So viele Ticks rollt er an einer neuen Kugel. */
	public static final int FULL = 100, REST = 1200;
	private int rest;
	/** Nur Client: Größe der Kugel und wie weit sie sich gedreht hat. */
	public float size = 1, oSize = 1, roll, oRoll;

	public BallBeetle(EntityType<? extends BallBeetle> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ARMOR, 6.0).add(Attributes.MOVEMENT_SPEED, 0.17).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.02F));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(BALL, FULL);
	}

	public boolean hasBall() {
		return this.entityData.get(BALL) >= FULL;
	}

	/** Lässt die Pause bis zur nächsten Kugel schneller vergehen. */
	public void hurry() {
		this.rest = 0;
	}

	private boolean before(Vec3 from) {
		Vec3 way = new Vec3(from.x - this.getX(), 0, from.z - this.getZ());
		return way.lengthSqr() > 0.01 && way.normalize().dot(Vec3.directionFromRotation(0, this.yBodyRot)) > 0.2;
	}

	/** Wer von vorn oder mit einer Spitzhacke schlägt, trifft die Kugel und nicht den Käfer. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.hasBall() && source.getDirectEntity() instanceof Player player && (this.before(player.position()) || player.getMainHandItem().is(ItemTags.PICKAXES))) {
			this.breakBall(level);
			return true;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (this.hasBall() && stack.is(ItemTags.PICKAXES)) {
			if (this.level() instanceof ServerLevel level) {
				this.breakBall(level);
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	public void breakBall(ServerLevel level) {
		this.entityData.set(BALL, 0);
		this.rest = REST + this.random.nextInt(REST);
		Vec3 at = this.position().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(0.6));
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState()), at.x, at.y + 0.5, at.z, 40, 0.3, 0.3, 0.3, 0.05);
		this.playSound(SilkMobSounds.BEETLE_BREAK, 1.0F, this.getVoicePitch());
		if (this.isBaby()) return;
		this.spawnAtLocation(level, new ItemStack(Items.END_STONE, 1 + this.random.nextInt(2)));
		if (this.random.nextInt(8) == 0) this.spawnAtLocation(level, new ItemStack(Items.ENDER_PEARL));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.hasBall()) {
			if (this.getDeltaMovement().horizontalDistanceSqr() > 0.0009 && this.tickCount % 24 == 0) this.playSound(SilkMobSounds.BEETLE_ROLL, 0.35F, this.getVoicePitch());
			return;
		}
		if (this.rest > 0) {
			this.rest--;
			return;
		}
		// Neue Kugel: Auf Endstein bleibt er stehen und schabt sie zusammen, der Boden bleibt heil.
		BlockPos below = this.getOnPos();
		BlockState ground = level.getBlockState(below);
		if (!ground.is(Blocks.END_STONE) && !ground.is(de.derpvpclient.lostchapters.silkwood.SilkTags.SILK_GROUND)) return;
		this.getNavigation().stop();
		int ball = this.entityData.get(BALL) + 1;
		this.entityData.set(BALL, ball);
		if (ball % 8 != 0) return;
		Vec3 at = this.position().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(0.7));
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState()), at.x, at.y + 0.1, at.z, 6, 0.2, 0.05, 0.2, 0.02);
		this.playSound(SilkMobSounds.BEETLE_ROLL, 0.5F, 1.2F);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) return;
		this.oSize = this.size;
		this.size += (Math.min(1, this.entityData.get(BALL) / (float) FULL) - this.size) * (this.entityData.get(BALL) == 0 ? 1 : 0.4F);
		this.oRoll = this.roll;
		double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
		// Halbmesser der Kugel: ein halber Block.
		this.roll += (float) Math.sqrt(dx * dx + dz * dz) * 2 + (this.size > 0.01F && this.size < 0.98F ? 0.25F : 0);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return SilkMobs.BALL_BEETLE.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SilkMobSounds.BEETLE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SilkMobSounds.BEETLE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SilkMobSounds.BEETLE_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Ball", this.entityData.get(BALL));
		output.putInt("Rest", this.rest);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(BALL, input.getIntOr("Ball", FULL));
		this.rest = input.getIntOr("Rest", 0);
	}
}

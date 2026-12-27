package de.derpvpclient.lostchapters.weather.entity;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import de.derpvpclient.lostchapters.weather.WeatherAdvancements;
import de.derpvpclient.lostchapters.weather.WeatherParticles;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Staubteufel: ein Wirbel aus Sand, den es nur im Sandsturm gibt. Er saugt herumliegende Gegenstände ein und schleudert Spieler in die Luft.
 * Waffen fahren fast wirkungslos hindurch, Wasser löst ihn auf, und dann fällt alles Eingesaugte wieder heraus.
 */
public class DustDevil extends Monster {
	/** So viele eingesaugte Dinge sieht man im Wirbel kreisen. */
	public static final int SHOWN = 4;
	private static final int CAPACITY = 24, WINDUP = 22;
	@SuppressWarnings("unchecked")
	private static final EntityDataAccessor<ItemStack>[] ITEMS = new EntityDataAccessor[SHOWN];
	private static final EntityDataAccessor<Integer> SPIN_UP = SynchedEntityData.defineId(DustDevil.class, EntityDataSerializers.INT);

	static {
		for (int i = 0; i < SHOWN; i++) ITEMS[i] = SynchedEntityData.defineId(DustDevil.class, EntityDataSerializers.ITEM_STACK);
	}

	private final List<ItemStack> swallowed = new ArrayList<>();
	private int rest, calm;
	/** Nur Client: aufgelaufene Drehung, schneller vor dem Schleudern. */
	public float spin, oSpin, rush, oRush;

	public DustDevil(EntityType<? extends DustDevil> type, Level level) {
		super(type, level);
		this.xpReward = 5;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.FOLLOW_RANGE, 20.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal(this, 1.0, 20.0F));
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0, 20));
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		for (EntityDataAccessor<ItemStack> item : ITEMS) data.define(item, ItemStack.EMPTY);
		data.define(SPIN_UP, 0);
	}

	public ItemStack shown(int i) {
		return this.entityData.get(ITEMS[i]);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		int windup = this.entityData.get(SPIN_UP);
		if (!(this.level() instanceof ServerLevel level)) {
			this.oRush = this.rush;
			this.rush = Math.clamp(this.rush + (windup > 0 ? 0.08F : -0.05F), 0.0F, 1.0F);
			this.oSpin = this.spin;
			this.spin += 0.35F + 0.65F * this.rush;
			for (int i = 0; i < 2 + (int) (4 * this.rush); i++) {
				double a = this.random.nextDouble() * Math.PI * 2, r = 0.4 + this.random.nextDouble() * 1.1;
				this.level().addParticle(WeatherParticles.SAND_GUST, this.getX() + Math.cos(a) * r, this.getY() + 0.1 + this.random.nextDouble() * 0.8, this.getZ() + Math.sin(a) * r, -Math.sin(a) * 0.12, 0.04, Math.cos(a) * 0.12);
			}
			return;
		}
		if (this.isInWaterOrRain()) {
			this.dissolve(level, null);
			return;
		}
		if (this.tickCount % 34 == 1) this.playSound(WeatherSounds.DUST_DEVIL_WHIRL, 0.8F, 0.9F + this.random.nextFloat() * 0.2F);
		// Ohne Sandsturm fällt er nach kurzer Zeit in sich zusammen.
		if (Fronts.skyAt(level, this.blockPosition()) == Sky.SANDSTORM) this.calm = 0;
		else if (++this.calm > 300 && !this.hasCustomName()) {
			this.fallApart(level);
			this.discard();
			return;
		}
		this.suck(level);
		this.launch(level, windup);
	}

	private void suck(ServerLevel level) {
		if (this.swallowed.size() >= CAPACITY) return;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(4, 1.5, 4), e -> !e.hasPickUpDelay())) {
			Vec3 way = this.position().add(0, 0.8, 0).subtract(item.position());
			if (way.horizontalDistanceSqr() < 1.2) {
				this.swallowed.add(item.getItem().copy());
				item.discard();
				this.showItems();
				this.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 0.6F);
				if (this.swallowed.size() >= CAPACITY) return;
			} else {
				item.setDeltaMovement(item.getDeltaMovement().scale(0.7).add(way.normalize().scale(0.12)).add(0, 0.03, 0));
				item.needsSync = true;
			}
		}
	}

	private void showItems() {
		for (int i = 0; i < SHOWN; i++) this.entityData.set(ITEMS[i], i < this.swallowed.size() ? this.swallowed.get(this.swallowed.size() - 1 - i).copyWithCount(1) : ItemStack.EMPTY);
	}

	/** Dreht erst hörbar und sichtbar auf, dann schleudert er, wer noch zu nah steht. */
	private void launch(ServerLevel level, int windup) {
		if (this.rest > 0) {
			this.rest--;
			return;
		}
		LivingEntity target = this.getTarget();
		if (windup == 0) {
			if (target == null || this.distanceToSqr(target) > 2.4 * 2.4) return;
			this.entityData.set(SPIN_UP, WINDUP);
			this.playSound(WeatherSounds.DUST_DEVIL_WHIRL, 1.2F, 1.4F);
			return;
		}
		this.getNavigation().stop();
		this.entityData.set(SPIN_UP, windup - 1);
		if (windup > 1) return;
		this.rest = 90;
		boolean hit = false;
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.1, 0, 1.1), e -> !(e instanceof DustDevil))) {
			if (e instanceof Player p && (p.isSpectator() || p.isCreative())) continue;
			Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.45);
			e.setDeltaMovement(away.x, 0.95, away.z);
			e.needsSync = true;
			if (e instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p));
			hit = true;
		}
		if (hit) this.playSound(WeatherSounds.DUST_DEVIL_LAUNCH, 1.0F, 1.0F);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean bucket = stack.is(Items.WATER_BUCKET), bottle = stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
		if (!bucket && !bottle) return super.mobInteract(player, hand);
		if (this.level() instanceof ServerLevel level) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(bucket ? Items.BUCKET : Items.GLASS_BOTTLE)));
			this.playSound(bucket ? SoundEvents.BUCKET_EMPTY : SoundEvents.BOTTLE_EMPTY, 1.0F, 1.0F);
			this.dissolve(level, player);
		}
		return InteractionResult.SUCCESS;
	}

	private void dissolve(ServerLevel level, @org.jspecify.annotations.Nullable Player by) {
		if (!this.isAlive()) return;
		for (ServerPlayer p : level.players()) if (p == by || by == null && p.distanceToSqr(this) < 12 * 12) WeatherAdvancements.award(p, "sand_in_the_gears");
		level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY(0.5), this.getZ(), 40, 0.6, 0.9, 0.6, 0.1);
		super.hurtServer(level, by == null ? level.damageSources().drown() : level.damageSources().playerAttack(by), Float.MAX_VALUE);
	}

	@Override
	public boolean isSensitiveToWater() {
		return true;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.getDirectEntity() instanceof AbstractThrownPotion) {
			this.dissolve(level, source.getEntity() instanceof Player p ? p : null);
			return true;
		}
		if (source.is(DamageTypeTags.IS_FALL)) return false;
		// Klingen und Pfeile wirbeln nur etwas Sand auf.
		return super.hurtServer(level, source, source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount : amount * 0.3F);
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean byPlayer) {
		super.dropCustomDeathLoot(level, source, byPlayer);
		this.fallApart(level);
	}

	private void fallApart(ServerLevel level) {
		for (ItemStack stack : this.swallowed) this.spawnAtLocation(level, stack);
		this.swallowed.clear();
		this.showItems();
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), this.getX(), this.getY(0.4), this.getZ(), 80, 0.6, 0.9, 0.6, 0.1);
	}

	/** Trägt fremde Gegenstände, darum verschwindet er damit nicht einfach. */
	@Override
	public boolean removeWhenFarAway(double distance) {
		return this.swallowed.isEmpty();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		var list = out.list("Swallowed", ItemStack.CODEC);
		this.swallowed.forEach(list::add);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		this.swallowed.clear();
		in.list("Swallowed", ItemStack.CODEC).ifPresent(list -> list.forEach(this.swallowed::add));
		this.showItems();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return WeatherSounds.DUST_DEVIL_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return WeatherSounds.DUST_DEVIL_DEATH;
	}

	@Override
	protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {}
}

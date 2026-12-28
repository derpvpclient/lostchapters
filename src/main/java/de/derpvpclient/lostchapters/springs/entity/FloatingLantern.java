package de.derpvpclient.lostchapters.springs.entity;

import de.derpvpclient.lostchapters.springs.SpringAdvancements;
import de.derpvpclient.lostchapters.springs.SpringBlocks;
import de.derpvpclient.lostchapters.springs.SpringSounds;
import de.derpvpclient.lostchapters.springs.block.PaperLanternBlock;
import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Angezündete Papierlaterne: steigt langsam auf und treibt mit dem Wind, bis die Kerze abgebrannt ist. An einer Leine bleibt sie in der Luft stehen und brennt weiter. */
public class FloatingLantern extends Entity implements Leashable {
	private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(FloatingLantern.class, EntityDataSerializers.INT);
	private static final double RISE = 0.06, ROPE = 3.2;
	private static final int BURNS = 2400;
	private Leashable.@Nullable LeashData leash;
	private int burnt;

	public FloatingLantern(EntityType<? extends FloatingLantern> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	/** Macht aus dem Block eine schwebende Laterne. */
	public static void launch(ServerLevel level, BlockPos pos, DyeColor color, @Nullable Player player) {
		FloatingLantern lantern = SpringEntities.FLOATING_LANTERN.create(level, EntitySpawnReason.TRIGGERED);
		if (lantern == null) return;
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		lantern.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
		lantern.setColor(color);
		// Brennen verschieden lange, damit ein Schwarm nicht auf einen Schlag erlischt.
		lantern.burnt = -level.getRandom().nextInt(BURNS / 4);
		level.addFreshEntity(lantern);
		lantern.playSound(SpringSounds.LANTERN_RISE, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.2F);
	}

	public DyeColor getColor() {
		return DyeColor.byId(this.entityData.get(COLOR));
	}

	public void setColor(DyeColor color) {
		this.entityData.set(COLOR, color.getId());
	}

	private Block block() {
		return SpringBlocks.PAPER_LANTERNS.get(this.getColor());
	}

	/** Zustand, in dem sie gezeichnet wird. */
	public BlockState look() {
		return this.block().defaultBlockState().setValue(PaperLanternBlock.LIT, true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(COLOR, DyeColor.WHITE.getId());
	}

	@Override
	protected InterpolationHandler createInterpolationHandler() {
		return LinearInterpolationHandler.create(this, 4);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel level) this.fly(level);
	}

	private void fly(ServerLevel level) {
		Entity holder = this.getLeashHolder();
		Vec3 wind = Fronts.wind(level).scale(Fronts.windStrength(level, this.blockPosition()));
		double sway = Math.sin((this.tickCount + this.getId() * 37) * 0.04);
		Vec3 now = this.getDeltaMovement();
		if (holder != null) {
			// Am gespannten Seil: über dem Halter, vom Wind etwas zur Seite gedrückt.
			Vec3 goal = holder.position().add(wind.x * 0.9 + sway * 0.12, holder.getBbHeight() + ROPE + sway * 0.08, wind.z * 0.9);
			Vec3 way = goal.subtract(this.position()).scale(0.08);
			if (way.length() > 0.45) way = way.normalize().scale(0.45);
			now = now.lerp(way, 0.25);
		} else {
			now = now.lerp(new Vec3(wind.x * 0.05 + sway * 0.006, RISE, wind.z * 0.05), 0.06);
		}
		this.setDeltaMovement(now);
		this.move(MoverType.SELF, now);
		if (this.verticalCollision && !this.verticalCollisionBelow && holder == null && this.settle(level)) return;
		if (holder != null) {
			if (this.tickCount % 10 == 0 && now.lengthSqr() < 0.004) this.shine(level);
			if (holder instanceof LeashFenceKnotEntity && this.tickCount % 40 == 0) SpringAdvancements.awardNear(level, this.position(), 8, "tied_down");
		} else if (++this.burnt > BURNS || this.isInWater()) {
			level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY(0.5), this.getZ(), 12, 0.15, 0.2, 0.15, 0.01);
			this.playSound(SpringSounds.LANTERN_FADE, 0.6F, 1.0F);
			this.discard();
		}
	}

	/** Stößt sie an eine Decke, bleibt sie dort hängen. */
	private boolean settle(ServerLevel level) {
		BlockPos pos = this.blockPosition();
		BlockState hung = this.look().setValue(PaperLanternBlock.HANGING, true);
		if (!level.getBlockState(pos).isAir() || !hung.canSurvive(level, pos)) return false;
		level.setBlock(pos, hung, Block.UPDATE_ALL);
		this.discard();
		return true;
	}

	/** Hängt sie ruhig an der Leine, leuchtet auch ihre Umgebung. */
	private void shine(ServerLevel level) {
		BlockPos pos = BlockPos.containing(this.getX(), this.getY(0.5), this.getZ());
		if (level.getBlockState(pos).is(Blocks.AIR)) level.setBlock(pos, SpringBlocks.LANTERN_GLOW.defaultBlockState(), Block.UPDATE_ALL);
	}

	// ---------- Leine ----------

	@Override
	public Leashable.@Nullable LeashData getLeashData() {
		return this.leash;
	}

	@Override
	public void setLeashData(Leashable.@Nullable LeashData data) {
		this.leash = data;
	}

	/** Das Seil zieht nicht, der Flug in fly() folgt dem Halter von selbst. */
	@Override
	public boolean checkElasticInteractions(Entity holder, Leashable.LeashData data) {
		return false;
	}

	@Override
	public double leashSnapDistance() {
		return 16;
	}

	@Override
	public Vec3 getLeashOffset() {
		return new Vec3(0, 0.05, 0);
	}

	// ---------- Entity ----------

	@Override
	public boolean isPickable() {
		return !this.isRemoved();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (this.isRemoved() || this.isInvulnerableToBase(source)) return false;
		this.dropLeash();
		if (level.getGameRules().get(GameRules.ENTITY_DROPS) && !(source.getEntity() instanceof Player p && p.hasInfiniteMaterials())) this.spawnAtLocation(level, new ItemStack(this.block()));
		level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY(0.5), this.getZ(), 6, 0.1, 0.15, 0.1, 0.01);
		this.playSound(net.minecraft.sounds.SoundEvents.SCAFFOLDING.breakSound().orElseThrow().value(), 0.8F, 1.1F);
		this.discard();
		return true;
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(this.block());
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < Mth.square(192.0 * getViewScale());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.store("Color", DyeColor.CODEC, this.getColor());
		output.putInt("Burnt", this.burnt);
		this.writeLeashData(output, this.leash);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.setColor(input.read("Color", DyeColor.CODEC).orElse(DyeColor.WHITE));
		this.burnt = input.getIntOr("Burnt", 0);
		this.readLeashData(input);
	}
}

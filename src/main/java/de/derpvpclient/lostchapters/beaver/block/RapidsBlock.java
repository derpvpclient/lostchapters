package de.derpvpclient.lostchapters.beaver.block;

import de.derpvpclient.lostchapters.beaver.BeaverSounds;
import de.derpvpclient.lostchapters.beaver.entity.Otter;
import de.derpvpclient.lostchapters.entity.Beaver;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Stromschnelle: eine Wasserquelle mit Schaum, die Boote und Schwimmer in eine von acht Richtungen mitreißt. 0 zeigt nach Süden, dann im Uhrzeigersinn. */
public class RapidsBlock extends Block implements BucketPickup {
	public static final IntegerProperty FLOW = IntegerProperty.create("flow", 0, 7);
	private static final double BOAT = 0.62, SWIMMER = 0.34;

	public RapidsBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FLOW, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FLOW);
	}

	public static int flow(double x, double z) {
		return Math.floorMod(Math.round((float) (Math.atan2(-x, z) / (Math.PI / 4))), 8);
	}

	public static Vec3 direction(BlockState state) {
		return Vec3.directionFromRotation(0, state.getValue(FLOW) * 45.0F);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
		if (entity.isPassenger() || entity instanceof WaterAnimal || entity instanceof Otter || entity instanceof Beaver || entity instanceof Player p && p.getAbilities().flying) return;
		// Große Dinge berühren mehrere Blöcke zugleich, deshalb zählt nur, was noch bis zur Strömung fehlt.
		Vec3 to = direction(state), v = entity.getDeltaMovement();
		double top = entity instanceof AbstractBoat ? BOAT : entity instanceof LivingEntity ? SWIMMER : BOAT, along = v.dot(to);
		if (along < top) entity.setDeltaMovement(v.add(to.scale(Math.min(top - along, entity instanceof AbstractBoat ? 0.013 : 0.024))));
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!level.getBlockState(pos.above()).isAir()) return;
		Vec3 to = direction(state);
		boolean rock = level.getBlockState(pos.relative(Direction.getApproximateNearest(to))).isSolid();
		if (rock || random.nextInt(9) == 0) for (int i = 0; i < (rock ? 3 : 1); i++)
			level.addParticle(ParticleTypes.SPLASH, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), to.x * 0.3, rock ? 0.2 : 0.05, to.z * 0.3);
		if (random.nextInt(120) == 0)
			level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, BeaverSounds.RAPIDS, SoundSource.BLOCKS, 0.35F + random.nextFloat() * 0.2F, 0.85F + random.nextFloat() * 0.3F, false);
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return Fluids.WATER.getSource();
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos besidePos, BlockState beside, RandomSource random) {
		ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return state;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FLOW, (state.getValue(FLOW) + rotation.rotate(0, 8)) % 8);
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		Vec3 to = direction(state);
		return mirror == Mirror.NONE ? state : state.setValue(FLOW, flow(mirror == Mirror.FRONT_BACK ? -to.x : to.x, mirror == Mirror.LEFT_RIGHT ? -to.z : to.z));
	}

	@Override
	public ItemStack pickupBlock(LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
		return new ItemStack(Items.WATER_BUCKET);
	}

	@Override
	public Optional<SoundEvent> getPickupSound() {
		return Fluids.WATER.getPickupSound();
	}
}

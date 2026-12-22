package de.derpvpclient.lostchapters.volcano;

import de.derpvpclient.lostchapters.Ids;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Einstieg für die Vulkaninseln. Wird aus LostChapters.onInitialize aufgerufen. */
public final class VolcanoSetup {
	private VolcanoSetup() {}

	private static final Map<Block, Block> STRIPPING = Map.of(VolcanoBlocks.EMBER.log, VolcanoBlocks.EMBER.strippedLog,
		VolcanoBlocks.EMBER.wood, VolcanoBlocks.EMBER.strippedWood);

	public static void init() {
		VolcanoBlocks.init();
		VolcanoEntities.init();
		de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.init();
		VolcanoItems.init();
		VolcanoStructure.init();
		DryJigsawStructure.init();
		VolcanoEruptions.init();
		// Altar im Kratertempel: eine Feuerkugel auf das Obsidianglas weckt den Kraterfürsten.
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			var stack = player.getItemInHand(hand);
			if (!(level instanceof net.minecraft.server.level.ServerLevel server) || !stack.is(net.minecraft.world.item.Items.FIRE_CHARGE)
				|| !level.getBlockState(hit.getBlockPos()).is(VolcanoBlocks.OBSIDIAN_GLASS)) return net.minecraft.world.InteractionResult.PASS;
			var pos = hit.getBlockPos();
			var temple = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, de.derpvpclient.lostchapters.Ids.of("crater_temple"));
			if (server.structureManager().getStructureWithPieceAt(pos, h -> h.is(temple)) == null) return net.minecraft.world.InteractionResult.PASS;
			if (!server.getEntitiesOfClass(de.derpvpclient.lostchapters.volcano.entity.CraterLord.class, new net.minecraft.world.phys.AABB(pos).inflate(48)).isEmpty())
				return net.minecraft.world.InteractionResult.PASS;
			var lord = VolcanoEntities.CRATER_LORD.create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
			if (lord == null) return net.minecraft.world.InteractionResult.PASS;
			lord.snapTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
			lord.setTarget(player);
			server.addFreshEntity(lord);
			stack.consume(1, player);
			server.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA, lord.getX(), lord.getY() + 1, lord.getZ(), 120, 1.2, 2.0, 1.2, 0.3);
			server.playSound(null, pos, net.minecraft.sounds.SoundEvents.WITHER_SPAWN, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.6F);
			return net.minecraft.world.InteractionResult.SUCCESS;
		});
		net.minecraft.world.level.block.entity.BlockEntityTypes.SIGN.addValidBlock(VolcanoBlocks.EMBER.sign);
		net.minecraft.world.level.block.entity.BlockEntityTypes.SIGN.addValidBlock(VolcanoBlocks.EMBER.wallSign);
		net.minecraft.world.level.block.entity.BlockEntityTypes.HANGING_SIGN.addValidBlock(VolcanoBlocks.EMBER.hangingSign);
		net.minecraft.world.level.block.entity.BlockEntityTypes.HANGING_SIGN.addValidBlock(VolcanoBlocks.EMBER.wallHangingSign);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("volcano"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2)
			.title(Component.translatable("itemGroup.lostchapters.volcano"))
			.icon(() -> new ItemStack(VolcanoBlocks.EMBER_SAPLING))
			.displayItems((params, out) -> VolcanoBlocks.CREATIVE.stream().filter(i -> !i.components().has(net.minecraft.core.component.DataComponents.FOOD)).forEach(out::accept))
			.build());

		// Entrinden. Am Glutbaum fällt dabei manchmal Glutharz ab.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.is(ItemTags.AXES)) return InteractionResult.PASS;
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			Block stripped = STRIPPING.get(state.getBlock());
			if (stripped == null) return InteractionResult.PASS;
			level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0f, 1.0f);
			if (!level.isClientSide()) {
				BlockState next = stripped.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
				level.setBlock(pos, next, Block.UPDATE_ALL_IMMEDIATE);
				level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, next));
				if (level.getRandom().nextFloat() < 0.35F) Block.popResourceFromFace(level, pos, hit.getDirection(), new ItemStack(VolcanoItems.EMBER_RESIN));
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		});
	}
}

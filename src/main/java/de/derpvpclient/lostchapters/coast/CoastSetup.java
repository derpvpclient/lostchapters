package de.derpvpclient.lostchapters.coast;

import de.derpvpclient.lostchapters.Ids;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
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

/** Einstieg für Kapitel 2: Die Küste. Wird aus LostChapters.onInitialize aufgerufen. */
public final class CoastSetup {
	/** Rungholt, die versunkene Stadt im Watt. */
	public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> RUNGHOLT =
		net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, de.derpvpclient.lostchapters.Ids.of("rungholt"));

	private CoastSetup() {}

	public static final Map<Block, Block> STRIPPING = new HashMap<>();

	public static void init() {
		CoastBlocks.init();
		CoastEntities.init();
		StormAnchorItem.init();
		CoastItems.init();
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("marsh_fill"), MarshFill.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("chalk_cliff"), ChalkCliff.CODEC);
		CoastTides.init();
		for (CoastBlocks.WoodSet w : new CoastBlocks.WoodSet[] {CoastBlocks.DRIFTWOOD, CoastBlocks.TAMARISK}) {
			STRIPPING.put(w.log, w.strippedLog);
			STRIPPING.put(w.wood, w.strippedWood);
			FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
			for (Block b : w.logs()) fire.add(b, 5, 5);
			for (Block b : new Block[] {w.planks, w.stairs, w.slab, w.fence, w.fenceGate}) fire.add(b, 5, 20);
		}
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		fire.add(CoastBlocks.TAMARISK_LEAVES, 30, 60);
		for (Block b : new Block[] {CoastBlocks.REED_THATCH, CoastBlocks.REED_THATCH_STAIRS, CoastBlocks.REED_THATCH_SLAB}) fire.add(b, 60, 20);
		for (Block b : new Block[] {CoastBlocks.SEA_LAVENDER, CoastBlocks.BEACH_GRASS, CoastBlocks.SAMPHIRE}) fire.add(b, 60, 100);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("coast"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
			.title(Component.translatable("itemGroup.lostchapters.coast"))
			.icon(() -> new ItemStack(CoastBlocks.CHALK_BRICKS))
			.displayItems((params, out) -> CoastBlocks.CREATIVE.stream().filter(i -> !i.components().has(net.minecraft.core.component.DataComponents.FOOD)).forEach(out::accept))
			.build());
		// Alles Essbare aus allen Kapiteln in einem Reiter, roh vor gebraten wie im Register.
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("food"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 3)
			.title(Component.translatable("itemGroup.lostchapters.food"))
			.icon(() -> new ItemStack(CoastItems.ROAST_GOOSE))
			.displayItems((params, out) -> BuiltInRegistries.ITEM.forEach(item -> {
				if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(de.derpvpclient.lostchapters.LostChapters.MOD_ID) && item.components().has(net.minecraft.core.component.DataComponents.FOOD)) out.accept(item);
			}))
			.build());

		// Hering beißt beim Angeln an der Küste an: in Küsten-Biomen ist gut jeder dritte Fisch ein Hering.
		net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			if (!table.is(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH)) return;
			var origin = context.getOptional(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
			if (origin == null || context.getRandom().nextFloat() >= 0.35F) return;
			if (!context.getLevel().getBiome(net.minecraft.core.BlockPos.containing(origin)).is(CoastTags.IS_COAST)) return;
			drops.replaceAll(stack -> new ItemStack(CoastItems.RAW_HERRING, stack.getCount()));
		});

		// Sturmglocke: wer im Rathaus von Rungholt die Glocke läutet, weckt den Sturmwächter. Nur bei Ebbe, sonst steht die Halle unter Wasser.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!(level instanceof net.minecraft.server.level.ServerLevel server) || !level.getBlockState(hit.getBlockPos()).is(net.minecraft.world.level.block.Blocks.BELL)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			var rungholt = server.structureManager().getStructureWithPieceAt(pos, h -> h.is(RUNGHOLT));
			if (rungholt == null) return InteractionResult.PASS;
			if (!server.getEntitiesOfClass(de.derpvpclient.lostchapters.coast.entity.StormWarden.class, new net.minecraft.world.phys.AABB(pos).inflate(48)).isEmpty()) {
				return InteractionResult.PASS;
			}
			if (CoastTides.drop(server) < 3) {
				player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("lostchapters.storm_warden.too_high"));
				return InteractionResult.PASS;
			}
			var warden = CoastEntities.STORM_WARDEN.create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
			if (warden == null) return InteractionResult.PASS;
			BlockPos at = pos.relative(hit.getDirection().getOpposite(), 6).atY(pos.getY() - 2);
			while (!server.getBlockState(at).isAir() && at.getY() < pos.getY() + 4) at = at.above();
			warden.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
			warden.setTarget(player);
			server.addFreshEntity(warden);
			server.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, warden.getX(), warden.getY() + 1, warden.getZ(), 200, 1.2, 2.0, 1.2, 0.3);
			server.playSound(null, pos, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 3.0f, 0.5f);
			return InteractionResult.PASS;
		});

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
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		});
	}
}

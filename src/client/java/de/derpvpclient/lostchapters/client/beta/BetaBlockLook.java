package de.derpvpclient.lostchapters.client.beta;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beta.BetaBiomes;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.SpriteFinder;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;

/**
 * Heutige Blöcke im Beta-Land mit den Bildern von damals: in Gebieten, die vor dem Umbau erzeugt wurden, und bei allem, was Spieler dort bauen.
 * Getauscht wird nur das Bild beim Zeichnen, die Welt selbst bleibt unverändert.
 */
public final class BetaBlockLook extends WrapperBlockStateModel {
	/** Gesteine, die es damals nicht gab, sehen aus wie Stein. Seltene Erze ohne altes Bild bleiben erkennbar. */
	private static final Map<String, String> OTHER = Map.ofEntries(Map.entry("deepslate", "stone"), Map.entry("deepslate_top", "stone"), Map.entry("tuff", "stone"),
		Map.entry("granite", "stone"), Map.entry("diorite", "stone"), Map.entry("andesite", "stone"),
		Map.entry("deepslate_coal_ore", "coal_ore"), Map.entry("deepslate_iron_ore", "iron_ore"), Map.entry("deepslate_gold_ore", "gold_ore"),
		Map.entry("deepslate_redstone_ore", "redstone_ore"), Map.entry("deepslate_diamond_ore", "diamond_ore"), Map.entry("deepslate_lapis_ore", "lapis_ore"));

	/** Geladene Chunks mit Beta-Land. Fast immer leer, dann kostet der Umweg beim Chunkbau nur diese eine Abfrage. */
	private static final Set<Long> CHUNKS = ConcurrentHashMap.newKeySet();

	private final Sprites sprites;

	private BetaBlockLook(BlockStateModel model, Sprites sprites) {
		super(model);
		this.sprites = sprites;
	}

	static void init() {
		ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
			for (LevelChunkSection section : chunk.getSections()) if (section.getBiomes().maybeHas(b -> b.is(BetaBiomes.BETA_LAND))) {
				CHUNKS.add(chunk.getPos().pack());
				return;
			}
			CHUNKS.remove(chunk.getPos().pack());
		});
		ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> CHUNKS.remove(chunk.getPos().pack()));
		ModelLoadingPlugin.register(plugin -> {
			Sprites[] shared = new Sprites[1];
			plugin.modifyBlockModelAfterBake().register((model, context) -> {
				if (!BuiltInRegistries.BLOCK.getKey(context.state().getBlock()).getNamespace().equals("minecraft")) return model;
				synchronized (shared) {
					if (shared[0] == null) shared[0] = new Sprites(context.baker().materials());
				}
				return new BetaBlockLook(model, shared[0]);
			});
		});
	}

	private static boolean inBeta(BlockAndTintGetter level, BlockPos pos) {
		if (CHUNKS.isEmpty() || !level.hasBiomes()) return false;
		// Biomgrenzen verlaufen verwackelt, darum zählen auch die Nachbarchunks.
		int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
		for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
			if (CHUNKS.contains(ChunkPos.pack(cx + x, cz + z))) return level.getBiomeFabric(pos).is(BetaBiomes.BETA_LAND);
		return false;
	}

	@Override
	public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
		boolean beta = inBeta(level, pos);
		if (beta) emitter.pushTransform(this.sprites::swap);
		super.emitQuads(emitter, level, pos, state, random, cullTest);
		if (beta) emitter.popTransform();
	}

	@Override
	public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		return inBeta(level, pos) ? null : super.createGeometryKey(level, pos, state, random);
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		Material.Baked today = super.particleMaterial(level, pos, state);
		TextureAtlasSprite old = inBeta(level, pos) ? this.sprites.old(today.sprite()) : null;
		return old == null ? today : new Material.Baked(old, today.forceTranslucent());
	}

	/** Heutiges Bild → altes Bild im Block-Atlas, je Ressourcen-Ladevorgang neu. */
	private static final class Sprites {
		private final MaterialBaker materials;
		private final SpriteFinder finder;
		private final Map<Identifier, java.util.Optional<TextureAtlasSprite>> old = new ConcurrentHashMap<>();

		Sprites(MaterialBaker materials) {
			this.materials = materials;
			this.finder = materials.spriteFinder(QuadAtlas.BLOCK);
		}

		@Nullable TextureAtlasSprite old(TextureAtlasSprite today) {
			return this.old.computeIfAbsent(today.contents().name(), this::find).orElse(null);
		}

		private java.util.Optional<TextureAtlasSprite> find(Identifier today) {
			if (!today.getNamespace().equals("minecraft") || !today.getPath().startsWith("block/")) return java.util.Optional.empty();
			String name = today.getPath().substring("block/".length());
			name = OTHER.getOrDefault(name, name);
			if (!name.equals("poppy") && !BetaTexturePack.hasBlock(name)) return java.util.Optional.empty();
			Identifier id = Ids.of(name.equals("poppy") ? "block/beta_rose" : "block/beta/" + name);
			return java.util.Optional.of(this.materials.get(new Material(id), () -> "Beta-Land").sprite());
		}

		boolean swap(MutableQuadView quad) {
			if (quad.atlas() != QuadAtlas.BLOCK) return true;
			TextureAtlasSprite today = this.finder.find(quad), old = this.old(today);
			if (old == null) return true;
			float u = (old.getU1() - old.getU0()) / (today.getU1() - today.getU0()), v = (old.getV1() - old.getV0()) / (today.getV1() - today.getV0());
			for (int i = 0; i < 4; i++) quad.uv(i, old.getU0() + (quad.u(i) - today.getU0()) * u, old.getV0() + (quad.v(i) - today.getV0()) * v);
			quad.animated(old.isAnimated());
			return true;
		}
	}
}

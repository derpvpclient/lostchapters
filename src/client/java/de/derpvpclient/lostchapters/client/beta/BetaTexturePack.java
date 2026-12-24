package de.derpvpclient.lostchapters.client.beta;

import de.derpvpclient.lostchapters.LostChapters;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;

/**
 * Stellt die alten Bilder unter lostchapters:textures/block/beta/ und lostchapters:textures/entity/beta/ bereit. Sie stammen aus dem Paket
 * "Programmer Art" der Minecraft-Installation des Spielers; was darin fehlt (Erde, Grasoberseite), hat sich nie geändert und kommt aus Vanilla.
 */
public final class BetaTexturePack implements PackResources {
	private static final Identifier PROGRAMMER_ART = Identifier.withDefaultNamespace("resourcepacks/programmer_art.zip");
	private static final PackLocationInfo INFO = new PackLocationInfo("lostchapters_beta", Component.literal("Lost Chapters: Beta"), PackSource.BUILT_IN, Optional.empty());
	/** Bilder der eigenen Beta-Blöcke, auch solche ohne ältere Fassung. Muss zu den Modellen aus tools/beta-worldgen.js passen. */
	private static final List<String> BLOCKS = List.of("dirt", "grass_block_top", "grass_block_side", "grass_block_side_overlay", "grass_block_snow", "stone",
		"cobblestone", "mossy_cobblestone", "sand", "gravel", "clay", "coal_ore", "iron_ore", "gold_ore", "redstone_ore", "diamond_ore", "lapis_ore", "oak_log",
		"oak_log_top", "oak_planks", "oak_leaves", "oak_sapling", "dandelion", "short_grass", "sugar_cane", "carved_pumpkin", "pumpkin_side", "pumpkin_top",
		"brown_mushroom", "red_mushroom");

	/** Diese Bilder sind auch in Programmer Art jünger als die Beta. Sie sind neu gemalt (tools/beta-textures.js) und liegen im Mod. */
	private static final Set<String> PAINTED = Set.of("textures/block/gravel.png", "textures/block/sponge.png", "textures/block/iron_block.png");

	/** Alte Blockbilder aus Programmer Art, ohne ".png". Damit zeichnet BetaBlockLook heutige Blöcke wie damals. */
	private static volatile Set<String> oldBlocks = Set.of();

	private final List<PackResources> vanilla;
	private final Map<String, byte[]> old;

	private BetaTexturePack(List<PackResources> vanilla, Map<String, byte[]> old) {
		this.vanilla = vanilla;
		this.old = old;
	}

	/** Hängt das Paket an den Stapel. Vanilla besteht aus zwei Schichten: Spiel-Jar (heutige Bilder) und Asset-Ordner (Programmer Art). */
	public static List<PackResources> append(List<PackResources> packs) {
		List<PackResources> vanilla = packs.stream().filter(p -> p.packId().equals("vanilla")).toList();
		IoSupplier<InputStream> zip = find(vanilla, PROGRAMMER_ART);
		if (zip == null) LostChapters.LOG.warn("Programmer Art nicht gefunden, das Beta-Land nutzt heutige Texturen");
		List<PackResources> all = new ArrayList<>(packs);
		Map<String, byte[]> old = zip == null ? new HashMap<>() : read(zip);
		BetaTones.files().filter(f -> !old.containsKey(f)).forEach(f -> {
			IoSupplier<InputStream> today = find(vanilla, Identifier.withDefaultNamespace(f));
			if (today == null) return;
			try (InputStream in = today.get()) {
				old.put(f, in.readAllBytes());
			} catch (IOException e) {
				LostChapters.LOG.warn("Bild nicht lesbar: {}", f, e);
			}
		});
		BetaTones.apply(old);
		oldBlocks = old.keySet().stream().filter(f -> f.startsWith("textures/block/") && f.endsWith(".png"))
			.map(f -> f.substring("textures/block/".length(), f.length() - ".png".length())).collect(Collectors.toUnmodifiableSet());
		all.add(new BetaTexturePack(vanilla, old));
		return all;
	}

	static boolean hasBlock(String name) {
		return oldBlocks.contains(name);
	}

	private static @Nullable IoSupplier<InputStream> find(List<PackResources> packs, Identifier id) {
		return packs.stream().map(p -> p.getResource(PackType.CLIENT_RESOURCES, id)).filter(Objects::nonNull).findFirst().orElse(null);
	}

	private static Map<String, byte[]> read(IoSupplier<InputStream> source) {
		Map<String, byte[]> files = new HashMap<>();
		String root = "assets/minecraft/";
		try (ZipInputStream zip = new ZipInputStream(source.get())) {
			for (ZipEntry e; (e = zip.getNextEntry()) != null; ) {
				if (e.getName().startsWith(root + "textures/block/") || e.getName().startsWith(root + "textures/entity/"))
					files.put(e.getName().substring(root.length()), zip.readAllBytes());
			}
		} catch (IOException e) {
			LostChapters.LOG.warn("Programmer Art nicht lesbar, das Beta-Land nutzt heutige Texturen", e);
		}
		return files;
	}

	@Override
	public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
		String path = location.getPath();
		if (type != PackType.CLIENT_RESOURCES || !location.getNamespace().equals(LostChapters.MOD_ID)
			|| !path.startsWith("textures/block/beta/") && !path.startsWith("textures/entity/beta/")) return null;
		path = path.replaceFirst("/beta/", "/");
		if (PAINTED.contains(path)) return null;
		byte[] bytes = this.old.get(path);
		return bytes != null ? () -> new ByteArrayInputStream(bytes) : find(this.vanilla, Identifier.withDefaultNamespace(path));
	}

	@Override
	public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
		if (!namespace.equals(LostChapters.MOD_ID)) return;
		Set<String> blocks = new HashSet<>(oldBlocks);
		blocks.addAll(BLOCKS);
		for (String block : blocks) for (String end : new String[] {".png", ".png.mcmeta"}) {
			Identifier id = Identifier.fromNamespaceAndPath(namespace, "textures/block/beta/" + block + end);
			if (!id.getPath().startsWith(directory + "/")) return;
			IoSupplier<InputStream> resource = this.getResource(type, id);
			if (resource != null) output.accept(id, resource);
		}
	}

	@Override
	public Set<String> getNamespaces(PackType type) {
		return type == PackType.CLIENT_RESOURCES ? Set.of(LostChapters.MOD_ID) : Set.of();
	}

	@Override
	public PackLocationInfo location() {
		return INFO;
	}

	@Override
	public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
		return null;
	}

	@Override
	public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) {
		return null;
	}

	@Override
	public void close() {}
}

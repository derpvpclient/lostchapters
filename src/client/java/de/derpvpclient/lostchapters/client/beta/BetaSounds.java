package de.derpvpclient.lostchapters.client.beta;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beta.BetaBiomes;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Heutige Klänge im Beta-Land → Klänge von damals. */
public final class BetaSounds {
	private BetaSounds() {}

	private static final Pattern BLOCK = Pattern.compile("block\\.(grass|gravel|sand|wood|stone|deepslate|tuff|metal|glass|copper|ladder)\\.(break|fall|hit|place|step)");
	/** Türen klangen alle gleich: beim Auf- und Zumachen dieselben zwei Aufnahmen. */
	private static final Pattern DOOR = Pattern.compile("block\\.([a-z_]*door|[a-z_]*fence_gate)\\.(open|close)");
	/** Schritte der Tiere und Monster klangen nach dem Boden, nicht nach dem Tier. */
	private static final Pattern STEP = Pattern.compile("entity\\.(cow|pig|sheep|chicken|wolf|zombie|skeleton|spider)(_[a-z]+)?\\.step");
	/** Stimmen, die es damals je Tier nur einmal gab. */
	private static final Pattern VOICE = Pattern.compile("entity\\.(cow|pig|chicken|wolf)_[a-z]+\\.([a-z]+)");
	/** Schlagen, Essen, Landen, Truhen, Rüstung, Eimer und Hacke machten damals kein eigenes Geräusch. */
	private static final Pattern SILENT = Pattern.compile("entity\\.(player\\.(attack\\.[a-z]+|burp|small_fall|big_fall)|generic\\.(eat|small_fall|big_fall))"
		+ "|block\\.chest\\.(open|close)|item\\.(armor\\.equip_[a-z]+|bucket\\.[a-z_]+|hoe\\.till|shovel\\.flatten|axe\\.strip)");

	/** Ob Sturz, Feuer, Ertrinken oder Tod: es gab nur den einen Schmerzlaut. */
	private static final Pattern HURT = Pattern.compile("entity\\.player\\.(hurt(_[a-z_]+)?|death)");

	/** Der Klang von damals, oder derselbe, wenn sich nichts geändert hat. */
	public static Identifier old(Identifier today) {
		if (!today.getNamespace().equals("minecraft")) return today;
		String path = today.getPath();
		if (HURT.matcher(path).matches()) return Ids.of("entity.player.beta_hurt");
		if (SILENT.matcher(path).matches()) return Ids.of("beta_silence");
		if (DOOR.matcher(path).matches()) return Ids.of("block.beta_door");
		if (STEP.matcher(path).matches()) return Ids.of("block.beta_grass");
		if (path.equals("block.glass.break")) return today;
		Matcher m = BLOCK.matcher(path);
		if (m.matches()) return Ids.of("block.beta_" + switch (m.group(1)) {
			case "deepslate", "tuff", "metal", "glass", "copper" -> "stone";
			case "ladder" -> "wood";
			default -> m.group(1);
		});
		m = VOICE.matcher(path);
		return m.matches() ? Identifier.withDefaultNamespace("entity." + m.group(1) + "." + m.group(2)) : today;
	}

	public static Identifier at(Identifier today, double x, double y, double z) {
		Identifier old = old(today);
		var level = Minecraft.getInstance().level;
		if (old == today || level == null || !level.getBiome(BlockPos.containing(x, y, z)).is(BetaBiomes.BETA_LAND)) return today;
		if (!STEP.matcher(today.getPath()).matches()) return old;
		var ground = level.getBlockState(BlockPos.containing(x, y - 0.2, z)).getSounds(level).stepSound();
		return ground.map(s -> old(s.value().location())).orElse(old);
	}
}

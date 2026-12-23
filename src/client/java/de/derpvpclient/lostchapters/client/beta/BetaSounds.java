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

	private static final Pattern BLOCK = Pattern.compile("block\\.(grass|gravel|sand|wood|stone|deepslate|tuff)\\.(break|fall|hit|place|step)");
	/** Stimmen, die es damals je Tier nur einmal gab. */
	private static final Pattern VOICE = Pattern.compile("entity\\.(cow|pig|chicken|wolf)_[a-z]+\\.([a-z]+)");
	/** Schlagen, Essen und Landen machten damals kein eigenes Geräusch. */
	private static final Pattern SILENT = Pattern.compile("entity\\.(player\\.(attack\\.[a-z]+|burp|small_fall|big_fall)|generic\\.(eat|small_fall|big_fall))");

	/** Der Klang von damals, oder derselbe, wenn sich nichts geändert hat. */
	public static Identifier old(Identifier today) {
		if (!today.getNamespace().equals("minecraft")) return today;
		String path = today.getPath();
		if (path.equals("entity.player.hurt")) return Ids.of("entity.player.beta_hurt");
		if (SILENT.matcher(path).matches()) return Ids.of("beta_silence");
		Matcher m = BLOCK.matcher(path);
		if (m.matches()) return Ids.of("block.beta_" + (m.group(1).equals("deepslate") || m.group(1).equals("tuff") ? "stone" : m.group(1)));
		m = VOICE.matcher(path);
		return m.matches() ? Identifier.withDefaultNamespace("entity." + m.group(1) + "." + m.group(2)) : today;
	}

	public static Identifier at(Identifier today, double x, double y, double z) {
		Identifier old = old(today);
		var level = Minecraft.getInstance().level;
		return old != today && level != null && level.getBiome(BlockPos.containing(x, y, z)).is(BetaBiomes.BETA_LAND) ? old : today;
	}
}

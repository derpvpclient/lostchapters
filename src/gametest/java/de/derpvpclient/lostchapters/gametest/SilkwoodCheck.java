package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Spieltests des End-Updates: "end-world…", "end-mobs…" und "end-queen…". */
final class SilkwoodCheck {
	private SilkwoodCheck() {}

	static void run(ClientGameTestContext context, String part) {
		if (part.startsWith("world")) SilkWorldCheck.run(context, part.substring(5));
		else if (part.equals("whole")) SilkWholeCheck.run(context);
		else if (part.startsWith("mobs")) SilkMobCheck.run(context, part.substring(4));
		else QueenCheck.run(context, part.substring(5));
	}
}

package de.derpvpclient.lostchapters;

import net.minecraft.resources.Identifier;

public final class Ids {
	private Ids() {}
	public static Identifier of(String path) {
		return Identifier.fromNamespaceAndPath(LostChapters.MOD_ID, path);
	}
}

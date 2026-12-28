package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des End-Updates (Welt): je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class SilkWorldLang {
	private SilkWorldLang() {}

	private static final String[][] TEXTS = {
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}

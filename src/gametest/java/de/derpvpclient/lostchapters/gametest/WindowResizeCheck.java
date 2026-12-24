package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.system.windows.User32;

/** Maximiert und verkleinert das echte Testfenster wie ein Klick auf den Fensterknopf. Ohne TestWindowBlitMixin stürzt der Grafiktreiber ab. */
final class WindowResizeCheck {
	private static final int WM_SYSCOMMAND = 0x112;
	private static final int SC_MAXIMIZE = 0xF030;
	private static final int SC_RESTORE = 0xF120;

	static void run(ClientGameTestContext context) {
		for (int i = 0; i < 5; i++) {
			click(context, SC_MAXIMIZE);
			click(context, SC_RESTORE);
		}
	}

	private static void click(ClientGameTestContext context, int command) {
		// Als Nachricht, damit Windows die Größe wie beim echten Klick vor dem Zeichnen ändert. SDL-Aufrufe im Tick lösen den Fehler nicht aus.
		context.runOnClient(client -> {
			int properties = SDLVideo.SDL_GetWindowProperties(client.getWindow().handle());
			long window = SDLProperties.SDL_GetPointerProperty(properties, SDLVideo.SDL_PROP_WINDOW_WIN32_HWND_POINTER, 0L);
			if (!User32.PostMessage(null, window, WM_SYSCOMMAND, command, 0L)) throw new AssertionError("Fensterbefehl kam nicht an");
		});
		context.waitTicks(20);
	}
}

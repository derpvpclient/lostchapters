package de.derpvpclient.lostchapters;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import de.derpvpclient.lostchapters.client.weather.WeatherOptionsScreen;
import net.minecraft.network.chat.Component;

/** Mod Menu: markiert die Mod in der Liste, wenn eine neue Version draußen ist, und nennt beide Seiten. */
public class LostChaptersModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return WeatherOptionsScreen::new;
	}

	@Override
	public UpdateChecker getUpdateChecker() {
		return () -> {
			String newer = UpdateCheck.newer();

			return new UpdateInfo() {
				@Override
				public boolean isUpdateAvailable() {
					return newer != null;
				}

				@Override
				public Component getUpdateMessage() {
					return newer == null ? null : Component.translatable(UpdateCheck.curseForgeFirst ? "lostchapters.update.message.curseforge" : "lostchapters.update.message", newer);
				}

				@Override
				public String getDownloadLink() {
					return UpdateCheck.link;
				}

				@Override
				public UpdateChannel getUpdateChannel() {
					return UpdateChannel.RELEASE;
				}
			};
		};
	}
}

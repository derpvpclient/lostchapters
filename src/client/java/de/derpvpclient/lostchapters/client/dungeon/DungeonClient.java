package de.derpvpclient.lostchapters.client.dungeon;

import com.mojang.blaze3d.platform.InputConstants;
import de.derpvpclient.lostchapters.dungeon.ArtifactMenu;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import de.derpvpclient.lostchapters.mixin.client.ContainerScreenAccess;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Artefakt-Fenster: Taste B oder der Knopf rechts am Inventar. */
public final class DungeonClient {
	private DungeonClient() {}

	private static final KeyMapping OPEN = KeyMappingHelper.registerKeyMapping(
		new KeyMapping("key.lostchapters.artifacts", InputConstants.KEY_B, KeyMapping.Category.INVENTORY));

	private static boolean jumpWasDown;

	public static void init() {
		// Tooltip wie bei Vanilla-Rüstung: Sage kursiv, dann "Als Ring getragen:" und die Wirkung in Blau.
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			if (!(stack.getItem() instanceof de.derpvpclient.lostchapters.dungeon.ArtifactItem artifact)) return;
			String id = stack.getItem().getDescriptionId();
			int i = 1;
			lines.add(i++, Component.translatable(id + ".lore").withStyle(net.minecraft.ChatFormatting.DARK_GRAY, net.minecraft.ChatFormatting.ITALIC));
			if (Dungeons.BOSS_ARTIFACTS.contains(artifact)) lines.add(i++, Component.translatable("artifact.lostchapters.boss").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
			lines.add(i++, Component.empty());
			lines.add(i++, Component.translatable("artifact.lostchapters.worn." + artifact.kind.name().toLowerCase(java.util.Locale.ROOT)).withStyle(net.minecraft.ChatFormatting.GRAY));
			for (String line : Component.translatable(id + ".effect").getString().split("\n")) {
				lines.add(i++, Component.literal(line).withStyle(net.minecraft.ChatFormatting.BLUE));
			}
			lines.add(i, Component.translatable("artifact.lostchapters.hint").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
		});

		@SuppressWarnings("unchecked")
		var screens = (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
		MenuScreens.register(screens, Dungeons.MENU, ArtifactScreen::new);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN.consumeClick()) {
				if (client.player != null) ClientPlayNetworking.send(new Dungeons.OpenPayload());
			}
			// Doppelsprung: Sprungtaste neu gedrückt, während man in der Luft ist. Ob der Talisman getragen wird, prüft der Server.
			boolean down = client.options.keyJump.isDown();
			var p = client.player;
			if (down && !jumpWasDown && p != null && !p.onGround() && !p.isInWater() && !p.onClimbable() && !p.getAbilities().flying
				&& ClientPlayNetworking.canSend(Dungeons.DoubleJumpPayload.TYPE)) ClientPlayNetworking.send(new Dungeons.DoubleJumpPayload());
			jumpWasDown = down;
		});

		// Getragene Artefakte am Spieler und an den Bossen sichtbar machen.
		net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			@SuppressWarnings({"rawtypes", "unchecked"})
			var parent = (net.minecraft.client.renderer.entity.RenderLayerParent) renderer;
			if (type == net.minecraft.world.entity.EntityTypes.PLAYER) helper.register(new ArtifactLayer<>(parent, 0, 0, 0));
			else if (type == de.derpvpclient.lostchapters.ModEntities.BOG_WARDEN || type == de.derpvpclient.lostchapters.coast.CoastEntities.STORM_WARDEN) {
				helper.register(new ArtifactLayer<>(parent, -10.0F, -4.3F, 0.5F));
			}
		});

		ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
			if (!(screen instanceof InventoryScreen) || !ClientPlayNetworking.canSend(Dungeons.OpenPayload.TYPE)) return;
			ContainerScreenAccess pos = (ContainerScreenAccess) screen;
			Button button = Button.builder(Component.literal("✦"), b -> ClientPlayNetworking.send(new Dungeons.OpenPayload()))
				.bounds(0, 0, 20, 20).tooltip(Component.translatable("container.lostchapters.artifacts")).build();
			Runnable place = () -> button.setPosition(pos.lostchapters$leftPos() + 178, pos.lostchapters$topPos() + 4);
			place.run();
			Screens.getWidgets(screen).add(button);
			ScreenEvents.afterTick(screen).register(s -> place.run());
		});
	}

	static final class ArtifactScreen extends AbstractContainerScreen<ArtifactMenu> {
		private static final Identifier HOPPER = Identifier.withDefaultNamespace("textures/gui/container/hopper.png");

		ArtifactScreen(ArtifactMenu menu, Inventory inventory, Component title) {
			super(menu, inventory, title, 176, 133);
			this.inventoryLabelY = this.imageHeight - 94;
		}

		@Override
		public void extractBackground(GuiGraphicsExtractor graphics) {
			super.extractBackground(graphics);
			graphics.blit(GuiPipeline.TEXTURED, HOPPER, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		}
	}
}

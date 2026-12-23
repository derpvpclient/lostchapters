package de.derpvpclient.lostchapters.client.dungeon;

import com.mojang.blaze3d.platform.InputConstants;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/** Artefakte: Slots rechts im Inventar (Taste B öffnet es), Tooltip, Doppelsprung, Anzeige am Körper. */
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

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) client.gui.setScreen(new InventoryScreen(client.player));
			}
			// Doppelsprung: Sprungtaste neu gedrückt, während man in der Luft ist. Ob der Talisman getragen wird, prüft der Server.
			boolean down = client.options.keyJump.isDown();
			var p = client.player;
			if (down && !jumpWasDown && p != null && !p.onGround() && !p.isInWater() && !p.onClimbable() && !p.getAbilities().flying
				&& ClientPlayNetworking.canSend(Dungeons.DoubleJumpPayload.TYPE)) ClientPlayNetworking.send(new Dungeons.DoubleJumpPayload());
			jumpWasDown = down;
		});

		net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(CryptKnightRenderer.LAYER, CryptKnightModel::createBodyLayer);
		net.minecraft.client.renderer.entity.EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT, CryptKnightRenderer::new);

		// Getragene Artefakte am Spieler und an den Bossen sichtbar machen.
		net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			@SuppressWarnings({"rawtypes", "unchecked"})
			var parent = (net.minecraft.client.renderer.entity.RenderLayerParent) renderer;
			if (type == net.minecraft.world.entity.EntityTypes.PLAYER || type == de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT) helper.register(new ArtifactLayer<>(parent, 0, 0, 0));
			else if (type == de.derpvpclient.lostchapters.ModEntities.BOG_WARDEN) helper.register(new ArtifactLayer<>(parent, -10.0F, -4.3F, 0.5F));
			else if (type == de.derpvpclient.lostchapters.coast.CoastEntities.STORM_WARDEN) helper.register(new ArtifactLayer<>(parent, 1.0F, -5.3F, 0.4F));
		});

	}

}

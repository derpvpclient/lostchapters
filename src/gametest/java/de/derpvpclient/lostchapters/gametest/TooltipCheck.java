package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Zeigt den Artefakt-Tooltip im echten Inventar und macht je Artefakt einen Screenshot. */
final class TooltipCheck {
	private TooltipCheck() {
	}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				var cmds = server.getCommands();
				var src = server.createCommandSourceStack().withSuppressedOutput();
				cmds.performPrefixedCommand(src, "gamemode survival @a");
				cmds.performPrefixedCommand(src, "clear @a");
				cmds.performPrefixedCommand(src, "item replace entity @a hotbar.0 with lostchapters:ring_of_reach");
				cmds.performPrefixedCommand(src, "item replace entity @a hotbar.1 with lostchapters:amulet_of_life");
			});
			context.waitTicks(10);
			context.getInput().pressKey(o -> o.keyInventory);
			context.waitTicks(10);
			for (int slot = 0; slot < 2; slot++) {
				final int s = slot;
				double[] pos = context.computeOnClient(c -> {
					double scale = c.getWindow().getGuiScale();
					int left = (c.getWindow().getGuiScaledWidth() - 176) / 2, top = (c.getWindow().getGuiScaledHeight() - 166) / 2;
					return new double[] {(left + 8 + s * 18 + 8) * scale, (top + 142 + 8) * scale};
				});
				context.getInput().setCursorPos(pos[0], pos[1]);
				context.waitTicks(5);
				context.takeScreenshot("tooltip-" + slot);
			}
		}
	}
}

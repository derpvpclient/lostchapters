package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.meteor.MeteorBlocks;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;

/** Sternenstaub-Ziegel und Meteoritensäule ansehen, Beute und Werkzeug prüfen: ./gradlew runClientGameTest -Ptest=bausteine */
final class StarBlocksCheck {
	private StarBlocksCheck() {}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}

	static void run(ClientGameTestContext context) {
		try (var world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				for (String c : new String[] {"gamerule send_command_feedback false", "gamemode creative @a", "weather clear", "time set 4000", "clear @a", "give @a lostchapters:stardust_bricks", "give @a lostchapters:meteorite_pillar",
					"give @a lostchapters:purple_stardust_bricks", "give @a lostchapters:purple_meteorite_pillar", "fill -12 99 -8 12 99 12 grass_block", "tp @a 0.5 100 9 180 0"})
					server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
				for (int side = 0; side < 2; side++) {
					var c = MeteorBlocks.ALL.get(side);
					int x0 = side == 0 ? -7 : 1;
					for (int x = 0; x < 7; x++) for (int y = 0; y < 5; y++) {
						boolean pillar = x == 0 || x == 6;
						level.setBlockAndUpdate(new BlockPos(x0 + x, 100 + y, pillar ? 1 : 0), (pillar ? c.pillar : y == 4 ? c.polished : x == 3 && y < 3 ? c.bricks : c.stardustBricks).defaultBlockState());
					}
					for (int x = 2; x < 5; x++) level.setBlockAndUpdate(new BlockPos(x0 + x, 100, 3), c.pillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, x == 4 ? Direction.Axis.Z : Direction.Axis.X));
					for (Block b : new Block[] {c.stardustBricks, c.pillar}) {
						var drops = Block.getDrops(b.defaultBlockState(), level, BlockPos.ZERO, null, null, new ItemStack(Items.IRON_PICKAXE));
						check(drops.size() == 1 && drops.getFirst().is(b.asItem()), "falsche Beute " + b + " " + drops);
						check(b.defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "Spitzhacke fehlt " + b);
					}
				}
				System.out.println("[bausteine] alles in Ordnung");
			});
			context.waitTicks(60);
			context.takeScreenshot("bausteine");
		}
	}
}

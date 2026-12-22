package de.lucalabs.fairylights.test;

import com.mojang.blaze3d.platform.InputConstants;
import de.lucalabs.fairylights.client.gui.EditLetteredConnectionScreen;
import de.lucalabs.fairylights.main.connection.Connection;
import de.lucalabs.fairylights.main.connection.LetterBuntingConnection;
import de.lucalabs.fairylights.main.connection.Lettered;
import de.lucalabs.fairylights.main.entity.FenceFastenerEntity;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.items.crafting.FairyLightCraftingRecipes;
import de.lucalabs.fairylights.platform.Services;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** Hangs buntings between two fences and writes on them, the way a player does. */
public class LetteredConnectionTest implements FabricClientGameTest {
    private static final BlockPos LEFT = new BlockPos(2, -58, 3);
    private static final BlockPos RIGHT = new BlockPos(-2, -58, 3);

    @Override
    public void runTest(final ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            final TestServerContext server = world.getServer();
            server.runCommand("gamemode creative @a");
            for (final BlockPos post : new BlockPos[]{LEFT, RIGHT}) {
                server.runCommand("fill %d -60 3 %d -58 3 oak_fence".formatted(post.getX(), post.getX()));
            }
            server.runCommand("tp @a 0.5 -60 0.5 0 0");
            context.waitTicks(20);

            hang(context, server, new ItemStack(FairyLightItems.LETTER_BUNTING));
            context.waitForScreen(EditLetteredConnectionScreen.class);
            context.getInput().typeChars("hello z");
            context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
            context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
            context.takeScreenshot("letter-editor");
            context.clickScreenButton("gui.done");
            context.waitTicks(20);
            check("HELLO", text(server));
            check(5, server.computeOnServer(s -> ((LetterBuntingConnection) connection(s)).getLetters().length));
            context.takeScreenshot("letter-bunting");

            server.runCommand("kill @e[type=fairylights:fastener]");
            context.waitTicks(20);
            hang(context, server, FairyLightCraftingRecipes.makePennant(new ItemStack(FairyLightItems.PENNANT_BUNTING), DyeColor.RED, DyeColor.BLUE));
            context.waitTicks(20);
            context.takeScreenshot("pennants");
            final float[] look = server.computeOnServer(LetteredConnectionTest::lookAtMiddle);
            context.getInput().lookAt(look[0], look[1]);
            context.getInput().holdKey(options -> options.keyShift);
            context.waitTicks(5);
            context.getInput().pressKey(options -> options.keyUse);
            context.waitForScreen(EditLetteredConnectionScreen.class);
            context.getInput().releaseKey(options -> options.keyShift);
            context.getInput().typeChars("Hi");
            context.clickScreenButton("gui.done");
            context.waitTicks(20);
            check("Hi", text(server));
            context.takeScreenshot("pennant-text");
        }
    }

    private static void hang(final ClientGameTestContext context, final TestServerContext server, final ItemStack bunting) {
        server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, bunting));
        for (final BlockPos post : new BlockPos[]{LEFT, RIGHT}) {
            context.getInput().lookAt(post);
            context.waitTicks(5);
            context.getInput().pressKey(options -> options.keyUse);
            context.waitTicks(10);
        }
    }

    /** Yaw and pitch from the eyes of the player to the middle of the cord. */
    private static float[] lookAtMiddle(final MinecraftServer server) {
        final var connection = connection(server);
        final var curve = connection.getCatenary();
        final int middle = curve.getCount() / 2;
        final var target = connection.getFastener().getConnectionPoint().add(curve.getX(middle), curve.getY(middle), curve.getZ(middle));
        final var way = target.subtract(server.getPlayerList().getPlayers().getFirst().getEyePosition());
        return new float[]{(float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, Math.hypot(way.x, way.z)))};
    }

    private static Connection connection(final MinecraftServer server) {
        final FenceFastenerEntity fence = FenceFastenerEntity.find(server.overworld(), LEFT);
        if (fence == null) {
            throw new AssertionError("Nothing hangs from the first fence");
        }
        return Services.COMPONENTS.maybeGet(fence, Services.KEYS.FASTENER()).orElseThrow().getFirstConnection().orElseThrow();
    }

    private static String text(final TestServerContext server) {
        return server.computeOnServer(s -> ((Lettered) connection(s)).getText().toUnstyledString());
    }

    private static void check(final Object expected, final Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }
}

package de.lucalabs.fairylights.test;

import de.lucalabs.fairylights.main.blocks.FairyLightBlocks;
import de.lucalabs.fairylights.main.blocks.FastenerBlock;
import de.lucalabs.fairylights.main.blocks.entity.FastenerBlockEntity;
import de.lucalabs.fairylights.main.connection.ConnectionTypes;
import de.lucalabs.fairylights.main.connection.HangingLightsConnection;
import de.lucalabs.fairylights.main.fastener.Fastener;
import de.lucalabs.fairylights.main.items.FairyLightItems;
import de.lucalabs.fairylights.main.items.crafting.FairyLightCraftingRecipes;
import de.lucalabs.fairylights.main.jingle.JingleLibrary;
import de.lucalabs.fairylights.main.jingle.JingleManager;
import de.lucalabs.fairylights.main.jingle.Jingles;
import de.lucalabs.fairylights.main.util.StackData;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Powers a string of lights and listens for a jingle on both sides. */
public class JingleTest implements FabricClientGameTest {
    private static final BlockPos FIRST = new BlockPos(-9, -57, 4);
    private static final BlockPos LAST = new BlockPos(9, -57, 4);

    @Override
    public void runTest(final ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            final TestServerContext server = world.getServer();
            server.runCommand("tp @a 0.5 -60 0.5 0 0");
            server.runCommand("setblock -9 -58 4 stone");
            server.runCommand("setblock 9 -58 4 stone");
            server.runOnServer(s -> {
                final BlockState fastener = FairyLightBlocks.FASTENER.defaultBlockState().setValue(FastenerBlock.FACING, Direction.UP);
                s.overworld().setBlockAndUpdate(FIRST, fastener);
                s.overworld().setBlockAndUpdate(LAST, fastener);
                final ItemStack lights = FairyLightCraftingRecipes.makeHangingLights(new ItemStack(FairyLightItems.HANGING_LIGHTS), DyeColor.RED);
                fastener(s.overworld(), FIRST).connect(s.overworld(), fastener(s.overworld(), LAST), ConnectionTypes.HANGING_LIGHTS, StackData.get(lights), false);
            });
            context.waitTicks(40);
            check(!playing(server), "The lights play before they are powered");
            check(server.<Boolean, RuntimeException>computeOnServer(s -> JingleManager.INSTANCE.get(JingleLibrary.CHRISTMAS).getRandom(s.overworld().getRandom(), 25) != null), "No jingles for Christmas");

            server.runCommand("setblock 9 -58 4 redstone_block");
            context.waitTicks(30);
            check(playing(server), "The powered lights do not play");
            check(context.computeOnClient(client -> !lights(client.level).canCurrentlyPlayAJingle()), "The player does not hear the lights");
            check(server.<Boolean, RuntimeException>computeOnServer(s -> s.overworld().getBlockState(LAST).getAnalogOutputSignal(s.overworld(), LAST, Direction.NORTH) > 0), "A comparator does not see the jingle");
            context.takeScreenshot("jingle");
            check(!server.<Boolean, RuntimeException>computeOnServer(s -> Jingles.playSomewhere(s.overworld(), List.of(fastener(s.overworld(), FIRST)), JingleLibrary.CHRISTMAS)), "Lights that play already were picked again");
        }
    }

    private static boolean playing(final TestServerContext server) {
        return server.computeOnServer(s -> !lights(s.overworld()).canCurrentlyPlayAJingle());
    }

    private static HangingLightsConnection lights(final Level level) {
        return (HangingLightsConnection) fastener(level, FIRST).getOwnConnections().getFirst();
    }

    private static Fastener<?> fastener(final Level level, final BlockPos pos) {
        return ((FastenerBlockEntity) level.getBlockEntity(pos)).getFastener().orElseThrow();
    }

    private static void check(final boolean success, final String failure) {
        if (!success) {
            throw new AssertionError(failure);
        }
    }
}

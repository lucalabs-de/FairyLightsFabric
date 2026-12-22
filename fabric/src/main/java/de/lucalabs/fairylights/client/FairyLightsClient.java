package de.lucalabs.fairylights.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import de.lucalabs.fairylights.main.net.clientbound.JingleMessage;
import de.lucalabs.fairylights.client.tutorial.HangingLightsTutorial;
import de.lucalabs.fairylights.client.gui.JingleOverlay;
import de.lucalabs.fairylights.client.command.JinglerCommand;
import de.lucalabs.fairylights.main.blocks.entity.FairyLightBlockEntities;
import de.lucalabs.fairylights.main.entity.FairyLightEntities;
import de.lucalabs.fairylights.main.fastener.RegularBlockView;
import de.lucalabs.fairylights.client.items.StackTint;
import de.lucalabs.fairylights.client.model.light.*;
import de.lucalabs.fairylights.platform.FabricModelLoader;
import de.lucalabs.fairylights.client.renderer.FairyLightModelLayers;
import de.lucalabs.fairylights.client.renderer.block.entity.*;
import de.lucalabs.fairylights.client.renderer.entity.FenceFastenerRenderer;
import de.lucalabs.fairylights.client.events.ClientEventHandler;
import de.lucalabs.fairylights.client.gui.LetteredConnectionEditor;
import de.lucalabs.fairylights.client.renderer.block.entity.LetterBuntingRenderer;
import de.lucalabs.fairylights.main.net.clientbound.OpenEditLetteredConnectionScreenMessage;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

public class FairyLightsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(
                FairyLightBlockEntities.FASTENER,
                context -> new FastenerBlockEntityRenderer(context, new RegularBlockView()));

        BlockEntityRendererRegistry.register(
                FairyLightBlockEntities.LIGHT,
                LightBlockEntityRenderer::new
        );

        EntityRendererRegistry.register(FairyLightEntities.FASTENER, FenceFastenerRenderer::new);

        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.BOW, BowModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.GARLAND_RINGS, GarlandVineRenderer.RingsModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.TINSEL_STRIP, GarlandTinselRenderer.StripModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.FAIRY_LIGHT, FairyLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.PAPER_LANTERN, PaperLanternModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.ORB_LANTERN, OrbLanternModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.FLOWER_LIGHT, FlowerLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.CANDLE_LANTERN_LIGHT, ColorCandleLanternModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.OIL_LANTERN_LIGHT, ColorOilLanternModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.JACK_O_LANTERN, JackOLanternLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.SKULL_LIGHT, SkullLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.GHOST_LIGHT, GhostLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.SPIDER_LIGHT, SpiderLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.WITCH_LIGHT, WitchLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.SNOWFLAKE_LIGHT, SnowflakeLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.HEART_LIGHT, HeartLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.MOON_LIGHT, MoonLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.STAR_LIGHT, StarLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.ICICLE_LIGHTS_1, () -> IcicleLightsModel.createLayer(1));
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.ICICLE_LIGHTS_2, () -> IcicleLightsModel.createLayer(2));
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.ICICLE_LIGHTS_3, () -> IcicleLightsModel.createLayer(3));
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.ICICLE_LIGHTS_4, () -> IcicleLightsModel.createLayer(4));
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.METEOR_LIGHT, MeteorLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.CANDLE_LANTERN, CandleLanternModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.OIL_LANTERN, OilLanternModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.INCANDESCENT_LIGHT, IncandescentLightModel::createLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.TINSEL_WIRE, GarlandTinselRenderer::wireLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.VINE_WIRE, GarlandVineRenderer::wireLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.PENNANT_WIRE, PennantBuntingRenderer::wireLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.LETTER_WIRE, LetterBuntingRenderer::wireLayer);
        ModelLayerRegistry.registerModelLayer(FairyLightModelLayers.LIGHTS_WIRE, HangingLightsRenderer::wireLayer);

        ClientPlayNetworking.registerGlobalReceiver(OpenEditLetteredConnectionScreenMessage.TYPE,
                (message, context) -> LetteredConnectionEditor.open(message));

        ClientPlayNetworking.registerGlobalReceiver(JingleMessage.TYPE,
                (message, context) -> JingleMessage.apply(message, context.player().level()));
        HudElementRegistry.addLast(JingleOverlay.ID, JingleOverlay::extractRenderState);
        ClientTickEvents.END_CLIENT_TICK.register(client -> HangingLightsTutorial.tick());
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) ->
                dispatcher.register(JinglerCommand.create(FabricClientCommandSource::sendFeedback)));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> JinglerCommand.closeAll());

        FabricModelLoader.register();
        StackTint.register();
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> ClientEventHandler.onLevelRender(
                context.levelState().cameraRenderState.pos, context.poseStack(), context.submitNodeCollector()));
    }

}

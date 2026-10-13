package logisticspipes.platform.neoforge.client;

import java.util.Set;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

import logisticspipes.LPRegistries;
import logisticspipes.items.ItemLogisticsPipe;
import logisticspipes.items.LogisticsSolidBlockItem;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.proxy.side.ClientProxy;
import logisticspipes.textures.TextureRegistrar;
import logisticspipes.ticks.RenderTickHandler;
import network.rs485.logisticspipes.gui.WidgetScreenHudSuppressor;

/**
 * NeoForge side of the client hooks: unpacks each event and calls the loader-free
 * handler. Only loaded on the client (callers check {@code FMLEnvironment.dist}).
 */
public final class NeoForgeClientEvents {

	/** Vanilla HUD layers hidden while a widget-based LP screen is open. */
	private static final Set<ResourceLocation> WIDGET_SCREEN_SUPPRESSED_LAYERS = Set.of(
			VanillaGuiLayers.HOTBAR,
			VanillaGuiLayers.CROSSHAIR,
			VanillaGuiLayers.PLAYER_HEALTH,
			VanillaGuiLayers.FOOD_LEVEL,
			VanillaGuiLayers.ARMOR_LEVEL,
			VanillaGuiLayers.EXPERIENCE_BAR,
			VanillaGuiLayers.AIR_LEVEL,
			VanillaGuiLayers.VEHICLE_HEALTH,
			VanillaGuiLayers.JUMP_METER,
			VanillaGuiLayers.CHAT);

	private static RenderTickHandler renderTickHandler;

	private NeoForgeClientEvents() {}

	/** Mod-bus client registration; called from the mod constructor. */
	public static void registerModBus(IEventBus modBus) {
		modBus.addListener(NeoForgeClientEvents::onClientSetup);
		modBus.addListener(NeoForgeClientEvents::onRegisterRenderers);
		modBus.addListener(NeoForgeClientEvents::onRegisterClientExtensions);
		modBus.addListener(NeoForgeClientEvents::onTextureAtlasStitched);
		modBus.addListener(NeoForgeFluidContainerModel::registerGeometryLoaders);
		modBus.addListener(NeoForgeFluidContainerModel::registerItemColors);
	}

	/** Game-bus render and screen hooks; called from common setup's enqueued work. */
	public static void registerGameBus() {
		renderTickHandler = new RenderTickHandler();
		IEventBus bus = NeoForge.EVENT_BUS;
		bus.addListener(EventPriority.HIGHEST, NeoForgeClientEvents::onRenderFramePre);
		bus.addListener(EventPriority.HIGHEST, NeoForgeClientEvents::onRenderFramePost);
		bus.addListener(NeoForgeClientEvents::onScreenRenderPost);
		bus.addListener(NeoForgeClientEvents::onScreenMousePressed);
		bus.addListener(NeoForgeClientEvents::onRenderGuiLayerPost);
		bus.addListener(NeoForgeClientEvents::onRenderLevelStage);
		bus.addListener(EventPriority.HIGHEST, NeoForgeClientEvents::onRenderGuiLayerPre);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(LPRegistries.PIPE.get(), RenderType.cutout()));
	}

	private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		ClientProxy.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
	}

	private static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
		BuiltInRegistries.ITEM.forEach(item -> {
			if (item instanceof ItemLogisticsPipe) {
				event.registerItem(NeoForgeClientExtensions.PIPE_ITEM, item);
			} else if (item instanceof LogisticsSolidBlockItem) {
				event.registerItem(NeoForgeClientExtensions.SOLID_BLOCK_ITEM, item);
			}
		});
		BuiltInRegistries.BLOCK.forEach(block -> {
			if (block instanceof LogisticsBlockGenericPipe) {
				event.registerBlock(NeoForgeClientExtensions.PIPE_BLOCK, block);
			}
		});
	}

	private static void onTextureAtlasStitched(TextureAtlasStitchedEvent event) {
		if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) return;
		TextureRegistrar.onBlockAtlasStitched(event.getAtlas());
	}

	private static void onRenderFramePre(RenderFrameEvent.Pre event) {
		renderTickHandler.renderTickPre();
	}

	private static void onRenderFramePost(RenderFrameEvent.Post event) {
		renderTickHandler.renderTickPost();
	}

	private static void onScreenRenderPost(ScreenEvent.Render.Post event) {
		renderTickHandler.slotFinderRender(event.getScreen(), event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
	}

	private static void onScreenMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
		if (renderTickHandler.slotFinderClick(event.getScreen(), event.getMouseX(), event.getMouseY(), event.getButton())) {
			event.setCanceled(true);
		}
	}

	// Post only fires when the crosshair layer actually rendered.
	private static void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
		if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
		renderTickHandler.renderAfterCrosshair(event.getGuiGraphics());
	}

	private static void onRenderLevelStage(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
		renderTickHandler.renderWorldLast(event.getPoseStack(), event.getPartialTick().getGameTimeDeltaPartialTick(true));
	}

	private static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
		if (!WidgetScreenHudSuppressor.isActive()) return;
		if (WIDGET_SCREEN_SUPPRESSED_LAYERS.contains(event.getName())) event.setCanceled(true);
	}
}

package logisticspipes.platform.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;

import com.mojang.blaze3d.framegraph.FramePass;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.client.event.AddFramePassEvent;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import logisticspipes.LPConstants;
import logisticspipes.LPRegistries;
import logisticspipes.proxy.side.ClientProxy;
import logisticspipes.textures.TextureRegistrar;
import logisticspipes.ticks.RenderTickHandler;
import network.rs485.logisticspipes.gui.WidgetScreenHudSuppressor;

public final class ForgeClientEvents {

	private static final ResourceLocation WORLD_LAST = ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, "world_last");
	private static final ResourceLocation AFTER_CROSSHAIR = ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, "after_crosshair");

	private static RenderTickHandler renderTickHandler;

	private ForgeClientEvents() {}

	public static void registerModBus(IEventBus modBus) {
		modBus.addListener(ForgeClientEvents::onClientSetup);
		modBus.addListener(ForgeClientEvents::onRegisterRenderers);
		modBus.addListener(ForgeClientEvents::onTextureStitched);
		modBus.addListener(ForgeClientEvents::onAddGuiLayers);
		ClientProxy.registerSpecialModels(SpecialModelRenderers.ID_MAPPER::put);
	}

	public static void registerGameBus() {
		renderTickHandler = new RenderTickHandler();
		IEventBus bus = MinecraftForge.EVENT_BUS;
		bus.addListener(EventPriority.HIGHEST, ForgeClientEvents::onRenderTickPre);
		bus.addListener(EventPriority.HIGHEST, ForgeClientEvents::onRenderTickPost);
		bus.addListener(ForgeClientEvents::onScreenRenderPost);
		bus.addListener(ForgeClientEvents::onScreenMousePressed);
		bus.addListener(ForgeClientEvents::onAddFramePass);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemBlockRenderTypes.setRenderLayer(LPRegistries.PIPE.get(), RenderType.cutout());
			ForgeClientExtensions.attach();
		});
	}

	private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		ClientProxy.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
	}

	private static void onTextureStitched(TextureStitchEvent.Post event) {
		if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) return;
		TextureRegistrar.onBlockAtlasStitched(event.getAtlas());
	}

	private static void onAddGuiLayers(AddGuiOverlayLayersEvent event) {
		ForgeLayeredDraw draw = event.getLayeredDraw();
		draw.addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK, AFTER_CROSSHAIR, ForgeLayeredDraw.CROSSHAIR,
				(graphics, deltaTracker) -> renderTickHandler.renderAfterCrosshair(graphics));
		draw.addConditionTo(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.CROSSHAIR, ForgeClientEvents::hudVisible);
		draw.addConditionTo(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.HOTBAR, ForgeClientEvents::hudVisible);
		draw.addConditionTo(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.EXPERIENCE, ForgeClientEvents::hudVisible);
		draw.addConditionTo(ForgeLayeredDraw.POST_SLEEP_STACK, ForgeLayeredDraw.CHAT_OVERLAY, ForgeClientEvents::hudVisible);
	}

	private static boolean hudVisible() {
		return !WidgetScreenHudSuppressor.isActive();
	}

	private static void onRenderTickPre(TickEvent.RenderTickEvent.Pre event) {
		renderTickHandler.renderTickPre();
	}

	private static void onRenderTickPost(TickEvent.RenderTickEvent.Post event) {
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

	private static void onAddFramePass(AddFramePassEvent event) {
		FramePass pass = event.createPass(WORLD_LAST);
		event.getBundle().main = pass.readsAndWrites(event.getBundle().main);
		pass.executes(() -> {
			Minecraft mc = Minecraft.getInstance();
			mc.getMainRenderTarget().bindWrite(false);
			renderTickHandler.renderWorldLast(new PoseStack(), mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
		});
	}
}

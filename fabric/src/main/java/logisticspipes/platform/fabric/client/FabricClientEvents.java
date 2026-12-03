package logisticspipes.platform.fabric.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;

import logisticspipes.LPRegistries;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.proxy.side.ClientProxy;
import logisticspipes.renderer.PipeParticleEffects;
import logisticspipes.textures.TextureRegistrar;
import logisticspipes.ticks.RenderTickHandler;
import network.rs485.logisticspipes.gui.WidgetScreenHudSuppressor;

public final class FabricClientEvents {

	private static RenderTickHandler renderTickHandler;

	private FabricClientEvents() {}

	public static void registerModBus() {
		BlockRenderLayerMap.INSTANCE.putBlock(LPRegistries.PIPE.get(), RenderType.cutout());
		ClientProxy.registerBlockEntityRenderers(new ClientProxy.BlockEntityRendererSink() {
			@Override
			public <T extends BlockEntity> void register(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
				registerRenderer(type, provider);
			}
		});
		ClientProxy.registerSpecialModels(SpecialModelRenderers.ID_MAPPER::put);
	}

	private static <E extends BlockEntity> void registerRenderer(BlockEntityType<E> type, BlockEntityRendererProvider<? super E> provider) {
		BlockEntityRendererRegistry.register(type, provider);
	}

	public static void registerGameBus() {
		renderTickHandler = new RenderTickHandler();
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenEvents.afterRender(screen).register((current, graphics, mouseX, mouseY, tickDelta) ->
					renderTickHandler.slotFinderRender(current, graphics, mouseX, mouseY));
			ScreenMouseEvents.allowMouseClick(screen).register((current, mouseX, mouseY, button) ->
					!renderTickHandler.slotFinderClick(current, mouseX, mouseY, button));
		});
		WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
				renderTickHandler.renderWorldLast(context.matrixStack(), context.tickCounter().getGameTimeDeltaPartialTick(true)));
	}

	public static void onTextureAtlasStitched(TextureAtlas atlas) {
		if (!atlas.location().equals(TextureAtlas.LOCATION_BLOCKS)) return;
		TextureRegistrar.onBlockAtlasStitched(atlas);
	}

	public static void onRenderFramePre() {
		if (renderTickHandler != null) renderTickHandler.renderTickPre();
	}

	public static void onRenderFramePost() {
		if (renderTickHandler != null) renderTickHandler.renderTickPost();
	}

	public static void afterCrosshair(GuiGraphics graphics) {
		if (renderTickHandler != null) renderTickHandler.renderAfterCrosshair(graphics);
	}

	public static boolean isHudLayerSuppressed() {
		return renderTickHandler != null && WidgetScreenHudSuppressor.isActive();
	}

	public static boolean addHitEffects(ClientLevel level, BlockPos pos, BlockHitResult target, ParticleEngine engine) {
		BlockState state = level.getBlockState(pos);
		return state.getBlock() instanceof LogisticsBlockGenericPipe && PipeParticleEffects.addHitEffects(state, level, target, engine);
	}

	public static boolean addDestroyEffects(ClientLevel level, BlockPos pos, BlockState state, ParticleEngine engine) {
		return !state.isAir() && state.getBlock() instanceof LogisticsBlockGenericPipe && PipeParticleEffects.addDestroyEffects(state, level, pos, engine);
	}
}

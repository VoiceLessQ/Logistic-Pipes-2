package logisticspipes.platform.fabric.client;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;

import logisticspipes.LPRegistries;
import logisticspipes.items.ItemHUDArmor;
import logisticspipes.items.ItemLogisticsPipe;
import logisticspipes.items.LogisticsSolidBlockItem;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.proxy.side.ClientProxy;
import logisticspipes.renderer.LogisticsPipeItemRenderer;
import logisticspipes.renderer.LogisticsSolidBlockItemRenderer;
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
		registerClientExtensions();
		FabricFluidContainerModel.register();
	}

	private static <E extends BlockEntity> void registerRenderer(BlockEntityType<E> type, BlockEntityRendererProvider<? super E> provider) {
		BlockEntityRendererRegistry.register(type, provider);
	}

	private static void registerClientExtensions() {
		BuiltInRegistries.ITEM.forEach(item -> {
			if (item instanceof ItemLogisticsPipe) {
				BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, poseStack, buffers, light, overlay) ->
						LogisticsPipeItemRenderer.instance().renderByItem(stack, mode, poseStack, buffers, light, overlay));
			} else if (item instanceof LogisticsSolidBlockItem) {
				BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, poseStack, buffers, light, overlay) ->
						LogisticsSolidBlockItemRenderer.instance().renderByItem(stack, mode, poseStack, buffers, light, overlay));
			}
		});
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

	@Nullable
	public static ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
		if (stack.getItem() instanceof ItemHUDArmor armor) {
			return armor.getArmorTexture(stack, entity, slot, layer, innerModel);
		}
		return null;
	}
}

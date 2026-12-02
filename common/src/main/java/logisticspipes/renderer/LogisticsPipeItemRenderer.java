package logisticspipes.renderer;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import logisticspipes.items.ItemLogisticsPipe;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.proxy.object3d.impl.LPRenderStateImpl;
import logisticspipes.renderer.newpipe.LogisticsNewRenderPipe;
import logisticspipes.renderer.newpipe.RenderEntry;

/**
 * Special item model that draws a pipe item using the same OBJ geometry pipeline as the in-world
 * {@link LogisticsRenderPipe}, so inventory icons show the 3D pipe body instead of a sprite.
 */
public class LogisticsPipeItemRenderer implements SpecialModelRenderer<Item> {

	@Override
	public Item extractArgument(ItemStack stack) {
		return stack.getItem();
	}

	@Override
	public void render(Item argument, ItemDisplayContext ctx, PoseStack pose,
			MultiBufferSource buffers, int light, int overlay, boolean foil) {
		if (!(argument instanceof ItemLogisticsPipe)) return;
		ItemLogisticsPipe item = (ItemLogisticsPipe) argument;
		CoreUnroutedPipe dummyPipe = item.getDummyPipe();
		if (dummyPipe == null) return;
		if (!SimpleServiceLocator.cclProxy.isActivated()) return;
		if (!(SimpleServiceLocator.cclProxy.getRenderState() instanceof LPRenderStateImpl)) return;

		pose.pushPose();
		try {
			// Vanilla ItemRenderer.render already applies pose.translate(-0.5,-0.5,-0.5)
			// before calling renderByItem, which centres the [0,1] LP pipe geometry. We
			// don't translate further; the model's display transform handles rotation/scale.

			LPRenderStateImpl rs = (LPRenderStateImpl) SimpleServiceLocator.cclProxy.getRenderState();
			VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
			rs.bind(buffer, pose.last().pose(), pose.last().normal(), light, overlay);
			rs.colourARGB = 0xFFFFFFFF;

			List<RenderEntry> entries = new ArrayList<>();
			boolean startRed = (BuiltInRegistries.ITEM.getKey(item).hashCode() & 1) == 0;
			LogisticsNewRenderPipe.fillItemRenderList(entries, dummyPipe, startRed);

			rs.reset();
			for (RenderEntry entry : entries) {
				entry.getModel().render(entry.getOperations());
			}
			rs.draw();
		} finally {
			pose.popPose();
		}
	}

	public record Unbaked() implements SpecialModelRenderer.Unbaked {

		public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public SpecialModelRenderer<?> bake(EntityModelSet modelSet) {
			return new LogisticsPipeItemRenderer();
		}
	}
}

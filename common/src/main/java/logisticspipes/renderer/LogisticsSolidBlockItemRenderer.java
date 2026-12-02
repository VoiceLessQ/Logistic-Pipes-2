package logisticspipes.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import logisticspipes.items.LogisticsSolidBlockItem;

/**
 * Special item model that draws an LP solid block item using the same OBJ geometry as
 * {@link LogisticsSolidBlockRenderer}. Vanilla ItemRenderer pre-applies the
 * {@code -0.5,-0.5,-0.5} centring translation before invoking this renderer, so
 * the shared draw path can be used unmodified.
 */
public class LogisticsSolidBlockItemRenderer implements SpecialModelRenderer<Item> {

	@Override
	public Item extractArgument(ItemStack stack) {
		return stack.getItem();
	}

	@Override
	public void render(Item argument, ItemDisplayContext ctx, PoseStack pose,
			MultiBufferSource buffers, int light, int overlay, boolean foil) {
		if (!(argument instanceof LogisticsSolidBlockItem)) return;
		LogisticsSolidBlockItem item = (LogisticsSolidBlockItem) argument;
		pose.pushPose();
		try {
			LogisticsSolidBlockRenderer.renderSolid(item.getType(), pose, buffers, light, overlay);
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
			return new LogisticsSolidBlockItemRenderer();
		}
	}
}

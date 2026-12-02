package logisticspipes.renderer;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import logisticspipes.LPConstants;
import logisticspipes.platform.ClientFluidPlatform;
import logisticspipes.utils.FluidIdentifier;

public class FluidContainerWindowRenderer implements SpecialModelRenderer<FluidIdentifier> {

	private static final ResourceLocation STENCIL = ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, "items/liquids/stencil");
	private static final float FRONT = 8.5F / 16F + 0.001F;
	private static final float BACK = 7.5F / 16F - 0.001F;

	private record Rect(float x0, float y0, float x1, float y1) {}

	@Nullable
	private List<Rect> window;

	@Nullable
	@Override
	public FluidIdentifier extractArgument(ItemStack stack) {
		return FluidIdentifier.get(stack);
	}

	@Override
	public void render(@Nullable FluidIdentifier fluid, ItemDisplayContext ctx, PoseStack pose,
			MultiBufferSource buffers, int light, int overlay, boolean foil) {
		if (fluid == null) return;
		TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
		if (window == null) window = windowRects(atlas.getSprite(STENCIL).contents());
		TextureAtlasSprite sprite = atlas.getSprite(ClientFluidPlatform.INSTANCE.stillTexture(fluid));
		int color = ClientFluidPlatform.INSTANCE.tint(fluid) | 0xFF000000;
		if (ClientFluidPlatform.INSTANCE.glows(fluid)) light = LightTexture.FULL_BRIGHT;
		VertexConsumer vc = buffers.getBuffer(Sheets.translucentItemSheet());
		PoseStack.Pose last = pose.last();
		for (Rect r : window) {
			float u0 = sprite.getU(r.x0), u1 = sprite.getU(r.x1);
			float vTop = sprite.getV(r.y0), vBottom = sprite.getV(r.y1);
			float top = 1 - r.y0, bottom = 1 - r.y1;
			vertex(vc, last, r.x0, bottom, FRONT, u0, vBottom, color, light, overlay, 1);
			vertex(vc, last, r.x1, bottom, FRONT, u1, vBottom, color, light, overlay, 1);
			vertex(vc, last, r.x1, top, FRONT, u1, vTop, color, light, overlay, 1);
			vertex(vc, last, r.x0, top, FRONT, u0, vTop, color, light, overlay, 1);
			vertex(vc, last, r.x1, bottom, BACK, u1, vBottom, color, light, overlay, -1);
			vertex(vc, last, r.x0, bottom, BACK, u0, vBottom, color, light, overlay, -1);
			vertex(vc, last, r.x0, top, BACK, u0, vTop, color, light, overlay, -1);
			vertex(vc, last, r.x1, top, BACK, u1, vTop, color, light, overlay, -1);
		}
	}

	private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v,
			int color, int light, int overlay, int normalZ) {
		vc.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, 0, 0, normalZ);
	}

	private static List<Rect> windowRects(SpriteContents mask) {
		int width = mask.width();
		int height = mask.height();
		BitSet open = new BitSet(width * height);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (!mask.isTransparent(0, x, y)) open.set(x + y * width);
			}
		}
		List<Rect> rects = new ArrayList<>();
		for (int y = 0; y < height; y++) {
			int x = 0;
			while (x < width) {
				if (!open.get(x + y * width)) {
					x++;
					continue;
				}
				int xEnd = x;
				while (xEnd < width && open.get(xEnd + y * width)) xEnd++;
				int yEnd = y + 1;
				while (yEnd < height && open.nextClearBit(x + yEnd * width) >= xEnd + yEnd * width) yEnd++;
				for (int j = y; j < yEnd; j++) open.clear(x + j * width, xEnd + j * width);
				rects.add(new Rect(x / (float) width, y / (float) height, xEnd / (float) width, yEnd / (float) height));
				x = xEnd;
			}
		}
		return rects;
	}

	public record Unbaked() implements SpecialModelRenderer.Unbaked {

		public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public SpecialModelRenderer<?> bake(EntityModelSet modelSet) {
			return new FluidContainerWindowRenderer();
		}
	}
}

package logisticspipes.pipefxhandlers;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.TriState;

final class LaserRenderType extends RenderType {

	static final ParticleRenderType INSTANCE = new ParticleRenderType("LOGISTICS_LASER",
			create("logisticspipes_laser", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
					CompositeState.builder()
							.setShaderState(POSITION_COLOR_SHADER)
							.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
							.setWriteMaskState(COLOR_WRITE)
							.createCompositeState(false)));

	static ParticleRenderType sparkle(ResourceLocation texture) {
		return new ParticleRenderType("LOGISTICS_SPARKLE",
				create("logisticspipes_sparkle", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
						CompositeState.builder()
								.setShaderState(POSITION_TEXTURE_COLOR_SHADER)
								.setTextureState(new TextureStateShard(texture, TriState.FALSE, false))
								.setTransparencyState(LIGHTNING_TRANSPARENCY)
								.setWriteMaskState(COLOR_WRITE)
								.createCompositeState(false)));
	}

	private LaserRenderType() {
		super("", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
	}
}

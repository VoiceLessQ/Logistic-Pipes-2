package logisticspipes.platform.fabric.client;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.mojang.math.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;

import logisticspipes.LPConstants;
import logisticspipes.LPItems;
import logisticspipes.utils.FluidIdentifier;

public final class FabricFluidContainerModel {

	private static final ResourceLocation MODEL_ID = ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, "item/fluid_container");
	private static final ResourceLocation ITEM_GENERATED = ResourceLocation.withDefaultNamespace("item/generated");
	private static final Transformation FLUID_TRANSFORM = new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1, 1, 1.002f), new Quaternionf());
	private static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
	private static final FaceBakery FACE_BAKERY = new FaceBakery();

	private FabricFluidContainerModel() {}

	static void register() {
		ModelLoadingPlugin.register(context -> context.modifyModelOnLoad().register((model, loadContext) -> {
			if (MODEL_ID.equals(loadContext.resourceId()) && model instanceof BlockModel blockModel) {
				return new Unbaked(blockModel);
			}
			return model;
		}));
		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 1 ? getFluidColor(stack) : 0xFFFFFFFF,
				LPItems.fluidContainer.get());
	}

	private static int getFluidColor(@Nonnull ItemStack stack) {
		FluidIdentifier ident = FluidIdentifier.get(stack);
		if (ident == null) return 0xFFFFFFFF;
		int color = FluidVariantRendering.getColor(FluidVariant.of(ident.getFluid()));
		return (color >>> 24) == 0 ? color | 0xFF000000 : color;
	}

	private static List<BlockElement> itemElements(int layerIndex, TextureAtlasSprite sprite) {
		return ITEM_MODEL_GENERATOR.processFrames(layerIndex, "layer" + layerIndex, sprite.contents());
	}

	private static List<BlockElement> itemMaskElements(int layerIndex, TextureAtlasSprite sprite) {
		List<BlockElement> elements = itemElements(layerIndex, sprite);
		elements.remove(0);

		SpriteContents contents = sprite.contents();
		int width = contents.width();
		int height = contents.height();
		BitSet bits = new BitSet(width * height);
		contents.getUniqueFrames().forEach(frame -> {
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					if (!contents.isTransparent(frame, x, y)) bits.set(x + y * width);
				}
			}
		});

		for (int y = 0; y < height; y++) {
			int xStart = -1;
			for (int x = 0; x < width; x++) {
				boolean opaque = bits.get(x + y * width);
				if (opaque == (xStart == -1)) {
					if (xStart == -1) {
						xStart = x;
						continue;
					}
					int yEnd = y + 1;
					expand:
					for (; yEnd < height; yEnd++) {
						for (int x2 = xStart; x2 <= x; x2++) {
							if (!bits.get(x2 + yEnd * width)) break expand;
						}
					}
					for (int i = xStart; i < x; i++) {
						for (int j = y; j < yEnd; j++) {
							bits.clear(i + j * width);
						}
					}
					Map<Direction, BlockElementFace> faces = new EnumMap<>(Direction.class);
					for (Direction direction : Direction.values()) {
						faces.put(direction, new BlockElementFace(null, layerIndex, "layer" + layerIndex, new BlockFaceUV(null, 0)));
					}
					elements.add(new BlockElement(
							new Vector3f(16 * xStart / (float) width, 16 - 16 * yEnd / (float) height, 7.5F),
							new Vector3f(16 * x / (float) width, 16 - 16 * y / (float) height, 8.5F),
							faces, null, true));
					xStart = -1;
				}
			}
		}
		return elements;
	}

	private static List<BakedQuad> bakeElements(List<BlockElement> elements, TextureAtlasSprite sprite, ModelState modelState) {
		List<BakedQuad> quads = new ArrayList<>();
		for (BlockElement element : elements) {
			element.faces.forEach((side, face) -> quads.add(
					FACE_BAKERY.bakeQuad(element.from, element.to, face, sprite, side, modelState, element.rotation, element.shade)));
		}
		return quads;
	}

	private static ModelState compose(ModelState modelState, Transformation transformation) {
		Transformation rotation = modelState.getRotation().compose(transformation);
		boolean uvLocked = modelState.isUvLocked();
		return new ModelState() {
			@Override
			public Transformation getRotation() {
				return rotation;
			}

			@Override
			public boolean isUvLocked() {
				return uvLocked;
			}
		};
	}

	private static final class Unbaked implements UnbakedModel {

		private final BlockModel source;
		@Nullable
		private UnbakedModel generated;

		private Unbaked(BlockModel source) {
			this.source = source;
		}

		@Override
		public Collection<ResourceLocation> getDependencies() {
			Set<ResourceLocation> dependencies = new LinkedHashSet<>();
			dependencies.add(ITEM_GENERATED);
			source.getOverrides().forEach(override -> dependencies.add(override.getModel()));
			return dependencies;
		}

		@Override
		public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
			generated = resolver.apply(ITEM_GENERATED);
		}

		@Nullable
		private Material material(String name) {
			return source.hasTexture(name) ? source.getMaterial(name) : null;
		}

		@Override
		public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState) {
			Material particleLocation = material("particle");
			Material baseLocation = material("base");
			Material fluidMaskLocation = material("fluid");

			TextureAtlasSprite baseSprite = baseLocation != null ? spriteGetter.apply(baseLocation) : null;
			TextureAtlasSprite maskSprite = fluidMaskLocation != null ? spriteGetter.apply(fluidMaskLocation) : null;
			TextureAtlasSprite particleSprite = particleLocation != null ? spriteGetter.apply(particleLocation) : null;

			List<BakedQuad> baseQuads = baseSprite != null ? bakeElements(itemElements(0, baseSprite), baseSprite, modelState) : List.of();
			ItemTransforms transforms = generated instanceof BlockModel generatedModel ? generatedModel.getTransforms() : ItemTransforms.NO_TRANSFORMS;
			ItemOverrides nested = new ItemOverrides(baker, source, source.getOverrides());
			Template template = new Template(baseQuads, baseSprite, maskSprite, particleSprite, transforms, modelState);
			return new Baked(baseQuads, List.of(), false, particleSprite != null ? particleSprite : baseSprite, transforms, new FluidOverrides(nested, template));
		}
	}

	private record Template(List<BakedQuad> baseQuads, @Nullable TextureAtlasSprite baseSprite, @Nullable TextureAtlasSprite maskSprite,
			@Nullable TextureAtlasSprite particleSprite, ItemTransforms transforms, ModelState modelState) {

		BakedModel withFluid(Fluid fluid, ItemOverrides overrides) {
			FluidVariant variant = FluidVariant.of(fluid);
			TextureAtlasSprite fluidSprite = FluidVariantRendering.getSprite(variant);
			TextureAtlasSprite particle = particleSprite != null ? particleSprite : fluidSprite != null ? fluidSprite : baseSprite;
			if (fluidSprite == null || maskSprite == null) {
				return new Baked(baseQuads, List.of(), false, particle, transforms, overrides);
			}
			List<BakedQuad> fluidQuads = bakeElements(itemMaskElements(1, maskSprite), fluidSprite, compose(modelState, FLUID_TRANSFORM));
			boolean emissive = FluidVariantAttributes.getLuminance(variant) > 0;
			return new Baked(baseQuads, fluidQuads, emissive, particle, transforms, overrides);
		}
	}

	private static final class FluidOverrides extends ItemOverrides {

		private final Map<Fluid, BakedModel> cache = new HashMap<>();
		private final ItemOverrides nested;
		private final Template template;

		private FluidOverrides(ItemOverrides nested, Template template) {
			super();
			this.nested = nested;
			this.template = template;
		}

		@Override
		public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
			BakedModel overridden = nested.resolve(model, stack, level, entity, seed);
			if (overridden != model) return overridden;
			FluidIdentifier ident = FluidIdentifier.get(stack);
			if (ident == null) return model;
			return cache.computeIfAbsent(ident.getFluid(), fluid -> template.withFluid(fluid, this));
		}
	}

	private static final class Baked implements BakedModel, FabricBakedModel {

		private final List<BakedQuad> baseQuads;
		private final List<BakedQuad> fluidQuads;
		private final List<BakedQuad> allQuads;
		private final boolean emissive;
		private final TextureAtlasSprite particle;
		private final ItemTransforms transforms;
		private final ItemOverrides overrides;

		private Baked(List<BakedQuad> baseQuads, List<BakedQuad> fluidQuads, boolean emissive, TextureAtlasSprite particle, ItemTransforms transforms, ItemOverrides overrides) {
			this.baseQuads = baseQuads;
			this.fluidQuads = fluidQuads;
			List<BakedQuad> all = new ArrayList<>(baseQuads);
			all.addAll(fluidQuads);
			this.allQuads = List.copyOf(all);
			this.emissive = emissive;
			this.particle = particle;
			this.transforms = transforms;
			this.overrides = overrides;
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
			return side == null ? allQuads : List.of();
		}

		@Override
		public boolean useAmbientOcclusion() {
			return true;
		}

		@Override
		public boolean isGui3d() {
			return false;
		}

		@Override
		public boolean usesBlockLight() {
			return false;
		}

		@Override
		public boolean isCustomRenderer() {
			return false;
		}

		@Override
		public TextureAtlasSprite getParticleIcon() {
			return particle;
		}

		@Override
		public ItemTransforms getTransforms() {
			return transforms;
		}

		@Override
		public ItemOverrides getOverrides() {
			return overrides;
		}

		@Override
		public boolean isVanillaAdapter() {
			return !emissive;
		}

		@Override
		public void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
			Renderer renderer = RendererAccess.INSTANCE.getRenderer();
			RenderMaterial standard = renderer.materialFinder().find();
			RenderMaterial glowing = renderer.materialFinder().emissive(true).find();
			QuadEmitter emitter = context.getEmitter();
			for (BakedQuad quad : baseQuads) {
				emitter.fromVanilla(quad, standard, null).emit();
			}
			for (BakedQuad quad : fluidQuads) {
				emitter.fromVanilla(quad, glowing, null).emit();
			}
		}
	}
}

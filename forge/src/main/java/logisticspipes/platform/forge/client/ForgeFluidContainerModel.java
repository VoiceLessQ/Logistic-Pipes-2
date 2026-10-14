package logisticspipes.platform.forge.client;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.DynamicFluidContainerModel;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

import logisticspipes.LPItems;
import logisticspipes.utils.FluidIdentifier;

public final class ForgeFluidContainerModel {

	private ForgeFluidContainerModel() {}

	static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
		event.register("fluid_container", Loader.INSTANCE);
	}

	static void registerItemColors(RegisterColorHandlersEvent.Item event) {
		event.register((stack, tintIndex) -> tintIndex == 1 ? getFluidColor(stack) : 0xFFFFFFFF,
				LPItems.fluidContainer.get());
	}

	private static int getFluidColor(@Nonnull ItemStack stack) {
		FluidIdentifier ident = FluidIdentifier.get(stack);
		if (ident == null) return 0xFFFFFFFF;
		return IClientFluidTypeExtensions.of(ident.getFluid()).getTintColor(logisticspipes.platform.forge.ForgeFluids.toStack(ident, 1000));
	}

	private static class Loader implements IGeometryLoader<Geometry> {

		static final Loader INSTANCE = new Loader();

		@Override
		public Geometry read(JsonObject json, JsonDeserializationContext context) {
			if (!json.has("fluid")) json.addProperty("fluid", "minecraft:empty");
			return new Geometry(DynamicFluidContainerModel.Loader.INSTANCE.read(json, context));
		}
	}

	private record Geometry(DynamicFluidContainerModel base) implements IUnbakedGeometry<Geometry> {

		@Override
		public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides) {
			return base.bake(context, baker, spriteGetter, modelState, new FluidOverrides(overrides, context, baker, base));
		}
	}

		private static class FluidOverrides extends ItemOverrides {

		private final Map<Fluid, BakedModel> cache = new HashMap<>();
		private final ItemOverrides nested;
		private final IGeometryBakingContext context;
		private final ModelBaker baker;
		private final DynamicFluidContainerModel base;

		FluidOverrides(ItemOverrides nested, IGeometryBakingContext context, ModelBaker baker, DynamicFluidContainerModel base) {
			this.nested = nested;
			this.context = context;
			this.baker = baker;
			this.base = base;
		}

		@Override
		public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
			BakedModel overridden = nested.resolve(model, stack, level, entity, seed);
			if (overridden != model) return overridden;
			FluidIdentifier ident = FluidIdentifier.get(stack);
			if (ident == null) return model;
			return cache.computeIfAbsent(ident.getFluid(),
					fluid -> base.withFluid(fluid).bake(context, baker, Material::sprite, BlockModelRotation.X0_Y0, this));
		}
	}
}

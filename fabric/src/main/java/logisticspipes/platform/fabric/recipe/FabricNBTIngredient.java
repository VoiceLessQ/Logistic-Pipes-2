package logisticspipes.platform.fabric.recipe;

import java.util.Arrays;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;

public class FabricNBTIngredient implements CustomIngredient {

	public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("logisticspipes", "nbt");

	public static final MapCodec<FabricNBTIngredient> CODEC = ItemStack.CODEC.listOf().fieldOf("stacks")
			.xmap(list -> new FabricNBTIngredient(list.toArray(new ItemStack[0])), ing -> List.of(ing.matchingStacks));

	public static final StreamCodec<RegistryFriendlyByteBuf, FabricNBTIngredient> STREAM_CODEC =
			ItemStack.STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs.list()).map(
					list -> new FabricNBTIngredient(list.toArray(new ItemStack[0])),
					ing -> List.of(ing.matchingStacks));

	public static final CustomIngredientSerializer<FabricNBTIngredient> SERIALIZER = new CustomIngredientSerializer<>() {

		@Override
		public ResourceLocation getIdentifier() {
			return ID;
		}

		@Override
		public MapCodec<FabricNBTIngredient> getCodec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FabricNBTIngredient> getPacketCodec() {
			return STREAM_CODEC;
		}
	};

	private final ItemStack[] matchingStacks;

	protected FabricNBTIngredient(ItemStack... stacks) {
		this.matchingStacks = stacks;
	}

	@Override
	public boolean requiresTesting() {
		return true;
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	public JsonObject toJson() {
		JsonObject obj = CODEC.codec()
				.encodeStart(JsonOps.INSTANCE, this)
				.getOrThrow()
				.getAsJsonObject();
		obj.addProperty("fabric:type", ID.toString());
		return obj;
	}

	@Override
	public java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.item.Item>> getMatchingItems() {
		return Arrays.stream(matchingStacks).map(ItemStack::getItemHolder);
	}

	@Override
	public boolean test(@Nullable final ItemStack inputStack) {
		if (inputStack == null) return false;
		for (final ItemStack stack : matchingStacks) {
			if (ItemStack.isSameItemSameComponents(inputStack, stack)) {
				return true;
			}
		}
		return false;
	}

	@Nonnull
	public static Ingredient fromStacks(final ItemStack... stacks) {
		if (stacks.length > 0) {
			for (final ItemStack itemstack : stacks) {
				if (!itemstack.isEmpty()) {
					return new FabricNBTIngredient(stacks).toVanilla();
				}
			}
		}
		throw new IllegalArgumentException("NBT ingredient without items");
	}
}

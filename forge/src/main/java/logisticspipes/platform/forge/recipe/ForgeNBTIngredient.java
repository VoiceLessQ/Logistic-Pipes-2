package logisticspipes.platform.forge.recipe;

import java.util.Arrays;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;

public class ForgeNBTIngredient extends AbstractIngredient {

	public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("logisticspipes", "nbt");

	public static final MapCodec<ForgeNBTIngredient> CODEC = ItemStack.CODEC.listOf().fieldOf("stacks")
			.xmap(list -> new ForgeNBTIngredient(list.toArray(new ItemStack[0])), ing -> List.of(ing.matchingStacks));

	public static final IIngredientSerializer<ForgeNBTIngredient> SERIALIZER = new IIngredientSerializer<>() {

		@Override
		public MapCodec<? extends ForgeNBTIngredient> codec() {
			return CODEC;
		}

		@Override
		public void write(RegistryFriendlyByteBuf buffer, ForgeNBTIngredient value) {
			ItemStack.LIST_STREAM_CODEC.encode(buffer, List.of(value.matchingStacks));
		}

		@Override
		public ForgeNBTIngredient read(RegistryFriendlyByteBuf buffer) {
			return new ForgeNBTIngredient(ItemStack.LIST_STREAM_CODEC.decode(buffer).toArray(new ItemStack[0]));
		}
	};

	private final ItemStack[] matchingStacks;

	private ForgeNBTIngredient(ItemStack... stacks) {
		super(Arrays.stream(stacks).map(Ingredient.ItemValue::new));
		this.matchingStacks = stacks;
	}

	@Override
	public boolean isSimple() {
		return false;
	}

	@Override
	public IIngredientSerializer<? extends Ingredient> serializer() {
		return SERIALIZER;
	}

	@Override
	public boolean test(@Nullable ItemStack inputStack) {
		if (inputStack == null) return false;
		for (ItemStack stack : matchingStacks) {
			if (ItemStack.isSameItemSameComponents(inputStack, stack)) {
				return true;
			}
		}
		return false;
	}

	public JsonObject toJson() {
		JsonObject obj = CODEC.codec().encodeStart(JsonOps.INSTANCE, this).getOrThrow().getAsJsonObject();
		obj.addProperty("type", ID.toString());
		return obj;
	}

	@Nonnull
	public static Ingredient fromStacks(ItemStack... stacks) {
		for (ItemStack stack : stacks) {
			if (!stack.isEmpty()) {
				return new ForgeNBTIngredient(stacks);
			}
		}
		return Ingredient.EMPTY;
	}
}

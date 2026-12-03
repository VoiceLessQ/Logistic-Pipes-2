package logisticspipes.platform.forge.recipe;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;

public class ForgeNBTIngredient extends AbstractIngredient {

	public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("logisticspipes", "nbt");

	public static final MapCodec<ForgeNBTIngredient> CODEC = ItemStack.CODEC.listOf().fieldOf("stacks")
			.xmap(list -> new ForgeNBTIngredient(list.toArray(new ItemStack[0])), ing -> List.of(ing.matchingStacks));

	private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> STACKS_STREAM_CODEC = ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list());

	public static final IIngredientSerializer<ForgeNBTIngredient> SERIALIZER = new IIngredientSerializer<>() {

		@Override
		public MapCodec<? extends ForgeNBTIngredient> codec() {
			return CODEC;
		}

		@Override
		public void write(RegistryFriendlyByteBuf buffer, ForgeNBTIngredient value) {
			STACKS_STREAM_CODEC.encode(buffer, List.of(value.matchingStacks));
		}

		@Override
		public ForgeNBTIngredient read(RegistryFriendlyByteBuf buffer) {
			return new ForgeNBTIngredient(STACKS_STREAM_CODEC.decode(buffer).toArray(new ItemStack[0]));
		}
	};

	private final ItemStack[] matchingStacks;

	private ForgeNBTIngredient(ItemStack... stacks) {
		this.matchingStacks = stacks;
	}

	@Override
	public Stream<Holder<Item>> items() {
		return Arrays.stream(matchingStacks).map(ItemStack::getItemHolder);
	}

	@Override
	public SlotDisplay display() {
		return new SlotDisplay.Composite(Arrays.stream(matchingStacks).<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new).toList());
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
		throw new IllegalArgumentException("NBT ingredient without stacks");
	}
}

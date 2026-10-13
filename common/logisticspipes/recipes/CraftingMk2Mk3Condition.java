package logisticspipes.recipes;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

import logisticspipes.config.Configs;

public class CraftingMk2Mk3Condition implements ICondition {

	public static final ResourceLocation ID = new ResourceLocation("logisticspipes", "crafting_mk2_mk3");

	public static final IConditionSerializer<CraftingMk2Mk3Condition> SERIALIZER = new IConditionSerializer<>() {

		@Override
		public void write(JsonObject json, CraftingMk2Mk3Condition value) {}

		@Override
		public CraftingMk2Mk3Condition read(JsonObject json) {
			return new CraftingMk2Mk3Condition();
		}

		@Override
		public ResourceLocation getID() {
			return ID;
		}
	};

	@Override
	public ResourceLocation getID() {
		return ID;
	}

	@Override
	public boolean test(IContext context) {
		return Configs.getCraftingPipeMk2Mk3();
	}
}

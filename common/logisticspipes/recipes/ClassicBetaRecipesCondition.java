package logisticspipes.recipes;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

import logisticspipes.config.Configs;

public class ClassicBetaRecipesCondition implements ICondition {

	public static final ResourceLocation ID = new ResourceLocation("logisticspipes", "classic_beta_recipes");

	public static final IConditionSerializer<ClassicBetaRecipesCondition> SERIALIZER = new IConditionSerializer<>() {

		@Override
		public void write(JsonObject json, ClassicBetaRecipesCondition value) {}

		@Override
		public ClassicBetaRecipesCondition read(JsonObject json) {
			return new ClassicBetaRecipesCondition();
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
		return Configs.getClassicBetaRecipes();
	}
}

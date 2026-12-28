package logisticspipes.utils;

import java.util.Collection;
import java.util.Collections;
import javax.annotation.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class CraftingUtil {

    public static Collection<Recipe<?>> getRecipeList(@Nullable Level level) {
        if (!(level instanceof ServerLevel serverLevel)) return Collections.emptyList();
        return serverLevel.recipeAccess().getRecipes().stream()
                .filter(holder -> holder.value().getType() == RecipeType.CRAFTING)
                .map(holder -> (Recipe<?>) holder.value())
                .collect(java.util.stream.Collectors.toList());
    }
}

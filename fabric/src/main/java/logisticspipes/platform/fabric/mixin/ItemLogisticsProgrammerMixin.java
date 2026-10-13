package logisticspipes.platform.fabric.mixin;

import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.item.v1.FabricItem;
import org.spongepowered.asm.mixin.Mixin;

import logisticspipes.items.ItemLogisticsProgrammer;
import logisticspipes.platform.fabric.event.FabricItemHooks;

@Mixin(ItemLogisticsProgrammer.class)
public abstract class ItemLogisticsProgrammerMixin implements FabricItem {

	@Override
	public ItemStack getRecipeRemainder(ItemStack stack) {
		return FabricItemHooks.getRecipeRemainder((ItemLogisticsProgrammer) (Object) this, stack);
	}
}

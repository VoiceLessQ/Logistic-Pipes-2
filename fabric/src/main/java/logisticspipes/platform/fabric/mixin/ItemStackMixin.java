package logisticspipes.platform.fabric.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import logisticspipes.platform.fabric.event.FabricGameEvents;
import logisticspipes.platform.fabric.event.FabricItemHooks;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

	@ModifyReturnValue(method = "getMaxStackSize", at = @At("RETURN"))
	private int logisticspipes$getMaxStackSize(int vanillaSize) {
		return FabricItemHooks.getMaxStackSize((ItemStack) (Object) this, vanillaSize);
	}

	@WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
	private InteractionResult logisticspipes$captureBlockPlacement(Item item, UseOnContext context, Operation<InteractionResult> original) {
		return FabricGameEvents.captureBlockPlacement(item, context, () -> original.call(item, context));
	}
}

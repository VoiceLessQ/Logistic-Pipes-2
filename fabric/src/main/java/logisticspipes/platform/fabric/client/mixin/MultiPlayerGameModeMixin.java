package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import logisticspipes.platform.fabric.event.FabricItemHooks;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

	@ModifyExpressionValue(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSecondaryUseActive()Z"))
	private boolean logisticspipes$sneakBypassUse(boolean secondaryUse, @Local(argsOnly = true) LocalPlayer player, @Local(argsOnly = true) BlockHitResult hitResult) {
		return secondaryUse && !FabricItemHooks.sneakBypassesUse(player, player.level(), hitResult.getBlockPos());
	}
}

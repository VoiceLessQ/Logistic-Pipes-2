package logisticspipes.platform.fabric.mixin;

import java.util.OptionalInt;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import logisticspipes.platform.fabric.event.FabricGameEvents;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

	@Inject(method = "openMenu", at = @At("RETURN"))
	private void logisticspipes$onContainerOpen(MenuProvider provider, CallbackInfoReturnable<OptionalInt> cir) {
		if (cir.getReturnValue().isPresent()) {
			ServerPlayer self = (ServerPlayer) (Object) this;
			FabricGameEvents.onContainerOpen(self, self.containerMenu);
		}
	}

	@Inject(method = "openHorseInventory", at = @At("TAIL"))
	private void logisticspipes$onHorseContainerOpen(AbstractHorse horse, Container container, CallbackInfo ci) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		FabricGameEvents.onContainerOpen(self, self.containerMenu);
	}

	@Inject(method = "doCloseContainer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/InventoryMenu;transferState(Lnet/minecraft/world/inventory/AbstractContainerMenu;)V", shift = At.Shift.AFTER))
	private void logisticspipes$onContainerClose(CallbackInfo ci) {
		FabricGameEvents.onContainerClose((ServerPlayer) (Object) this);
	}
}

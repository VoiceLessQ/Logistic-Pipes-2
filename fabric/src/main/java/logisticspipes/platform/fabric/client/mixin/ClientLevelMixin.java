package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricGameEvents;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {

	@Inject(method = "<init>", at = @At("RETURN"))
	private void logisticspipes$onLevelLoad(CallbackInfo ci) {
		FabricGameEvents.onLevelLoad((Level) (Object) this);
	}
}

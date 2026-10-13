package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.client.FabricClientEvents;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

	@Shadow
	protected ClientLevel level;

	@Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$addDestroyEffects(BlockPos pos, BlockState state, CallbackInfo ci) {
		if (FabricClientEvents.addDestroyEffects(level, pos, state, (ParticleEngine) (Object) this)) ci.cancel();
	}
}

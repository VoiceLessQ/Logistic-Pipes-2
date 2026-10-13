package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.client.FabricClientCommonEvents;
import logisticspipes.platform.fabric.client.FabricClientEvents;
import logisticspipes.platform.fabric.event.FabricGameEvents;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

	@Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
	private void logisticspipes$onRenderFramePre(boolean tick, CallbackInfo ci) {
		FabricClientEvents.onRenderFramePre();
	}

	@Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V", shift = At.Shift.AFTER))
	private void logisticspipes$onRenderFramePost(boolean tick, CallbackInfo ci) {
		FabricClientEvents.onRenderFramePost();
	}

	@WrapOperation(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;crack(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)V"))
	private void logisticspipes$addHitEffects(ParticleEngine engine, BlockPos pos, Direction side, Operation<Void> original) {
		Minecraft self = (Minecraft) (Object) this;
		if (!(self.hitResult instanceof BlockHitResult target) || self.level == null || !FabricClientEvents.addHitEffects(self.level, pos, target, engine)) {
			original.call(engine, pos, side);
		}
	}

	@Inject(method = "setScreen", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;", opcode = Opcodes.PUTFIELD))
	private void logisticspipes$onScreenChange(Screen next, CallbackInfo ci) {
		FabricClientCommonEvents.onScreenChange(((Minecraft) (Object) this).screen, next);
	}

	@Inject(method = "setLevel", at = @At("HEAD"))
	private void logisticspipes$unloadOnLevelChange(ClientLevel next, ReceivingLevelScreen.Reason reason, CallbackInfo ci) {
		logisticspipes$unloadLevel();
	}

	@Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;updateScreenAndTick(Lnet/minecraft/client/gui/screens/Screen;)V", shift = At.Shift.AFTER))
	private void logisticspipes$unloadOnDisconnect(Screen screen, boolean keepResourcePacks, CallbackInfo ci) {
		logisticspipes$unloadLevel();
	}

	@Inject(method = "clearClientLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;updateScreenAndTick(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private void logisticspipes$unloadOnClear(Screen screen, CallbackInfo ci) {
		logisticspipes$unloadLevel();
	}

	@Unique
	private void logisticspipes$unloadLevel() {
		ClientLevel level = ((Minecraft) (Object) this).level;
		if (level != null) FabricGameEvents.onLevelUnload(level);
	}
}

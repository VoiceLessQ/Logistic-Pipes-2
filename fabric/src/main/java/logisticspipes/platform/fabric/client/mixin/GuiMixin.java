package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.world.entity.PlayerRideableJumping;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.client.FabricClientEvents;

@Mixin(Gui.class)
public abstract class GuiMixin {

	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}

	@Inject(method = "renderCrosshair", at = @At("RETURN"))
	private void logisticspipes$afterCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricClientEvents.afterCrosshair(graphics);
	}

	@Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressHotbar(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}

	@WrapWithCondition(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;renderHotbar(Lnet/minecraft/client/gui/GuiGraphics;)V"))
	private boolean logisticspipes$suppressSpectatorHotbar(SpectatorGui spectatorGui, GuiGraphics graphics) {
		return !FabricClientEvents.isHudLayerSuppressed();
	}

	@Inject(method = "renderJumpMeter", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressJumpMeter(PlayerRideableJumping rideable, GuiGraphics graphics, int x, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}

	@Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressExperienceBar(GuiGraphics graphics, int x, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}

	@Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressPlayerHealth(GuiGraphics graphics, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}

	@Inject(method = "renderVehicleHealth", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressVehicleHealth(GuiGraphics graphics, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}

	@Inject(method = "renderChat", at = @At("HEAD"), cancellable = true)
	private void logisticspipes$suppressChat(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (FabricClientEvents.isHudLayerSuppressed()) ci.cancel();
	}
}
